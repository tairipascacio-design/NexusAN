package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.NexusPanel
import com.example.ui.components.*
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NexusColors
import com.example.viewmodel.NexusUiState
import com.example.viewmodel.NexusViewModel
import java.util.Locale

@Composable
fun CommandCenterScreen(
    state: NexusUiState,
    vm: NexusViewModel
) {
    var pipelineObjective by remember {
        mutableStateOf("Evaluar régimen de volatilidad BTC/USD y proponer protocolo defensivo de exposición")
    }
    var pipelineDomain by remember { mutableStateOf("trading") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        InstrumentCard(accentColor = NexusColors.CyanPrimary) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_nexus_omega_fg_1796869524432),
                    contentDescription = "Emblema del núcleo neuronal NEXUS Omega",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, NexusColors.CyanPrimary.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "01. NEURAL COMMAND CENTER",
                        style = MaterialTheme.typography.labelMedium,
                        color = NexusColors.CyanBright
                    )
                    Text(
                        text = "NEXUS Ω · ${state.config.activeVersion}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = NexusColors.TextPrimary
                    )
                    Text(
                        text = "Plataforma autónoma de investigación neuronal · SQLite local",
                        style = MaterialTheme.typography.bodySmall,
                        color = NexusColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { vm.refreshAll() },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("sync_telemetry_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Sincronizar telemetría",
                        tint = NexusColors.CyanBright
                    )
                }
            }
        }

        // 2x2 KPI Telemetry Grid
        val latestBench = state.benchmarkRuns.firstOrNull()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KpiMetricCard(
                label = "Model Router",
                value = state.config.defaultProvider.take(12),
                detail = "${state.models.size} modelos · ${state.config.reasoningDepth}",
                valueColor = NexusColors.CyanBright,
                modifier = Modifier.weight(1f)
            )
            KpiMetricCard(
                label = "Memory Vault",
                value = "${state.memories.size}",
                unit = "regs",
                detail = "${state.knowledgeNodes.size} nodos · ${state.consolidations.count { it.status == "pending" }} pend.",
                valueColor = NexusColors.EmeraldOk,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KpiMetricCard(
                label = "Flight Recorder",
                value = "${state.flightTraces.size}",
                unit = "trazas",
                detail = if (latestBench?.accuracy != null) {
                    "Bench acc: ${(latestBench.accuracy * 100).toInt()}%"
                } else {
                    "Modo: ${state.config.tradingMode}"
                },
                valueColor = NexusColors.SpectralBlue,
                modifier = Modifier.weight(1f)
            )
            KpiMetricCard(
                label = "SQLite & Aprob.",
                value = "${state.dbSizeKb} KB",
                detail = "${state.pendingApprovalsCount} aprobaciones pendientes",
                valueColor = if (state.pendingApprovalsCount > 0) NexusColors.AmberWarn else NexusColors.TextPrimary,
                modifier = Modifier.weight(1f)
            )
        }

        // Living Neural Core Topology + Tappable 8-Engine Matrix
        LivingNeuralCoreVisualizer(
            coreState = state.coreState,
            engineStatuses = state.engineStatuses,
            tracesTotal = state.flightTraces.size,
            memoriesCount = state.memories.size,
            activeModel = state.config.defaultProvider,
            onNavigate = { vm.navigateTo(it) }
        )

        // Autonomous 5-Stage Pipeline
        InstrumentCard(accentColor = NexusColors.SpectralBlue) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AUTONOMOUS 5-STAGE PIPELINE",
                        style = MaterialTheme.typography.labelMedium,
                        color = NexusColors.CyanBright
                    )
                    Text(
                        text = "Memory → Cognitive → Prediction → Strategy → Flight Trace",
                        style = MaterialTheme.typography.bodySmall,
                        color = NexusColors.TextSecondary
                    )
                }
                StatusPill(text = "ANALYSIS ONLY", color = NexusColors.EmeraldOk)
            }

            Spacer(Modifier.height(12.dp))

            NexusChipRow(
                options = listOf("trading" to "Trading", "research" to "Research", "operations" to "Operations"),
                selected = pipelineDomain,
                onSelect = { pipelineDomain = it }
            )

            Spacer(Modifier.height(10.dp))

            NexusTextField(
                value = pipelineObjective,
                onValueChange = { pipelineObjective = it },
                label = "Objetivo del pipeline autónomo",
                placeholder = "Describe el problema científico, operativo o cuantitativo...",
                minLines = 2,
                maxLines = 4,
                tag = "pipeline_objective_input"
            )

            Spacer(Modifier.height(12.dp))

            NexusPrimaryButton(
                text = "Ejecutar Pipeline 5 Etapas",
                onClick = { vm.runPipeline(pipelineObjective, pipelineDomain) },
                enabled = pipelineObjective.isNotBlank(),
                loading = state.busyAction == "pipeline",
                tag = "run_pipeline_button",
                modifier = Modifier.fillMaxWidth()
            )

            val activeRun = state.latestPipelineRun ?: state.pipelineRuns.firstOrNull()
            if (activeRun != null) {
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = NexusColors.BorderSubtle)
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ÚLTIMA EJECUCIÓN · ${activeRun.id}",
                        style = MaterialTheme.typography.labelMedium,
                        color = NexusColors.CyanBright
                    )
                    Text(
                        text = "${activeRun.totalLatencyMs} ms · Incert. ${String.format(Locale.US, "%.2f", activeRun.uncertaintyScore)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NexusColors.TextSecondary
                    )
                }
                Spacer(Modifier.height(8.dp))
                activeRun.stages.forEachIndexed { idx, st ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(NexusColors.DeepSurface)
                            .border(1.dp, NexusColors.BorderSubtle, RoundedCornerShape(8.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "0${idx + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            color = NexusColors.CyanBright
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${st.engine} · ${st.action}",
                                style = MaterialTheme.typography.labelMedium,
                                color = NexusColors.TextPrimary
                            )
                            Text(
                                text = st.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = NexusColors.TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${st.latencyMs}ms",
                            style = MaterialTheme.typography.labelSmall,
                            color = NexusColors.EmeraldOk
                        )
                    }
                }
            }
        }

        // Operational Radar Chart
        InstrumentCard {
            Text(
                text = "RADAR OPERATIVO DE SUBSISTEMAS",
                style = MaterialTheme.typography.labelMedium,
                color = NexusColors.CyanBright
            )
            Spacer(Modifier.height(8.dp))
            val benchAcc = latestBench?.accuracy?.toFloat() ?: 0.78f
            val memScore = (state.memories.size.coerceAtMost(20) / 20f).coerceAtLeast(0.35f)
            val predCal = state.calibration.meanBrierScore?.let { (1.0 - it).toFloat().coerceIn(0.2f, 1f) } ?: 0.72f
            val stratScore = if (state.strategies.isNotEmpty()) 0.85f else 0.45f
            val govScore = if (state.apiKeys.any { !it.revoked }) 0.92f else 0.6f
            RadarOperationalChart(
                axes = listOf(
                    "Cognición" to benchAcc,
                    "Memoria" to memScore,
                    "Calibración" to predCal,
                    "Estrategia" to stratScore,
                    "Gobernanza" to govScore
                )
            )
        }

        // Recent Flight Traces
        InstrumentCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TRAZAS RECIENTES · FLIGHT RECORDER",
                    style = MaterialTheme.typography.labelMedium,
                    color = NexusColors.CyanBright
                )
                TextButton(
                    onClick = { vm.navigateTo(NexusPanel.FLIGHT_RECORDER) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Ver todas", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
                }
            }
            if (state.flightTraces.isEmpty()) {
                Text(
                    text = "Sin trazas registradas aún. Ejecuta un pipeline o consulta cognitiva.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NexusColors.TextMuted
                )
            } else {
                state.flightTraces.take(4).forEach { trace ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(NexusColors.DeepSurface)
                            .border(1.dp, NexusColors.BorderSubtle, RoundedCornerShape(8.dp))
                            .clickable { vm.navigateTo(NexusPanel.FLIGHT_RECORDER, trace.traceId) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${trace.traceId} · ${trace.engine}",
                                style = MaterialTheme.typography.labelMedium,
                                color = NexusColors.CyanBright
                            )
                            Text(
                                text = trace.inputSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = NexusColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${trace.latencyMs}ms",
                            style = MaterialTheme.typography.labelSmall,
                            color = NexusColors.TextSecondary
                        )
                    }
                }
            }
        }

        // Recent Audit Logs
        InstrumentCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "REGISTRO DE AUDITORÍA RECIENTE",
                    style = MaterialTheme.typography.labelMedium,
                    color = NexusColors.CyanBright
                )
                TextButton(
                    onClick = { vm.navigateTo(NexusPanel.SECURITY_GOVERNANCE) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Gobernanza", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
                }
            }
            state.auditLogs.take(4).forEach { log ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${log.module.uppercase()} · ${log.action}",
                            style = MaterialTheme.typography.labelMedium,
                            color = NexusColors.TextPrimary
                        )
                        Text(
                            text = "${log.actor} → ${log.resource}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NexusColors.TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    StatusPill(
                        text = log.decision,
                        color = when (log.decision) {
                            "allow" -> NexusColors.EmeraldOk
                            "deny" -> NexusColors.RoseError
                            else -> NexusColors.AmberWarn
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun NeuralCoreScreen(
    state: NexusUiState,
    vm: NexusViewModel
) {
    var mode by remember { mutableStateOf("think") }
    var model by remember { mutableStateOf(state.config.defaultProvider) }
    var depth by remember { mutableStateOf(state.config.reasoningDepth) }
    var prompt by remember {
        mutableStateOf("Analiza las dependencias críticas entre la consolidación de memoria y la calibración del Prediction Lab.")
    }
    var useMemory by remember { mutableStateOf(true) }
    var persistEpisode by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            index = "02",
            title = "Neural Core",
            subtitle = "Cognitive Engine · descomposición epistémica, inyección de memoria y trazas forenses"
        )

        InstrumentCard(accentColor = NexusColors.CyanPrimary) {
            Text("MODO DE OPERACIÓN", style = MaterialTheme.typography.labelSmall, color = NexusColors.TextSecondary)
            Spacer(Modifier.height(6.dp))
            NexusChipRow(
                options = listOf("think" to "Think (Síntesis)", "analyze" to "Analyze (Auditoría)"),
                selected = mode,
                onSelect = { mode = it }
            )

            Spacer(Modifier.height(12.dp))
            Text("PERFIL WARCORE & PROFUNDIDAD", style = MaterialTheme.typography.labelSmall, color = NexusColors.TextSecondary)
            Spacer(Modifier.height(6.dp))
            NexusChipRow(
                options = listOf(
                    "warcore-local-v1" to "warcore-local-v1",
                    "warcore-core" to "warcore-core",
                    "nexus-verify-mlp" to "nexus-verify-mlp"
                ),
                selected = model,
                onSelect = { model = it }
            )
            Spacer(Modifier.height(8.dp))
            NexusChipRow(
                options = listOf("LOW" to "LOW", "MEDIUM" to "MEDIUM", "HIGH" to "HIGH"),
                selected = depth,
                onSelect = { depth = it }
            )

            Spacer(Modifier.height(12.dp))
            NexusTextField(
                value = prompt,
                onValueChange = { prompt = it },
                label = "Consulta cognitiva",
                placeholder = "Introduce una pregunta técnica, hipótesis o problema estructurado...",
                minLines = 3,
                maxLines = 6,
                tag = "cognitive_prompt_input"
            )

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { useMemory = !useMemory },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = useMemory, onCheckedChange = { useMemory = it })
                Text(
                    "Inyectar contexto vectorial de Memory Vault y Knowledge Graph",
                    style = MaterialTheme.typography.bodySmall,
                    color = NexusColors.TextPrimary
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { persistEpisode = !persistEpisode },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = persistEpisode, onCheckedChange = { persistEpisode = it })
                Text(
                    "Persistir resultado como memoria episódica auditable",
                    style = MaterialTheme.typography.bodySmall,
                    color = NexusColors.TextPrimary
                )
            }

            Spacer(Modifier.height(10.dp))
            NexusPrimaryButton(
                text = "Ejecutar Cognitive Engine",
                onClick = { vm.runCognitive(prompt, mode, model, depth, useMemory, persistEpisode) },
                enabled = prompt.isNotBlank(),
                loading = state.busyAction == "cognitive",
                tag = "run_cognitive_button",
                modifier = Modifier.fillMaxWidth()
            )
        }

        val result = state.latestCognitiveResult
        if (result != null) {
            InstrumentCard(accentColor = NexusColors.EmeraldOk) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CONCLUSIÓN ESTRUCTURADA · ${result.traceId}",
                        style = MaterialTheme.typography.labelMedium,
                        color = NexusColors.CyanBright
                    )
                    StatusPill(
                        text = "Incert. ${String.format(Locale.US, "%.2f", result.uncertaintyScore)}",
                        color = if (result.uncertaintyScore < 0.35) NexusColors.EmeraldOk else NexusColors.AmberWarn
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Proveedor: ${result.provider} · Profundidad: ${result.reasoningDepth} · ${result.latencyMs} ms",
                    style = MaterialTheme.typography.labelSmall,
                    color = NexusColors.TextMuted
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = result.answer,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NexusColors.TextPrimary
                )

                if (result.recommendedActions.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text("ACCIONES RECOMENDADAS", style = MaterialTheme.typography.labelMedium, color = NexusColors.EmeraldOk)
                    Spacer(Modifier.height(6.dp))
                    result.recommendedActions.forEach { act ->
                        Row(
                            modifier = Modifier.padding(vertical = 3.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = "Acción recomendada",
                                tint = NexusColors.EmeraldOk,
                                modifier = Modifier.size(16.dp).padding(top = 2.dp)
                            )
                            Text(act, style = MaterialTheme.typography.bodySmall, color = NexusColors.TextPrimary)
                        }
                    }
                }

                if (result.contradictions.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text("CONTRADICCIONES Y RIESGOS", style = MaterialTheme.typography.labelMedium, color = NexusColors.AmberWarn)
                    Spacer(Modifier.height(6.dp))
                    result.contradictions.forEach { risk ->
                        Row(
                            modifier = Modifier.padding(vertical = 3.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Filled.Warning,
                                contentDescription = "Alerta de riesgo",
                                tint = NexusColors.AmberWarn,
                                modifier = Modifier.size(16.dp).padding(top = 2.dp)
                            )
                            Text(risk, style = MaterialTheme.typography.bodySmall, color = NexusColors.TextSecondary)
                        }
                    }
                }

                if (result.stages.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text("ETAPAS DE RAZONAMIENTO", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
                    Spacer(Modifier.height(6.dp))
                    result.stages.forEach { st ->
                        Surface(
                            color = NexusColors.DeepSurface,
                            border = BorderStroke(1.dp, NexusColors.BorderSubtle),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = st.stage.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NexusColors.CyanBright
                                )
                                Text(
                                    text = st.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NexusColors.TextPrimary
                                )
                            }
                        }
                    }
                }

                if (result.memoryUsed.isNotEmpty() || result.knowledgeUsed.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text("CONTEXTO RECUPERADO", style = MaterialTheme.typography.labelMedium, color = NexusColors.SpectralBlue)
                    Spacer(Modifier.height(4.dp))
                    (result.memoryUsed + result.knowledgeUsed).forEach { ctx ->
                        Text(
                            text = "• $ctx",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = NexusColors.TextSecondary,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { vm.navigateTo(NexusPanel.FLIGHT_RECORDER, result.traceId) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Inspeccionar traza", tint = NexusColors.CyanBright)
                    Spacer(Modifier.width(6.dp))
                    Text("Inspeccionar traza en Flight Recorder", color = NexusColors.CyanBright)
                }
            }
        }
    }
}
