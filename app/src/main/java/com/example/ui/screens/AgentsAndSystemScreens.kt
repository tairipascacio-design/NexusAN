package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.*
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NexusColors
import com.example.viewmodel.NexusUiState
import com.example.viewmodel.NexusViewModel
import java.util.Locale

@Composable
fun AgentOrchestratorScreen(
    state: NexusUiState,
    vm: NexusViewModel
) {
    var selectedAgentId by remember(state.agents) { mutableStateOf(state.agents.firstOrNull()?.id ?: "") }
    var goal by remember { mutableStateOf("Auditar consistencia del grafo epistémico y resumir brechas críticas") }
    var requireExternal by remember { mutableStateOf(false) }

    var dagName by remember { mutableStateOf("Investigación Multi-Agente v1") }
    var dagObjective by remember { mutableStateOf("Sintetizar estrategia cuantitativa y validar con auditoría") }
    var dagUseGate by remember { mutableStateOf(true) }

    var newAgentName by remember { mutableStateOf("") }
    var newAgentRole by remember { mutableStateOf("Research Analyst") }
    var newAgentCaps by remember { mutableStateOf("memory_search, cognitive_audit") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            index = "07",
            title = "Agent Orchestrator",
            subtitle = "Despacho de agentes, flujos DAG multi-agente y compuerta humana de aprobación"
        )

        // Dispatch Single Task
        InstrumentCard(accentColor = NexusColors.CyanPrimary) {
            Text("DESPACHAR TAREA A AGENTE", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
            Spacer(Modifier.height(8.dp))
            if (state.agents.isNotEmpty()) {
                NexusChipRow(
                    options = state.agents.map { it.id to it.name },
                    selected = selectedAgentId,
                    onSelect = { selectedAgentId = it }
                )
            }
            Spacer(Modifier.height(8.dp))
            NexusTextField(value = goal, onValueChange = { goal = it }, label = "Objetivo de la tarea", minLines = 2, tag = "agent_goal_input")
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { requireExternal = !requireExternal },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Compuerta de aprobación humana (acción externa)", style = MaterialTheme.typography.bodySmall, color = NexusColors.TextPrimary, modifier = Modifier.weight(1f))
                Switch(checked = requireExternal, onCheckedChange = { requireExternal = it })
            }
            Spacer(Modifier.height(8.dp))
            NexusPrimaryButton(
                text = "Despachar Tarea",
                onClick = { vm.dispatchAgentTask(selectedAgentId, goal, requireExternal) },
                enabled = selectedAgentId.isNotBlank() && goal.isNotBlank(),
                loading = state.busyAction == "ag_task",
                tag = "dispatch_agent_button",
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 3-Node DAG Multi-Agent Launcher
        InstrumentCard(accentColor = NexusColors.SpectralBlue) {
            Text("ORQUESTADOR DAG MULTI-AGENTE (3 NODOS)", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
            Spacer(Modifier.height(8.dp))
            NexusTextField(value = dagName, onValueChange = { dagName = it }, label = "Nombre del flujo DAG", tag = "dag_name_input")
            Spacer(Modifier.height(8.dp))
            NexusTextField(value = dagObjective, onValueChange = { dagObjective = it }, label = "Objetivo compartido", minLines = 2, tag = "dag_obj_input")
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Pausar nodo final para aprobación", style = MaterialTheme.typography.bodySmall, color = NexusColors.TextPrimary)
                Switch(checked = dagUseGate, onCheckedChange = { dagUseGate = it })
            }
            NexusPrimaryButton(
                text = "Lanzar Flujo DAG",
                onClick = { vm.launchDag(dagName, dagObjective, dagUseGate) },
                enabled = dagName.isNotBlank() && dagObjective.isNotBlank(),
                loading = state.busyAction == "ag_dag",
                tag = "launch_dag_button",
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Persisted DAG Workflows
        if (state.agentWorkflows.isNotEmpty()) {
            InstrumentCard {
                Text("FLUJOS DAG ACTIVOS (${state.agentWorkflows.size})", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
                Spacer(Modifier.height(8.dp))
                state.agentWorkflows.take(4).forEach { wf ->
                    Surface(
                        color = NexusColors.DeepSurface,
                        border = BorderStroke(1.dp, NexusColors.BorderSubtle),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(wf.name, style = MaterialTheme.typography.titleSmall, color = NexusColors.TextPrimary)
                                StatusPill(text = wf.status, color = if (wf.status == "completed") NexusColors.EmeraldOk else NexusColors.AmberWarn)
                            }
                            wf.nodes.forEach { n ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${n.nodeKey}: ${n.goal.take(42)}", style = MaterialTheme.typography.bodySmall, color = NexusColors.TextSecondary, modifier = Modifier.weight(1f))
                                    StatusPill(
                                        text = n.status,
                                        color = when (n.status) {
                                            "completed" -> NexusColors.EmeraldOk
                                            "awaiting_approval" -> NexusColors.AmberWarn
                                            "rejected" -> NexusColors.RoseError
                                            else -> NexusColors.CyanPrimary
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent Agent Tasks with inline Approval Gates
        InstrumentCard {
            Text("HISTORIAL DE TAREAS (${state.agentTasks.size})", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
            Spacer(Modifier.height(8.dp))
            state.agentTasks.take(8).forEach { task ->
                Surface(
                    color = NexusColors.DeepSurface,
                    border = BorderStroke(1.dp, NexusColors.BorderSubtle),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(task.id, style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
                            StatusPill(
                                text = task.status,
                                color = when (task.status) {
                                    "completed" -> NexusColors.EmeraldOk
                                    "awaiting_approval" -> NexusColors.AmberWarn
                                    else -> NexusColors.RoseError
                                }
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(task.goal, style = MaterialTheme.typography.bodySmall, color = NexusColors.TextPrimary)
                        task.result?.let {
                            Spacer(Modifier.height(4.dp))
                            Text(it, style = MaterialTheme.typography.bodySmall, color = NexusColors.TextSecondary)
                        }
                        if (task.status == "awaiting_approval") {
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                NexusPrimaryButton(
                                    text = "Autorizar",
                                    onClick = { vm.resolveAgentTask(task.id, true) },
                                    containerColor = NexusColors.EmeraldOk,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = { vm.resolveAgentTask(task.id, false) },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) { Text("Rechazar", color = NexusColors.RoseError) }
                            }
                        }
                    }
                }
            }
        }

        // Register New Agent
        InstrumentCard {
            Text("REGISTRAR NUEVO AGENTE", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
            Spacer(Modifier.height(8.dp))
            NexusTextField(value = newAgentName, onValueChange = { newAgentName = it }, label = "Nombre del agente", tag = "new_agent_name_input")
            Spacer(Modifier.height(8.dp))
            NexusTextField(value = newAgentRole, onValueChange = { newAgentRole = it }, label = "Rol operativo")
            Spacer(Modifier.height(8.dp))
            NexusTextField(value = newAgentCaps, onValueChange = { newAgentCaps = it }, label = "Capacidades (CSV)")
            Spacer(Modifier.height(10.dp))
            NexusPrimaryButton(
                text = "Registrar Agente",
                onClick = {
                    vm.createAgent(newAgentName, newAgentRole, newAgentCaps)
                    newAgentName = ""
                },
                enabled = newAgentName.isNotBlank(),
                tag = "register_agent_button",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun FlightRecorderScreen(
    state: NexusUiState,
    vm: NexusViewModel
) {
    var search by remember { mutableStateOf("") }
    var engineFilter by remember { mutableStateOf("all") }

    var evalSummary by remember { mutableStateOf("") }
    var evalCorrect by remember { mutableStateOf(true) }
    var evalBrier by remember { mutableStateOf("") }

    val filtered = state.flightTraces.filter { tr ->
        (engineFilter == "all" || tr.engine.equals(engineFilter, ignoreCase = true)) &&
            (search.isBlank() || tr.inputSummary.contains(search, true) || tr.traceId.contains(search, true) || tr.decisionOutput.contains(search, true))
    }
    val selected = filtered.find { it.traceId == state.selectedTraceId } ?: filtered.firstOrNull()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            index = "08",
            title = "Flight Recorder",
            subtitle = "Reconstrucción forense completa de trazas cognitivas, pipelines y evaluaciones"
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiMetricCard(
                label = "Total Trazas",
                value = "${state.flightTraces.size}",
                detail = "${state.flightTraces.count { it.postEvaluation != null }} auditadas",
                valueColor = NexusColors.CyanBright,
                modifier = Modifier.weight(1f)
            )
            KpiMetricCard(
                label = "Latencia Media",
                value = "${state.flightTraces.map { it.latencyMs }.average().takeIf { !it.isNaN() }?.toLong() ?: 0}",
                unit = "ms",
                detail = "End-to-end local",
                valueColor = NexusColors.EmeraldOk,
                modifier = Modifier.weight(1f)
            )
        }

        InstrumentCard {
            NexusTextField(value = search, onValueChange = { search = it }, label = "Buscar traza por ID o contenido", tag = "flight_search_input")
            Spacer(Modifier.height(8.dp))
            NexusChipRow(
                options = listOf(
                    "all" to "Todos",
                    "cognitive" to "Cognitive",
                    "pipeline" to "Pipeline",
                    "benchmark" to "Benchmark",
                    "learning" to "Learning"
                ),
                selected = engineFilter,
                onSelect = { engineFilter = it }
            )
            Spacer(Modifier.height(10.dp))
            filtered.take(10).forEach { tr ->
                val isSel = tr.traceId == selected?.traceId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .heightIn(min = 52.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSel) NexusColors.CyanPrimary.copy(alpha = 0.16f) else NexusColors.DeepSurface)
                        .border(1.dp, if (isSel) NexusColors.CyanPrimary else NexusColors.BorderSubtle, RoundedCornerShape(8.dp))
                        .clickable { vm.selectTrace(tr.traceId) }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${tr.traceId} · ${tr.engine.uppercase()}", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
                        Text(tr.inputSummary, style = MaterialTheme.typography.bodySmall, color = NexusColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text("${tr.latencyMs}ms", style = MaterialTheme.typography.labelSmall, color = NexusColors.TextSecondary)
                }
            }
        }

        if (selected != null) {
            InstrumentCard(accentColor = NexusColors.CyanPrimary) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("RECONSTRUCCIÓN · ${selected.traceId}", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
                    StatusPill(text = selected.status, color = NexusColors.EmeraldOk)
                }
                Spacer(Modifier.height(6.dp))
                Text("Motor: ${selected.engine} · Modelo: ${selected.modelSelected} · ${selected.latencyMs} ms", style = MaterialTheme.typography.labelSmall, color = NexusColors.TextMuted)
                Spacer(Modifier.height(8.dp))
                Text("ENTRADA", style = MaterialTheme.typography.labelSmall, color = NexusColors.TextSecondary)
                Text(selected.inputSummary, style = MaterialTheme.typography.bodySmall, color = NexusColors.TextPrimary)
                Spacer(Modifier.height(8.dp))
                Text("DECISIÓN / SALIDA", style = MaterialTheme.typography.labelSmall, color = NexusColors.TextSecondary)
                Text(selected.decisionOutput, style = MaterialTheme.typography.bodyMedium, color = NexusColors.TextPrimary)

                if (selected.processingStages.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text("ETAPAS PROCESADAS", style = MaterialTheme.typography.labelSmall, color = NexusColors.CyanBright)
                    selected.processingStages.forEach { st ->
                        Text("• [${st.stage}] ${st.summary}", style = MaterialTheme.typography.bodySmall, color = NexusColors.TextSecondary)
                    }
                }
                if (selected.contextRetrieved.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text("CONTEXTO INYECTADO", style = MaterialTheme.typography.labelSmall, color = NexusColors.SpectralBlue)
                    selected.contextRetrieved.forEach { c ->
                        Text("• $c", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = NexusColors.TextMuted)
                    }
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = NexusColors.BorderSubtle)
                Spacer(Modifier.height(10.dp))
                Text("POST-EVALUACIÓN FORENSE", style = MaterialTheme.typography.labelMedium, color = NexusColors.AmberWarn)
                selected.postEvaluation?.let { pe ->
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Evaluado: ${if (pe.verifiedCorrect) "VERIFICADO" else "INCORRECTO"} · ${pe.outcomeSummary} ${pe.brierScore?.let { "· Brier $it" } ?: ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NexusColors.EmeraldOk
                    )
                }
                Spacer(Modifier.height(8.dp))
                NexusTextField(value = evalSummary, onValueChange = { evalSummary = it }, label = "Dictamen de verificación", tag = "trace_eval_input")
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    NexusTextField(value = evalBrier, onValueChange = { evalBrier = it }, label = "Brier (opc.)", mono = true, modifier = Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = evalCorrect, onCheckedChange = { evalCorrect = it })
                        Text("Correcto", style = MaterialTheme.typography.bodySmall, color = NexusColors.TextPrimary)
                    }
                }
                Spacer(Modifier.height(8.dp))
                NexusPrimaryButton(
                    text = "Guardar Post-Evaluación",
                    onClick = {
                        vm.evaluateTrace(selected.traceId, evalSummary, evalCorrect, evalBrier)
                        evalSummary = ""
                        evalBrier = ""
                    },
                    enabled = evalSummary.isNotBlank(),
                    tag = "save_trace_eval_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun SecurityGovernanceScreen(
    state: NexusUiState,
    vm: NexusViewModel
) {
    val clipboard = LocalClipboardManager.current
    var keyName by remember { mutableStateOf("") }
    var keyRole by remember { mutableStateOf("researcher") }
    var keyRpm by remember { mutableStateOf("120") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            index = "10",
            title = "Security & Governance",
            subtitle = "Compuertas de aprobación humana, emisión RBAC API Keys y auditoría inmutable"
        )

        // Pending Approvals Gate
        val pendingTasks = state.agentTasks.filter { it.status == "awaiting_approval" }
        val pendingCandidates = state.learningCandidates.filter { it.cyclePhase == "proposed" || it.cyclePhase == "evaluated" }
        InstrumentCard(accentColor = NexusColors.AmberWarn) {
            Text("APROBACIONES PENDIENTES (${pendingTasks.size + pendingCandidates.size})", style = MaterialTheme.typography.labelMedium, color = NexusColors.AmberWarn)
            Spacer(Modifier.height(8.dp))
            if (pendingTasks.isEmpty() && pendingCandidates.isEmpty()) {
                Text("Todas las compuertas están despejadas.", style = MaterialTheme.typography.bodySmall, color = NexusColors.EmeraldOk)
            } else {
                pendingTasks.forEach { t ->
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Text("Agente · ${t.goal}", style = MaterialTheme.typography.bodySmall, color = NexusColors.TextPrimary)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NexusPrimaryButton(text = "Autorizar", onClick = { vm.resolveAgentTask(t.id, true) }, containerColor = NexusColors.EmeraldOk, modifier = Modifier.weight(1f))
                            OutlinedButton(onClick = { vm.resolveAgentTask(t.id, false) }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                Text("Denegar", color = NexusColors.RoseError)
                            }
                        }
                    }
                }
                pendingCandidates.forEach { c ->
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Text("Learning · ${c.candidateVersion} (${c.cyclePhase})", style = MaterialTheme.typography.bodySmall, color = NexusColors.TextPrimary)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NexusPrimaryButton(
                                text = if (c.cyclePhase == "proposed") "Evaluar" else "Promover",
                                onClick = { vm.updateLearning(c.id, if (c.cyclePhase == "proposed") "evaluated" else "promoted") },
                                containerColor = NexusColors.EmeraldOk,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(onClick = { vm.updateLearning(c.id, "rejected") }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                Text("Rechazar", color = NexusColors.RoseError)
                            }
                        }
                    }
                }
            }
        }

        // Issue RBAC API Key
        InstrumentCard(accentColor = NexusColors.CyanPrimary) {
            Text("EMITIR CREDENCIAL RBAC API KEY", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
            Spacer(Modifier.height(8.dp))
            NexusTextField(value = keyName, onValueChange = { keyName = it }, label = "Nombre de credencial", placeholder = "Ej. Cliente Cuantitativo Móvil", tag = "api_key_name_input")
            Spacer(Modifier.height(8.dp))
            NexusChipRow(
                options = listOf("admin" to "Admin", "researcher" to "Researcher", "operator" to "Operator", "readonly" to "Readonly"),
                selected = keyRole,
                onSelect = { keyRole = it }
            )
            Spacer(Modifier.height(8.dp))
            NexusTextField(value = keyRpm, onValueChange = { keyRpm = it }, label = "Rate Limit (RPM)", mono = true)
            Spacer(Modifier.height(10.dp))
            NexusPrimaryButton(
                text = "Emitir API Key",
                onClick = {
                    vm.createApiKey(keyName, keyRole, keyRpm.toIntOrNull() ?: 120)
                    keyName = ""
                },
                enabled = keyName.isNotBlank(),
                tag = "issue_api_key_button",
                modifier = Modifier.fillMaxWidth()
            )

            state.latestIssuedKey?.let { raw ->
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = NexusColors.DeepSurface,
                    border = BorderStroke(1.dp, NexusColors.EmeraldOk),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("CLAVE EMITIDA (SOLO UNA VEZ)", style = MaterialTheme.typography.labelSmall, color = NexusColors.EmeraldOk)
                            Text(raw, fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = NexusColors.TextPrimary)
                        }
                        IconButton(
                            onClick = { clipboard.setText(AnnotatedString(raw)) },
                            modifier = Modifier.size(48.dp).testTag("copy_api_key_button")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copiar API Key", tint = NexusColors.CyanBright)
                        }
                    }
                }
            }
        }

        // Issued Keys List
        InstrumentCard {
            Text("CREDENCIALES ACTIVAS Y REVOCADAS (${state.apiKeys.size})", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
            Spacer(Modifier.height(8.dp))
            state.apiKeys.forEach { k ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(NexusColors.DeepSurface)
                        .border(1.dp, NexusColors.BorderSubtle, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${k.name} [${k.role.uppercase()}]", style = MaterialTheme.typography.labelMedium, color = NexusColors.TextPrimary)
                        Text("${k.keyPrefix}••• · ${k.rateLimitRpm} RPM", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = NexusColors.TextMuted)
                    }
                    if (!k.revoked) {
                        IconButton(onClick = { vm.revokeApiKey(k.id) }, modifier = Modifier.size(44.dp)) {
                            Icon(Icons.Filled.Delete, contentDescription = "Revocar credencial", tint = NexusColors.RoseError)
                        }
                    } else {
                        StatusPill(text = "REVOCADA", color = NexusColors.RoseError)
                    }
                }
            }
        }

        // Immutable Audit Log
        InstrumentCard {
            Text("BITÁCORA DE AUDITORÍA INMUTABLE (${state.auditLogs.size})", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
            Spacer(Modifier.height(8.dp))
            state.auditLogs.take(12).forEach { log ->
                Text(
                    text = "[${log.decision.uppercase()}] ${log.module}/${log.action} · ${log.actor} → ${log.resource}",
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = NexusColors.TextSecondary,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun SystemTerminalScreen(
    state: NexusUiState,
    vm: NexusViewModel
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            index = "11",
            title = "System Terminal",
            subtitle = "Stream de eventos en tiempo real · SQLite ${state.dbSizeKb} KB · Core ${state.coreState.name}"
        )

        InstrumentCard(accentColor = NexusColors.CyanPrimary) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("LIVE EVENT BUS (${state.liveEvents.size})", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
                TextButton(onClick = { vm.refreshAll() }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Refrescar", color = NexusColors.CyanBright)
                }
            }
            Spacer(Modifier.height(6.dp))
            if (state.liveEvents.isEmpty()) {
                Text(
                    text = "> NEXUS Ω runtime listo. Ejecuta cualquier motor para observar eventos en vivo.",
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = NexusColors.EmeraldOk
                )
            } else {
                state.liveEvents.forEach { ev ->
                    val evColor = when {
                        ev.type.contains("error", true) -> NexusColors.RoseError
                        ev.module.contains("security", true) -> NexusColors.AmberWarn
                        ev.module.contains("cognitive", true) || ev.module.contains("pipeline", true) -> NexusColors.CyanBright
                        else -> NexusColors.EmeraldOk
                    }
                    Surface(
                        color = NexusColors.DeepSurface,
                        border = BorderStroke(1.dp, NexusColors.BorderSubtle),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(
                                text = "[${ev.timestamp.takeLast(9)}] ${ev.module.uppercase()} · ${ev.type}",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = evColor
                            )
                            Text(
                                text = ev.message,
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = NexusColors.TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConfigurationScreen(
    state: NexusUiState,
    vm: NexusViewModel
) {
    var provider by remember(state.config) { mutableStateOf(state.config.defaultProvider) }
    var baseUrl by remember(state.config) { mutableStateOf(state.config.warcoreBaseUrl) }
    var depth by remember(state.config) { mutableStateOf(state.config.reasoningDepth) }
    var autonomous by remember(state.config) { mutableStateOf(state.config.autonomousEnabled) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            index = "12",
            title = "Configuration",
            subtitle = "WarCore Neural Router, políticas de seguridad y persistencia local SQLite"
        )

        InstrumentCard(accentColor = NexusColors.CyanPrimary) {
            Text("PERFIL DEL MODEL ROUTER", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
            Spacer(Modifier.height(8.dp))
            NexusChipRow(
                options = listOf(
                    "warcore-local-v1" to "warcore-local-v1",
                    "warcore-core" to "warcore-core",
                    "nexus-verify-mlp" to "nexus-verify-mlp"
                ),
                selected = provider,
                onSelect = { provider = it }
            )
            Spacer(Modifier.height(10.dp))
            Text("PROFUNDIDAD DE RAZONAMIENTO", style = MaterialTheme.typography.labelSmall, color = NexusColors.TextSecondary)
            Spacer(Modifier.height(6.dp))
            NexusChipRow(
                options = listOf("LOW" to "LOW", "MEDIUM" to "MEDIUM", "HIGH" to "HIGH"),
                selected = depth,
                onSelect = { depth = it }
            )
            Spacer(Modifier.height(12.dp))
            NexusTextField(
                value = baseUrl,
                onValueChange = { baseUrl = it },
                label = "WarCore / OpenAI-Compatible Endpoint URL (opcional)",
                placeholder = "https://warcore.example.com/v1/chat/completions",
                mono = true,
                tag = "config_warcore_url_input"
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Credencial WarCore", style = MaterialTheme.typography.labelMedium, color = NexusColors.TextPrimary)
                    Text("Gestionada vía panel de Secrets (BuildConfig)", style = MaterialTheme.typography.labelSmall, color = NexusColors.TextMuted)
                }
                StatusPill(
                    text = if (state.config.warcoreApiKey.isNotBlank()) "ACTIVA" else "LOCAL",
                    color = if (state.config.warcoreApiKey.isNotBlank()) NexusColors.EmeraldOk else NexusColors.CyanBright
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Modo Trading", style = MaterialTheme.typography.labelMedium, color = NexusColors.TextPrimary)
                    Text("Bloqueado estrictamente en analysis_only por gobernanza", style = MaterialTheme.typography.labelSmall, color = NexusColors.TextMuted)
                }
                StatusPill(text = "ANALYSIS_ONLY", color = NexusColors.EmeraldOk)
            }
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Habilitar ejecución autónoma de tareas", style = MaterialTheme.typography.bodySmall, color = NexusColors.TextPrimary, modifier = Modifier.weight(1f))
                Switch(checked = autonomous, onCheckedChange = { autonomous = it })
            }
            Spacer(Modifier.height(12.dp))
            NexusPrimaryButton(
                text = "Guardar Configuración",
                onClick = {
                    vm.saveConfig(
                        state.config.copy(
                            defaultProvider = provider,
                            warcoreBaseUrl = baseUrl.trim(),
                            reasoningDepth = depth,
                            tradingMode = "analysis_only",
                            autonomousEnabled = autonomous
                        )
                    )
                },
                loading = state.busyAction == "cfg_save",
                tag = "save_config_button",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
