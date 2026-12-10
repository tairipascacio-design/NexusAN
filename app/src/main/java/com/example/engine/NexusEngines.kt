package com.example.engine

import com.example.model.BacktestMetrics
import com.example.model.BpeState
import com.example.model.EquityPoint
import com.example.model.LossPoint
import com.example.model.MlpWeights
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt
import kotlin.random.Random

object VectorEngine {
    fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun computeDeterministicVector(text: String, dims: Int = 128): List<Double> {
        val vec = DoubleArray(dims)
        val normalized = text.lowercase().replace(Regex("[^a-z0-9áéíóúñü\\s]"), " ")
        val tokens = normalized.split(Regex("\\s+")).filter { it.isNotBlank() }
        for (token in tokens) {
            var h = 2166136261L.toInt()
            for (ch in token) {
                h = (h xor ch.code) * 16777619
            }
            val idx = abs(h) % dims
            vec[idx] += 1.0
            if (token.length >= 3) {
                for (j in 0..(token.length - 3)) {
                    val tri = token.substring(j, j + 3)
                    var th = 2166136261L.toInt()
                    for (ch in tri) {
                        th = (th xor ch.code) * 16777619
                    }
                    vec[abs(th) % dims] += 0.5
                }
            }
        }
        val norm = sqrt(vec.sumOf { it * it })
        if (norm > 0.0) {
            for (i in 0 until dims) {
                vec[i] = ((vec[i] / norm) * 1_000_000.0).roundToInt() / 1_000_000.0
            }
        }
        return vec.toList()
    }

    fun cosineSimilarity(a: List<Double>, b: List<Double>): Double {
        if (a.isEmpty() || b.isEmpty()) return 0.0
        val len = min(a.size, b.size)
        var dot = 0.0
        var na = 0.0
        var nb = 0.0
        for (i in 0 until len) {
            dot += a[i] * b[i]
            na += a[i] * a[i]
            nb += b[i] * b[i]
        }
        val denom = sqrt(na) * sqrt(nb)
        return if (denom == 0.0) 0.0 else ((dot / denom) * 10000.0).roundToInt() / 10000.0
    }
}

object TradingBacktester {
    private data class Candle(
        val step: Int,
        val label: String,
        val open: Double,
        val high: Double,
        val low: Double,
        val close: Double,
        val volume: Int
    )

    private fun generateSeries(bars: Int = 100, volatility: Double = 0.019, drift: Double = 0.0008, seed: Int = 42): List<Candle> {
        var s = seed.toLong() and 0xFFFFFFFFL
        fun rand(): Double {
            s = (s * 1664525L + 1013904223L) and 0xFFFFFFFFL
            return s.toDouble() / 4294967296.0
        }
        fun gaussian(): Double {
            val u1 = max(1e-7, rand())
            val u2 = rand()
            return sqrt(-2.0 * ln(u1)) * cos(2.0 * PI * u2)
        }
        var price = 100.0
        return (0 until bars).map { i ->
            val ret = drift + volatility * gaussian()
            val open = price
            val close = ((open * exp(ret)) * 100.0).roundToInt() / 100.0
            val spread = abs(close - open) + open * volatility * 0.6 * rand()
            val high = ((max(open, close) + spread * 0.5) * 100.0).roundToInt() / 100.0
            val low = ((min(open, close) - spread * 0.5) * 100.0).roundToInt() / 100.0
            val volume = (12000 + rand() * 35000).roundToInt()
            price = close
            Candle(i + 1, "T+${i + 1}", open, high, low, close, volume)
        }
    }

    private fun ema(values: List<Double>, period: Int): List<Double> {
        val k = 2.0 / (period + 1)
        val out = ArrayList<Double>(values.size)
        var prev = values.firstOrNull() ?: 0.0
        for (i in values.indices) {
            prev = if (i == 0) values[i] else values[i] * k + prev * (1.0 - k)
            out.add(prev)
        }
        return out
    }

    private fun rsi(values: List<Double>, period: Int = 14): List<Double> {
        val out = DoubleArray(values.size) { 50.0 }
        if (values.size <= period) return out.toList()
        var avgGain = 0.0
        var avgLoss = 0.0
        for (i in 1..period) {
            val diff = values[i] - values[i - 1]
            if (diff >= 0) avgGain += diff / period else avgLoss += abs(diff) / period
        }
        for (i in (period + 1) until values.size) {
            val diff = values[i] - values[i - 1]
            val gain = if (diff > 0) diff else 0.0
            val loss = if (diff < 0) abs(diff) else 0.0
            avgGain = (avgGain * (period - 1) + gain) / period
            avgLoss = (avgLoss * (period - 1) + loss) / period
            val rs = if (avgLoss == 0.0) 100.0 else avgGain / avgLoss
            out[i] = 100.0 - 100.0 / (1.0 + rs)
        }
        return out.toList()
    }

