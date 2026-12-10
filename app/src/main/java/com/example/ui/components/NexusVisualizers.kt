package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.*
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NexusColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LivingNeuralCoreVisualizer(
    coreState: OperationalState,
    engineStatuses: Map<EngineId, EngineRuntimeStatus>,
    tracesTotal: Int,
    memoriesCount: Int,
    activeModel: String,
    onNavigate: (NexusPanel) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "neural_core")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (coreState == OperationalState.IDLE) 18000 else 7000, easing = LinearEasing)
        ),
        label = "orbit"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )

    val coreColor = operationalStateColor(coreState)
    val engines = EngineId.entries

    InstrumentCard(modifier = modifier.fillMaxWidth(), accentColor = coreColor) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "NEURAL CORE TOPOLOGY",
                    style = MaterialTheme.typography.labelMedium,
                    color = NexusColors.CyanBright
                )
                Text(
                    text = "Router: $activeModel · $tracesTotal trazas · $memoriesCount memorias",
                    style = MaterialTheme.typography.labelSmall,
                    color = NexusColors.TextSecondary
                )
            }
            StatusPill(text = coreState.name, color = coreColor)
        }

        Spacer(Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(215.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxR = minOf(size.width, size.height) * 0.41f
                val innerR = maxR * 0.42f

                // Radial core glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(coreColor.copy(alpha = 0.24f), Color.Transparent),
                        center = center,
                        radius = maxR * 1.15f
                    ),
                    radius = maxR * 1.15f,
                    center = center
                )

                // Outer dashed orbital ring
                drawCircle(
                    color = NexusColors.CyanPrimary.copy(alpha = 0.28f),
                    radius = maxR,
                    center = center,
                    style = Stroke(width = 1.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), orbitAngle))
                )

                // Mid telemetry ring
                drawCircle(
                    color = NexusColors.SpectralBlue.copy(alpha = 0.22f),
                    radius = maxR * 0.72f,
                    center = center,
                    style = Stroke(width = 1f)
                )

                // Expanding pulse ring
                val alphaPulse = (1.24f - pulseScale).coerceIn(0f, 0.36f)
                drawCircle(
                    color = coreColor.copy(alpha = alphaPulse),
                    radius = innerR * pulseScale,
                    center = center,
                    style = Stroke(width = 2.5f)
                )

                // Engine nodes around ring
                engines.forEachIndexed { idx, engId ->
                    val rad = (idx * (360.0 / engines.size) - 90.0) * PI / 180.0
                    val nx = center.x + (maxR * cos(rad)).toFloat()
                    val ny = center.y + (maxR * sin(rad)).toFloat()
                    val nodeCenter = Offset(nx, ny)
                    val st = engineStatuses[engId]?.state ?: OperationalState.IDLE
                    val nodeColor = operationalStateColor(st)

                    drawLine(
                        color = nodeColor.copy(alpha = if (st == OperationalState.IDLE) 0.25f else 0.75f),
                        start = center,
                        end = nodeCenter,
                        strokeWidth = if (st == OperationalState.IDLE) 1.5f else 2.8f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), -orbitAngle * 0.5f)
                    )
                    drawCircle(color = NexusColors.DeepSurface, radius = 11.dp.toPx(), center = nodeCenter)
                    drawCircle(color = nodeColor, radius = 11.dp.toPx(), center = nodeCenter, style = Stroke(width = 2.dp.toPx()))
                    drawCircle(color = nodeColor, radius = 4.dp.toPx(), center = nodeCenter)
                }

                // Central Omega core
                drawCircle(color = NexusColors.DeepSurface, radius = innerR, center = center)
                drawCircle(color = coreColor, radius = innerR, center = center, style = Stroke(width = 2.5.dp.toPx()))
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Ω",
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    color = NexusColors.CyanBright
                )
                Text(
                    text = "NEXUS",
                    style = MaterialTheme.typography.labelSmall,
                    color = NexusColors.TextSecondary
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Tappable 8-Engine Matrix Grid (2 rows x 4 columns)
        val rows = engines.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { engId ->
                        val st = engineStatuses[engId] ?: EngineRuntimeStatus(engId)
                        val dotColor = operationalStateColor(st.state)
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(NexusColors.DeepSurface)
                                .border(1.dp, NexusColors.BorderSubtle, RoundedCornerShape(8.dp))
                                .clickable { onNavigate(engId.targetPanel) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = st.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NexusColors.TextPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${st.state.name} · ${st.operationsCount} ops",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NexusColors.TextMuted
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(dotColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RadarOperationalChart(
    axes: List<Pair<String, Float>>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(185.dp)
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = minOf(size.width, size.height) * 0.38f
            val n = axes.size.coerceAtLeast(3)

            // Concentric polygons
            listOf(0.33f, 0.66f, 1.0f).forEach { scale ->
                val ring = Path()
                for (i in 0 until n) {
                    val angle = (i * 2.0 * PI / n) - PI / 2.0
                    val pt = Offset(
                        center.x + (radius * scale * cos(angle)).toFloat(),
                        center.y + (radius * scale * sin(angle)).toFloat()
                    )
                    if (i == 0) ring.moveTo(pt.x, pt.y) else ring.lineTo(pt.x, pt.y)
                }
                ring.close()
                drawPath(ring, NexusColors.BorderStrong, style = Stroke(1f))
            }

            // Spokes
            for (i in 0 until n) {
                val angle = (i * 2.0 * PI / n) - PI / 2.0
                val pt = Offset(center.x + (radius * cos(angle)).toFloat(), center.y + (radius * sin(angle)).toFloat())
                drawLine(NexusColors.BorderSubtle, center, pt, strokeWidth = 1f)
            }

            // Data polygon
            val dataPath = Path()
            axes.forEachIndexed { i, (_, value) ->
                val clamped = value.coerceIn(0.08f, 1f)
                val angle = (i * 2.0 * PI / n) - PI / 2.0
                val pt = Offset(
                    center.x + (radius * clamped * cos(angle)).toFloat(),
                    center.y + (radius * clamped * sin(angle)).toFloat()
                )
                if (i == 0) dataPath.moveTo(pt.x, pt.y) else dataPath.lineTo(pt.x, pt.y)
            }
            dataPath.close()
            drawPath(dataPath, NexusColors.CyanPrimary.copy(alpha = 0.25f))
            drawPath(dataPath, NexusColors.CyanBright, style = Stroke(width = 2.dp.toPx()))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            axes.forEach { (label, value) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(label, style = MaterialTheme.typography.labelSmall, color = NexusColors.TextSecondary)
                    Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = NexusColors.CyanBright)
                }
            }
        }
    }
}

