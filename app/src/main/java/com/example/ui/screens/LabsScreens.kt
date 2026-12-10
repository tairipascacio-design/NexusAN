package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.*
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NexusColors
import com.example.viewmodel.NexusUiState
import com.example.viewmodel.NexusViewModel
import java.util.Locale

@Composable
fun PredictionLabScreen(
    state: NexusUiState,
    vm: NexusViewModel
) {
    var domain by remember { mutableStateOf("macro") }
    var hypothesis by remember { mutableStateOf("") }
    var expected by remember { mutableStateOf("") }
    var confidence by remember { mutableFloatStateOf(0.70f) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            index = "05",
            title = "Prediction Lab",
            subtitle = "Formulación de hipótesis probabilísticas, Brier Score y curva de calibración"
        )

        // Calibration Summary & Curve
        InstrumentCard(accentColor = NexusColors.CyanPrimary) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiMetricCard(
                    label = "Brier Score",
                    value = state.calibration.meanBrierScore?.let { String.format(Locale.US, "%.3f", it) } ?: "N/A",
                    detail = "Menor = mejor calibración",
                    valueColor = NexusColors.CyanBright,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricCard(
                    label = "Accuracy",
                    value = state.calibration.accuracyPct?.let { "${String.format(Locale.US, "%.1f", it)}%" } ?: "N/A",
                    detail = "${state.calibration.evaluatedCount}/${state.calibration.totalPredictions} evaluadas",
                    valueColor = NexusColors.EmeraldOk,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text("CURVA DE CALIBRACIÓN (IDEAL = DIAGONAL)", style = MaterialTheme.typography.labelSmall, color = NexusColors.TextSecondary)
            Spacer(Modifier.height(6.dp))
            CalibrationCurveCanvas(bins = state.calibration.bins)
        }

        // Formulate Hypothesis Form
        InstrumentCard(accentColor = NexusColors.SpectralBlue) {
            Text("NUEVA HIPÓTESIS PROBABILÍSTICA", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
            Spacer(Modifier.height(10.dp))
            NexusChipRow(
                options = listOf("macro" to "Macro", "trading" to "Trading", "research" to "Research", "infra" to "Infra"),
                selected = domain,
                onSelect = { domain = it }
            )
            Spacer(Modifier.height(8.dp))
            NexusTextField(value = hypothesis, onValueChange = { hypothesis = it }, label = "Hipótesis", placeholder = "Ej. La volatilidad 14D caerá bajo 18%", minLines = 2, tag = "pred_hypothesis_input")
            Spacer(Modifier.height(8.dp))
            NexusTextField(value = expected, onValueChange = { expected = it }, label = "Resultado esperado", placeholder = "Criterio verificable...", tag = "pred_expected_input")
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Confianza asignada", style = MaterialTheme.typography.labelMedium, color = NexusColors.TextSecondary)
                Text("${(confidence * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
            }
            Slider(
                value = confidence,
                onValueChange = { confidence = it },
                valueRange = 0.05f..0.95f,
                modifier = Modifier.testTag("pred_confidence_slider")
            )
            NexusPrimaryButton(
                text = "Registrar Predicción",
                onClick = {
                    vm.createPrediction(hypothesis, domain, expected, confidence.toDouble())
                    hypothesis = ""
                    expected = ""
                },
                enabled = hypothesis.isNotBlank() && expected.isNotBlank(),
                loading = state.busyAction == "pred_add",
                tag = "create_prediction_button",
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Prediction Cards
        state.predictions.forEach { pred ->
            InstrumentCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(text = pred.domain, color = NexusColors.SpectralBlue)
                    StatusPill(
                        text = if (pred.status == "evaluated") {
                            if (pred.outcomeCorrect == true) "ACERTÓ" else "FALLÓ"
                        } else "PENDIENTE · ${(pred.confidence * 100).toInt()}%",
                        color = when {
                            pred.status != "evaluated" -> NexusColors.AmberWarn
                            pred.outcomeCorrect == true -> NexusColors.EmeraldOk
                            else -> NexusColors.RoseError
                        }
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(pred.hypothesis, style = MaterialTheme.typography.titleSmall, color = NexusColors.TextPrimary)
                Text("Esperado: ${pred.expectedOutcome}", style = MaterialTheme.typography.bodySmall, color = NexusColors.TextSecondary)
                if (pred.brierScore != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Confianza ${(pred.confidence * 100).toInt()}% · Brier = ${String.format(Locale.US, "%.4f", pred.brierScore)}",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = NexusColors.CyanBright
                    )
                }
                if (pred.status == "pending") {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NexusPrimaryButton(
                            text = "Acertó",
                            onClick = { vm.evaluatePrediction(pred.id, "Confirmado por observación", true) },
                            containerColor = NexusColors.EmeraldOk,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = { vm.evaluatePrediction(pred.id, "Refutado por observación", false) },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text("Falló", color = NexusColors.RoseError)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StrategyLabScreen(
    state: NexusUiState,
    vm: NexusViewModel
) {
    var name by remember { mutableStateOf("Momentum Defensivo EMA") }
    var domain by remember { mutableStateOf("trading") }
    var objective by remember { mutableStateOf("Capturar tendencia alcista acotando drawdown máximo bajo 8%") }
    var algo by remember { mutableStateOf("ema_crossover") }
    var riskPct by remember { mutableStateOf("15") }
    var stopLossPct by remember { mutableStateOf("3.5") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            index = "06",
            title = "Strategy Lab",
            subtitle = "Diseño de estrategias, alternativas evaluadas y backtesting cuantitativo (analysis_only)"
        )

        InstrumentCard(accentColor = NexusColors.CyanPrimary) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("SIMULADOR CUANTITATIVO", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
                StatusPill(text = "ANALYSIS ONLY", color = NexusColors.EmeraldOk)
            }
            Spacer(Modifier.height(10.dp))
            NexusTextField(value = name, onValueChange = { name = it }, label = "Nombre de estrategia", tag = "strat_name_input")
            Spacer(Modifier.height(8.dp))
            NexusChipRow(
                options = listOf("trading" to "Trading", "operations" to "Operations", "research" to "Research"),
                selected = domain,
                onSelect = { domain = it }
            )
            Spacer(Modifier.height(8.dp))
            NexusChipRow(
                options = listOf(
                    "ema_crossover" to "EMA 8/21",
                    "rsi_reversion" to "RSI 14 Reversion",
                    "volatility_breakout" to "Vol Breakout"
                ),
                selected = algo,
                onSelect = { algo = it }
            )
            Spacer(Modifier.height(8.dp))
            NexusTextField(value = objective, onValueChange = { objective = it }, label = "Objetivo estratégico", minLines = 2, tag = "strat_obj_input")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NexusTextField(value = riskPct, onValueChange = { riskPct = it }, label = "Exposición %", mono = true, modifier = Modifier.weight(1f))
                NexusTextField(value = stopLossPct, onValueChange = { stopLossPct = it }, label = "Stop-Loss %", mono = true, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            NexusPrimaryButton(
                text = "Simular y Ejecutar Backtest",
                onClick = {
                    vm.simulateStrategy(
                        name = name,
                        domain = domain,
                        objective = objective,
                        algo = algo,
                        riskPct = riskPct.toDoubleOrNull() ?: 15.0,
                        stopLossPct = stopLossPct.toDoubleOrNull() ?: 3.5
                    )
                },
                enabled = name.isNotBlank() && objective.isNotBlank(),
                loading = state.busyAction == "strat_sim",
                tag = "simulate_strategy_button",
                modifier = Modifier.fillMaxWidth()
            )
        }

        val latest = state.strategies.firstOrNull()
        if (latest != null) {
            latest.backtestMetrics?.let { bt ->
                InstrumentCard(accentColor = NexusColors.EmeraldOk) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("BACKTEST · ${latest.name}", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright, modifier = Modifier.weight(1f))
                        StatusPill(text = bt.trendRegime, color = NexusColors.SpectralBlue)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KpiMetricCard(
                            label = "Return",
                            value = "${String.format(Locale.US, "%.1f", bt.totalReturnPct)}%",
                            detail = "${bt.tradesCount} trades",
                            valueColor = if (bt.totalReturnPct >= 0) NexusColors.EmeraldOk else NexusColors.RoseError,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMetricCard(
                            label = "Sharpe",
                            value = String.format(Locale.US, "%.2f", bt.sharpeRatio),
                            detail = "PF ${String.format(Locale.US, "%.2f", bt.profitFactor)}",
                            valueColor = NexusColors.CyanBright,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMetricCard(
                            label = "Max DD",
                            value = "${String.format(Locale.US, "%.1f", bt.maxDrawdownPct)}%",
                            detail = "VaR95 ${String.format(Locale.US, "%.1f", bt.var95Pct)}%",
                            valueColor = NexusColors.AmberWarn,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Win Rate: ${String.format(Locale.US, "%.1f", bt.winRatePct)}% · Vol Anualizada: ${String.format(Locale.US, "%.1f", bt.annualizedVolPct)}%",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = NexusColors.TextSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    PrecisionLineChart(
                        primaryValues = bt.equityCurve.map { it.equity },
                        primaryColor = NexusColors.EmeraldOk
                    )
                }
            }

            // 3 Evaluated Alternatives
            InstrumentCard {
                Text("ALTERNATIVAS EVALUADAS", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
                Spacer(Modifier.height(8.dp))
                latest.alternatives.forEach { alt ->
                    Surface(
                        color = NexusColors.DeepSurface,
                        border = BorderStroke(1.dp, NexusColors.BorderSubtle),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(alt.name, style = MaterialTheme.typography.titleSmall, color = NexusColors.TextPrimary)
                                Text(
                                    "Score ${(alt.expectedScore * 100).toInt()} · ${alt.riskLevel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NexusColors.CyanBright
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(alt.rationale, style = MaterialTheme.typography.bodySmall, color = NexusColors.TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BenchmarkScreen(
    state: NexusUiState,
    vm: NexusViewModel
) {
    var versionTag by remember { mutableStateOf("") }
    var selectedRunId by remember(state.benchmarkRuns) { mutableStateOf(state.benchmarkRuns.firstOrNull()?.id) }

    var newCategory by remember { mutableStateOf("reasoning") }
    var newPrompt by remember { mutableStateOf("") }
    var newExpected by remember { mutableStateOf("") }
    var newKeywords by remember { mutableStateOf("brier, calibración") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            index = "09",
            title = "Intelligence Benchmark",
            subtitle = "Suite holdout reproducible (${state.benchmarkCases.size} casos) y detector de regresiones"
        )

        InstrumentCard(accentColor = NexusColors.CyanPrimary) {
            NexusTextField(
                value = versionTag,
                onValueChange = { versionTag = it },
                label = "Etiqueta de versión (opcional)",
                placeholder = state.config.activeVersion,
                tag = "benchmark_version_input"
            )
            Spacer(Modifier.height(10.dp))
            NexusPrimaryButton(
                text = "Ejecutar Suite Holdout",
                onClick = { vm.runBenchmark(versionTag) },
                loading = state.busyAction == "bench_run",
                tag = "run_benchmark_button",
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (state.benchmarkRuns.isNotEmpty()) {
            NexusChipRow(
                options = state.benchmarkRuns.take(6).map { it.id to "${it.versionTag} (${it.id.takeLast(4)})" },
                selected = selectedRunId ?: state.benchmarkRuns.first().id,
                onSelect = { selectedRunId = it }
            )

            val run = state.benchmarkRuns.find { it.id == selectedRunId } ?: state.benchmarkRuns.first()

            // Scientific Metrics Grid
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    label = "Accuracy",
                    value = run.accuracy?.let { "${(it * 100).toInt()}%" } ?: "-",
                    detail = "Holdout general",
                    valueColor = NexusColors.EmeraldOk,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricCard(
                    label = "Retrieval",
                    value = run.memoryRetrievalScore?.let { "${(it * 100).toInt()}%" } ?: "-",
                    detail = "Vector 128D",
                    valueColor = NexusColors.CyanBright,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricCard(
                    label = "Latency",
                    value = "${run.latencyMs ?: 0}",
                    unit = "ms",
                    detail = "Media por caso",
                    valueColor = NexusColors.SpectralBlue,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    label = "Calibration",
                    value = run.calibration?.let { String.format(Locale.US, "%.2f", it) } ?: "-",
                    detail = "Err ${run.predictionError?.let { String.format(Locale.US, "%.3f", it) } ?: "-"}",
                    modifier = Modifier.weight(1f)
                )
                KpiMetricCard(
                    label = "Task Comp.",
                    value = run.taskCompletionRate?.let { "${(it * 100).toInt()}%" } ?: "-",
                    detail = "Regresiones: ${run.regressions.size}",
                    valueColor = if (run.regressions.isNotEmpty()) NexusColors.RoseError else NexusColors.EmeraldOk,
                    modifier = Modifier.weight(1f)
                )
            }

            if (run.regressions.isNotEmpty()) {
                InstrumentCard(accentColor = NexusColors.RoseError) {
                    Text("ALERTAS DE REGRESIÓN DETECTADAS", style = MaterialTheme.typography.labelMedium, color = NexusColors.RoseError)
                    Spacer(Modifier.height(6.dp))
                    run.regressions.forEach { reg ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 3.dp)
                        ) {
                            Icon(Icons.Filled.Warning, contentDescription = "Regresión", tint = NexusColors.RoseError, modifier = Modifier.size(16.dp))
                            Text(
                                "${reg.metric}: ${String.format(Locale.US, "%.3f", reg.previous)} → ${String.format(Locale.US, "%.3f", reg.current)} (${String.format(Locale.US, "%.3f", reg.delta)})",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = NexusColors.TextPrimary
                            )
                        }
                    }
                }
            }

            // Case-by-case Results
            InstrumentCard {
                Text("RESULTADOS POR CASO (${run.details.size})", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
                Spacer(Modifier.height(8.dp))
                run.details.forEach { det ->
                    Surface(
                        color = NexusColors.DeepSurface,
                        border = BorderStroke(1.dp, if (det.passed) NexusColors.EmeraldOk.copy(alpha = 0.3f) else NexusColors.RoseError.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        if (det.passed) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                        contentDescription = if (det.passed) "Caso aprobado" else "Caso fallido",
                                        tint = if (det.passed) NexusColors.EmeraldOk else NexusColors.RoseError,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text("${det.caseId} · ${det.category}", style = MaterialTheme.typography.labelMedium, color = NexusColors.TextPrimary)
                                }
                                Text("${(det.score * 100).toInt()}% · ${det.latencyMs}ms", style = MaterialTheme.typography.labelSmall, color = NexusColors.CyanBright)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(det.note, style = MaterialTheme.typography.bodySmall, color = NexusColors.TextSecondary)
                        }
                    }
                }
            }
        }

        // Add Custom Holdout Case
        InstrumentCard {
            Text("AÑADIR CASO HOLDOUT PERSONALIZADO", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
            Spacer(Modifier.height(8.dp))
            NexusChipRow(
                options = listOf("reasoning" to "Reasoning", "retrieval" to "Retrieval", "numeric_holdout" to "Numeric"),
                selected = newCategory,
                onSelect = { newCategory = it }
            )
            Spacer(Modifier.height(8.dp))
            NexusTextField(value = newPrompt, onValueChange = { newPrompt = it }, label = "Prompt o consulta", tag = "bench_prompt_input")
            Spacer(Modifier.height(8.dp))
            NexusTextField(value = newExpected, onValueChange = { newExpected = it }, label = "Respuesta esperada", tag = "bench_expected_input")
            Spacer(Modifier.height(8.dp))
            NexusTextField(value = newKeywords, onValueChange = { newKeywords = it }, label = "Palabras clave (CSV)", tag = "bench_keywords_input")
            Spacer(Modifier.height(10.dp))
            NexusPrimaryButton(
                text = "Guardar Caso en Suite",
                onClick = {
                    vm.addBenchmarkCase(newCategory, newPrompt, newExpected, newKeywords)
                    newPrompt = ""
                    newExpected = ""
                },
                enabled = newPrompt.isNotBlank() && newExpected.isNotBlank(),
                tag = "add_benchmark_case_button",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