    fun runBacktest(
        algo: String,
        riskPerTradePct: Double = 30.0,
        stopLossPct: Double = 4.0,
        seed: Int = Random.nextInt(1, 10000)
    ): BacktestMetrics {
        val candles = generateSeries(100, 0.019, 0.0008, seed)
        val closes = candles.map { it.close }
        val emaFast = ema(closes, 8)
        val emaSlow = ema(closes, 21)
        val rsiVals = rsi(closes, 14)

        val riskScale = (riskPerTradePct / 100.0).coerceIn(0.1, 1.0)
        val stopLoss = stopLossPct / 100.0

        var equity = 10_000.0
        var peak = equity
        var maxDrawdown = 0.0
        var inPosition = false
        var entryPrice = 0.0
        val barReturns = mutableListOf<Double>()
        val tradePnls = mutableListOf<Double>()
        val curve = mutableListOf<EquityPoint>()

        for (i in 1 until candles.size) {
            val ret = (closes[i] - closes[i - 1]) / closes[i - 1]
            if (inPosition) {
                val barPnl = ret * riskScale
                equity *= (1.0 + barPnl)
                barReturns.add(barPnl)
                val unrealized = (closes[i] - entryPrice) / entryPrice
                var exit = unrealized <= -stopLoss
                if (algo == "ema_crossover" && emaFast[i] < emaSlow[i]) exit = true
                if (algo == "rsi_reversion" && rsiVals[i] > 62.0) exit = true
                if (algo == "volatility_breakout" && closes[i] < emaSlow[i]) exit = true
                if (exit || i == candles.lastIndex) {
                    tradePnls.add(unrealized * riskScale)
                    inPosition = false
                }
            } else {
                barReturns.add(0.0)
                val entry = when (algo) {
                    "ema_crossover" -> emaFast[i] > emaSlow[i] && emaFast[i - 1] <= emaSlow[i - 1]
                    "rsi_reversion" -> rsiVals[i] < 38.0
                    else -> closes[i] > candles[i - 1].high && emaFast[i] > emaSlow[i]
                }
                if (entry) {
                    inPosition = true
                    entryPrice = closes[i]
                }
            }
            if (equity > peak) peak = equity
            val dd = (peak - equity) / peak
            if (dd > maxDrawdown) maxDrawdown = dd
            curve.add(EquityPoint(candles[i].step, candles[i].label, (equity * 100.0).roundToInt() / 100.0))
        }

        val totalReturn = ((equity - 10_000.0) / 10_000.0) * 100.0
        val meanRet = barReturns.average().takeIf { !it.isNaN() } ?: 0.0
        val stdRet = sqrt(barReturns.sumOf { (it - meanRet).pow(2) } / max(1, barReturns.size)).coerceAtLeast(1e-6)
        val sharpe = (meanRet / stdRet) * sqrt(252.0)

        val wins = tradePnls.filter { it > 0 }
        val losses = tradePnls.filter { it < 0 }
        val grossWin = wins.sum()
        val grossLoss = abs(losses.sum())
        val profitFactor = if (grossLoss == 0.0) (if (grossWin > 0) 3.5 else 1.0) else grossWin / grossLoss

        val sortedRets = barReturns.sorted()
        val varIdx = (sortedRets.size * 0.05).toInt().coerceIn(0, sortedRets.lastIndex)
        val var95 = abs(sortedRets[varIdx] * 100.0)

        val rawRets = (1 until closes.size).map { (closes[it] - closes[it - 1]) / closes[it - 1] }
        val rawMean = rawRets.average()
        val rawStd = sqrt(rawRets.sumOf { (it - rawMean).pow(2) } / max(1, rawRets.size))
        val annVol = rawStd * sqrt(252.0) * 100.0

        fun r2(v: Double) = (v * 100.0).roundToInt() / 100.0
        return BacktestMetrics(
            totalReturnPct = r2(totalReturn),
            sharpeRatio = r2(sharpe),
            maxDrawdownPct = r2(maxDrawdown * 100.0),
            winRatePct = if (tradePnls.isEmpty()) 0.0 else ((wins.size.toDouble() / tradePnls.size) * 1000.0).roundToInt() / 10.0,
            profitFactor = r2(profitFactor),
            var95Pct = r2(var95),
            tradesCount = tradePnls.size,
            trendRegime = if (emaFast.last() >= emaSlow.last()) "Bullish Expansion" else "Bearish Compression",
            annualizedVolPct = (annVol * 10.0).roundToInt() / 10.0,
            equityCurve = curve
        )
    }
}