@Composable
fun PrecisionLineChart(
    primaryValues: List<Double>,
    secondaryValues: List<Double> = emptyList(),
    primaryColor: Color = NexusColors.CyanBright,
    secondaryColor: Color = NexusColors.AmberWarn,
    emptyText: String = "Sin datos suficientes para graficar.",
    modifier: Modifier = Modifier
) {
    if (primaryValues.size < 2) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(NexusColors.DeepSurface),
            contentAlignment = Alignment.Center
        ) {
            Text(emptyText, style = MaterialTheme.typography.bodySmall, color = NexusColors.TextMuted)
        }
        return
    }

    val allVals = primaryValues + secondaryValues
    val minV = allVals.minOrNull() ?: 0.0
    val maxV = allVals.maxOrNull() ?: 1.0
    val range = (maxV - minV).takeIf { it > 1e-6 } ?: 1.0

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(155.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(NexusColors.DeepSurface)
            .padding(12.dp)
    ) {
        val w = size.width
        val h = size.height
        // Horizontal grid lines
        for (g in 0..3) {
            val y = h * g / 3f
            drawLine(NexusColors.BorderSubtle, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
        }

        fun buildPath(vals: List<Double>): Path {
            val path = Path()
            vals.forEachIndexed { idx, v ->
                val x = w * idx / (vals.size - 1).coerceAtLeast(1)
                val y = h - (((v - minV) / range).toFloat() * h)
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            return path
        }

        val pPath = buildPath(primaryValues)
        val fillPath = Path().apply {
            addPath(pPath)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(listOf(primaryColor.copy(alpha = 0.24f), Color.Transparent))
        )
        drawPath(pPath, primaryColor, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))

        if (secondaryValues.size >= 2) {
            drawPath(
                buildPath(secondaryValues),
                secondaryColor,
                style = Stroke(width = 1.6.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
            )
        }
    }
}

@Composable
fun CalibrationCurveCanvas(
    bins: List<CalibrationBin>,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(NexusColors.DeepSurface)
            .padding(14.dp)
    ) {
        val w = size.width
        val h = size.height
        // Ideal calibration diagonal
        drawLine(
            color = NexusColors.TextMuted.copy(alpha = 0.5f),
            start = Offset(0f, h),
            end = Offset(w, 0f),
            strokeWidth = 1.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
        )
        val populated = bins.filter { it.count > 0 }
        if (populated.isNotEmpty()) {
            val path = Path()
            populated.forEachIndexed { idx, b ->
                val x = (b.avgConf.toFloat().coerceIn(0f, 1f)) * w
                val y = h - (b.observedAcc.toFloat().coerceIn(0f, 1f)) * h
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                drawCircle(NexusColors.CyanBright, radius = 5.dp.toPx(), center = Offset(x, y))
            }
            if (populated.size >= 2) {
                drawPath(path, NexusColors.CyanPrimary, style = Stroke(width = 2.dp.toPx()))
            }
        }
    }
}

@Composable
fun EpistemicGraphCanvas(
    nodes: List<KnowledgeNode>,
    selectedNodeId: String?,
    onSelectNode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (nodes.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(NexusColors.DeepSurface)
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val rx = size.width * 0.34f
            val ry = size.height * 0.34f
            val coords = nodes.mapIndexed { idx, n ->
                val angle = (idx * 2.0 * PI / nodes.size.coerceAtLeast(1)) - PI / 2.0
                n.id to Offset(center.x + (rx * cos(angle)).toFloat(), center.y + (ry * sin(angle)).toFloat())
            }.toMap()

            nodes.forEach { n ->
                val from = coords[n.id] ?: return@forEach
                n.relations.forEach { rel ->
                    val to = coords[rel.targetId] ?: return@forEach
                    drawLine(NexusColors.CyanPrimary.copy(alpha = 0.45f), from, to, strokeWidth = 1.6f)
                }
            }
            nodes.forEach { n ->
                val pt = coords[n.id] ?: return@forEach
                val color = when (n.epistemicState) {
                    "confirmed" -> NexusColors.EmeraldOk
                    "hypothesis" -> NexusColors.CyanBright
                    "contradictory" -> NexusColors.RoseError
                    else -> NexusColors.AmberWarn
                }
                val r = if (n.id == selectedNodeId) 12.dp.toPx() else 8.dp.toPx()
                drawCircle(color.copy(alpha = 0.25f), radius = r * 1.6f, center = pt)
                drawCircle(color, radius = r, center = pt)
            }
        }

        // Interactive node selector chips below canvas for accurate touch targets (48dp+)
        NexusChipRow(
            options = nodes.map { it.id to "${it.title.take(20)} [${it.epistemicState.take(4)}]" },
            selected = selectedNodeId ?: nodes.first().id,
            onSelect = onSelectNode
        )
    }
}