object ModelFoundryEngine {
    data class MlpTrainResult(
        val weights: MlpWeights,
        val lossHistory: List<LossPoint>,
        val r2: Double,
        val finalLoss: Double,
        val paramsCount: Int
    )

    data class BpeTrainResult(
        val state: BpeState,
        val vocabSize: Int,
        val compressionRatio: Double,
        val mergesCount: Int
    )

    data class BpeEncodeResult(
        val tokens: List<String>,
        val tokenIds: List<Int>,
        val compressionRatio: Double
    )

    data class QuantizeResult(
        val weights: MlpWeights,
        val mae: Double,
        val compressedBytes: Int
    )

    private fun relu(x: Double) = if (x > 0.0) x else 0.0
    private fun reluDeriv(x: Double) = if (x > 0.0) 1.0 else 0.0

    fun trainMlp(
        dataset: List<Pair<List<Double>, Double>>,
        architecture: String,
        hiddenDimInput: Int = 8,
        learningRate: Double = 0.03,
        epochsInput: Int = 80
    ): MlpTrainResult {
        require(dataset.size >= 4) { "Se requieren al menos 4 muestras numéricas." }
        val inputDim = dataset.first().first.size
        require(inputDim >= 1) { "Cada muestra debe incluir al menos 1 característica." }

        val hiddenDim = if (architecture == "LinearRegressor") 1 else hiddenDimInput.coerceIn(2, 32)
        val lr = learningRate.coerceIn(0.0001, 0.5)
        val epochs = epochsInput.coerceIn(5, 400)
        val n = dataset.size

        val featureMean = DoubleArray(inputDim)
        var targetMean = 0.0
        for ((x, y) in dataset) {
            for (j in 0 until inputDim) featureMean[j] += x[j] / n
            targetMean += y / n
        }
        val fVar = DoubleArray(inputDim)
        var tVar = 0.0
        for ((x, y) in dataset) {
            for (j in 0 until inputDim) fVar[j] += (x[j] - featureMean[j]).pow(2) / n
            tVar += (y - targetMean).pow(2) / n
        }
        val featureStd = DoubleArray(inputDim) { j -> sqrt(fVar[j]).takeIf { it > 1e-9 } ?: 1.0 }
        val targetStd = sqrt(tVar).takeIf { it > 1e-9 } ?: 1.0

        val normData = dataset.map { (x, y) ->
            DoubleArray(inputDim) { j -> (x[j] - featureMean[j]) / featureStd[j] } to ((y - targetMean) / targetStd)
        }
        val splitIdx = max(2, (normData.size * 0.8).toInt())
        val trainSet = normData.take(splitIdx)
        val valSet = normData.drop(splitIdx).ifEmpty { trainSet }

        val rng = Random(System.currentTimeMillis())
        val scale1 = sqrt(2.0 / (inputDim + hiddenDim))
        val scale2 = sqrt(2.0 / (hiddenDim + 1))
        val w1 = Array(hiddenDim) { DoubleArray(inputDim) { (rng.nextDouble() * 2 - 1) * scale1 } }
        val b1 = DoubleArray(hiddenDim)
        val w2 = DoubleArray(hiddenDim) { (rng.nextDouble() * 2 - 1) * scale2 }
        var b2 = 0.0

        fun forward(x: DoubleArray): Triple<DoubleArray, DoubleArray, Double> {
            val z1 = DoubleArray(hiddenDim)
            val a1 = DoubleArray(hiddenDim)
            for (h in 0 until hiddenDim) {
                var sum = b1[h]
                for (i in 0 until inputDim) sum += w1[h][i] * x[i]
                z1[h] = sum
                a1[h] = if (architecture == "LinearRegressor") sum else relu(sum)
            }
            var out = b2
            for (h in 0 until hiddenDim) out += w2[h] * a1[h]
            return Triple(z1, a1, out)
        }

        val lossHistory = mutableListOf<LossPoint>()
        val stride = max(1, epochs / 20)

        for (epoch in 1..epochs) {
            var trainLoss = 0.0
            for ((x, y) in trainSet) {
                val (z1, a1, out) = forward(x)
                val err = out - y
                trainLoss += err * err
                val dOut = 2.0 * err
                val dA1 = DoubleArray(hiddenDim)
                for (h in 0 until hiddenDim) {
                    dA1[h] = dOut * w2[h]
                    w2[h] -= lr * (dOut * a1[h])
                }
                b2 -= lr * dOut
                for (h in 0 until hiddenDim) {
                    val dZ1 = if (architecture == "LinearRegressor") dA1[h] else dA1[h] * reluDeriv(z1[h])
                    for (i in 0 until inputDim) {
                        w1[h][i] -= lr * (dZ1 * x[i])
                    }
                    b1[h] -= lr * dZ1
                }
            }
            var valLoss = 0.0
            for ((x, y) in valSet) {
                val (_, _, out) = forward(x)
                val err = out - y
                valLoss += err * err
            }
            if (epoch == 1 || epoch == epochs || epoch % stride == 0) {
                val tMse = ((trainLoss / trainSet.size) * 100000.0).roundToInt() / 100000.0
                val vMse = ((valLoss / valSet.size) * 100000.0).roundToInt() / 100000.0
                lossHistory.add(LossPoint(epoch, tMse, vMse))
            }
        }

        var ssRes = 0.0
        var ssTot = 0.0
        for ((x, y) in normData) {
            val (_, _, out) = forward(x)
            ssRes += (y - out).pow(2)
            ssTot += y.pow(2)
        }
        val r2 = if (ssTot == 0.0) 1.0 else (max(0.0, 1.0 - ssRes / ssTot) * 10000.0).roundToInt() / 10000.0
        val weights = MlpWeights(
            inputDim = inputDim,
            hiddenDim = hiddenDim,
            outputDim = 1,
            w1 = w1.map { it.toList() },
            b1 = b1.toList(),
            w2 = listOf(w2.toList()),
            b2 = listOf(b2),
            featureMean = featureMean.toList(),
            featureStd = featureStd.toList(),
            targetMean = targetMean,
            targetStd = targetStd
        )
        val paramsCount = inputDim * hiddenDim + hiddenDim + hiddenDim + 1
        return MlpTrainResult(
            weights = weights,
            lossHistory = lossHistory,
            r2 = r2,
            finalLoss = lossHistory.lastOrNull()?.loss ?: 0.0,
            paramsCount = paramsCount
        )
    }

    fun inferMlp(weights: MlpWeights, architecture: String, features: List<Double>): Double {
        require(features.size == weights.inputDim) {
            "Se esperaban ${weights.inputDim} entradas y se recibieron ${features.size}."
        }
        val normX = features.mapIndexed { j, v -> (v - weights.featureMean[j]) / weights.featureStd[j] }
        val a1 = DoubleArray(weights.hiddenDim)
        for (h in 0 until weights.hiddenDim) {
            var sum = weights.b1[h]
            for (i in 0 until weights.inputDim) sum += weights.w1[h][i] * normX[i]
            a1[h] = if (architecture == "LinearRegressor") sum else relu(sum)
        }
        var normOut = weights.b2[0]
        for (h in 0 until weights.hiddenDim) normOut += weights.w2[0][h] * a1[h]
        val pred = normOut * weights.targetStd + weights.targetMean
        return (pred * 10000.0).roundToInt() / 10000.0
    }

    fun quantizeInt8(weights: MlpWeights, origSizeBytes: Int): QuantizeResult {
        fun quantMat(mat: List<List<Double>>): Pair<List<List<Double>>, Double> {
            val maxAbs = mat.flatten().maxOfOrNull { abs(it) } ?: 0.0
            val scale = if (maxAbs == 0.0) 1.0 else maxAbs / 127.0
            var totalErr = 0.0
            var count = 0
            val q = mat.map { row ->
                row.map { v ->
                    val deq = (v / scale).roundToInt() * scale
                    totalErr += abs(v - deq)
                    count++
                    (deq * 10000.0).roundToInt() / 10000.0
                }
            }
            return q to (if (count == 0) 0.0 else totalErr / count)
        }
        val (q1, err1) = quantMat(weights.w1)
        val (q2, err2) = quantMat(weights.w2)
        val mae = (((err1 + err2) / 2.0) * 1_000_000.0).roundToInt() / 1_000_000.0
        val newWeights = weights.copy(w1 = q1, w2 = q2)
        return QuantizeResult(newWeights, mae, (origSizeBytes * 0.28).roundToInt().coerceAtLeast(64))
    }

    fun trainBpe(corpus: String, numMergesInput: Int = 32): BpeTrainResult {
        val trimmed = corpus.trim()
        require(trimmed.length >= 30) { "El corpus debe tener al menos 30 caracteres." }
        val numMerges = numMergesInput.coerceIn(5, 120)
        val words = trimmed.split(Regex("\\s+")).filter { it.isNotBlank() }
        var sequences = words.map { w -> w.map { it.toString() } + "</w>" }
        val baseVocab = LinkedHashSet<String>()
        sequences.forEach { seq -> seq.forEach { baseVocab.add(it) } }
        val initialTokens = sequences.sumOf { it.size }
        val merges = mutableListOf<List<String>>()

        repeat(numMerges) {
            val pairCounts = HashMap<Pair<String, String>, Int>()
            for (seq in sequences) {
                for (i in 0 until seq.size - 1) {
                    val key = seq[i] to seq[i + 1]
                    pairCounts[key] = (pairCounts[key] ?: 0) + 1
                }
            }
            val best = pairCounts.entries.maxByOrNull { it.value }
            if (best == null || best.value <= 1) return@repeat
            val (a, b) = best.key
            val merged = "$a$b"
            merges.add(listOf(a, b, merged))
            baseVocab.add(merged)
            sequences = sequences.map { seq ->
                val next = mutableListOf<String>()
                var i = 0
                while (i < seq.size) {
                    if (i < seq.size - 1 && seq[i] == a && seq[i + 1] == b) {
                        next.add(merged)
                        i += 2
                    } else {
                        next.add(seq[i])
                        i += 1
                    }
                }
                next
            }
        }
        val finalTokens = sequences.sumOf { it.size }.coerceAtLeast(1)
        val ratio = ((initialTokens.toDouble() / finalTokens) * 100.0).roundToInt() / 100.0
        val state = BpeState(baseVocab.toList(), merges, trimmed.length)
        return BpeTrainResult(state, state.vocab.size, ratio, merges.size)
    }

    fun encodeBpe(state: BpeState, text: String): BpeEncodeResult {
        val vocabIdx = state.vocab.withIndex().associate { it.value to it.index }
        val words = text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        var sequences = words.map { w -> w.map { it.toString() } + "</w>" }
        val rawChars = sequences.sumOf { it.size }
        for (merge in state.merges) {
            if (merge.size < 3) continue
            val (a, b, merged) = merge
            sequences = sequences.map { seq ->
                val next = mutableListOf<String>()
                var i = 0
                while (i < seq.size) {
                    if (i < seq.size - 1 && seq[i] == a && seq[i + 1] == b) {
                        next.add(merged)
                        i += 2
                    } else {
                        next.add(seq[i])
                        i += 1
                    }
                }
                next
            }
        }
        val tokens = sequences.flatten()
        val ids = tokens.map { vocabIdx[it] ?: -1 }
        val ratio = ((rawChars.toDouble() / max(1, tokens.size)) * 100.0).roundToInt() / 100.0
        return BpeEncodeResult(tokens, ids, ratio)
    }
}

object WarCoreHttpClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    suspend fun tryRemoteInference(
        baseUrl: String,
        apiKey: String,
        modelId: String,
        systemInstruction: String,
        prompt: String
    ): String? = withContext(Dispatchers.IO) {
        val cleanUrl = baseUrl.trim().trimEnd('/')
        if (cleanUrl.isBlank() || (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://"))) {
            return@withContext null
        }
        val endpoint = when {
            cleanUrl.endsWith("/chat/completions") || cleanUrl.endsWith("/infer") -> cleanUrl
            cleanUrl.endsWith("/v1") -> "$cleanUrl/chat/completions"
            else -> "$cleanUrl/v1/chat/completions"
        }
        val payload = JSONObject().apply {
            put("model", modelId)
            put("temperature", 0.2)
            put(
                "messages",
                JSONArray().apply {
                    put(JSONObject().put("role", "system").put("content", systemInstruction))
                    put(JSONObject().put("role", "user").put("content", prompt))
                }
            )
        }
        val reqBuilder = Request.Builder()
            .url(endpoint)
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .header("X-Nexus-Origin", "nexus-omega-android")
        if (apiKey.isNotBlank()) {
            reqBuilder.header("Authorization", "Bearer ${apiKey.trim()}")
        }
        return@withContext runCatching {
            client.newCall(reqBuilder.build()).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val raw = resp.body?.string().orEmpty()
                val obj = JSONObject(raw)
                val choices = obj.optJSONArray("choices")
                val msg = choices?.optJSONObject(0)?.optJSONObject("message")?.optString("content")
                msg?.takeIf { it.isNotBlank() }
                    ?: obj.optString("output").takeIf { it.isNotBlank() }
                    ?: obj.optString("answer").takeIf { it.isNotBlank() }
                    ?: obj.optString("text").takeIf { it.isNotBlank() }
            }
        }.getOrNull()
    }
}
