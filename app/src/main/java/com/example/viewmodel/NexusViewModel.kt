package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.NexusRepository
import com.example.engine.ModelFoundryEngine
import com.example.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class NexusUiState(
    val activePanel: NexusPanel = NexusPanel.COMMAND_CENTER,
    val panelHistory: List<NexusPanel> = emptyList(),
    val engineStatuses: Map<EngineId, EngineRuntimeStatus> = EngineId.entries.associateWith { EngineRuntimeStatus(it) },
    val liveEvents: List<LiveEvent> = emptyList(),
    val config: SystemConfig = SystemConfig(),
    val dbSizeKb: Long = 4L,
    val memories: List<MemoryEntry> = emptyList(),
    val memorySearchResults: List<MemoryEntry>? = null,
    val knowledgeNodes: List<KnowledgeNode> = emptyList(),
    val consolidations: List<ConsolidationProposal> = emptyList(),
    val kvItems: List<KvItem> = emptyList(),
    val storageArtifacts: List<StorageArtifact> = emptyList(),
    val models: List<NeuralModelRecord> = emptyList(),
    val learningCandidates: List<LearningCandidate> = emptyList(),
    val predictions: List<PredictionRecord> = emptyList(),
    val calibration: CalibrationMetrics = CalibrationMetrics(0, 0, null, null, emptyList()),
    val strategies: List<StrategyRecord> = emptyList(),
    val agents: List<AgentRecord> = emptyList(),
    val agentTasks: List<AgentTaskRecord> = emptyList(),
    val agentWorkflows: List<AgentWorkflowRecord> = emptyList(),
    val flightTraces: List<FlightTraceRecord> = emptyList(),
    val selectedTraceId: String? = null,
    val benchmarkCases: List<BenchmarkCase> = emptyList(),
    val benchmarkRuns: List<BenchmarkRun> = emptyList(),
    val apiKeys: List<ApiKeyRecord> = emptyList(),
    val auditLogs: List<AuditLogRecord> = emptyList(),
    val pipelineRuns: List<PipelineRunRecord> = emptyList(),
    val latestPipelineRun: PipelineRunRecord? = null,
    val latestCognitiveResult: CognitiveResult? = null,
    val latestInferOutput: String? = null,
    val latestBpeEncode: ModelFoundryEngine.BpeEncodeResult? = null,
    val latestIssuedKey: String? = null,
    val busyAction: String? = null,
    val statusBanner: String? = null,
    val errorBanner: String? = null
) {
    val coreState: OperationalState
        get() = when {
            engineStatuses.values.any { it.state == OperationalState.ERROR } -> OperationalState.ERROR
            engineStatuses.values.any { it.state == OperationalState.LEARNING } -> OperationalState.LEARNING
            engineStatuses.values.any { it.state == OperationalState.PROCESSING } -> OperationalState.PROCESSING
            else -> OperationalState.IDLE
        }

    val pendingApprovalsCount: Int
        get() = agentTasks.count { it.status == "awaiting_approval" } +
            consolidations.count { it.status == "pending" } +
            learningCandidates.count { it.cyclePhase == "proposed" || it.cyclePhase == "evaluated" }
}

class NexusViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = NexusRepository(application.applicationContext)
    private val _uiState = MutableStateFlow(NexusUiState())
    val uiState: StateFlow<NexusUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(repo.engineStatuses, repo.liveEvents) { engines, events -> engines to events }
                .collect { (engines, events) ->
                    _uiState.update { it.copy(engineStatuses = engines, liveEvents = events) }
                }
        }
        refreshAll()
    }

    fun navigateTo(panel: NexusPanel, selectedTrace: String? = null) {
        _uiState.update { state ->
            val nextHistory = if (state.activePanel != panel) (state.panelHistory + state.activePanel).takeLast(12) else state.panelHistory
            state.copy(
                activePanel = panel,
                panelHistory = nextHistory,
                selectedTraceId = selectedTrace ?: state.selectedTraceId,
                errorBanner = null
            )
        }
    }

    fun navigateBack(): Boolean {
        val current = _uiState.value
        return if (current.panelHistory.isNotEmpty()) {
            val prev = current.panelHistory.last()
            _uiState.update { it.copy(activePanel = prev, panelHistory = it.panelHistory.dropLast(1)) }
            true
        } else if (current.activePanel != NexusPanel.COMMAND_CENTER) {
            _uiState.update { it.copy(activePanel = NexusPanel.COMMAND_CENTER) }
            true
        } else {
            false
        }
    }

    fun clearBanners() {
        _uiState.update { it.copy(statusBanner = null, errorBanner = null) }
    }

    fun refreshAll() {
        viewModelScope.launch {
            val snap = withContext(Dispatchers.IO) {
                val preds = repo.getPredictions()
                val traces = repo.getFlightTraces()
                RefreshPayload(
                    config = repo.getConfig(),
                    dbSizeKb = repo.getDatabaseSizeKb(),
                    memories = repo.getMemories(),
                    knowledge = repo.getKnowledgeNodes(),
                    consolidations = repo.getConsolidations(),
                    kv = repo.getKvItems(),
                    storage = repo.getStorageArtifacts(),
                    models = repo.getModels(),
                    candidates = repo.getLearningCandidates(),
                    predictions = preds,
                    calibration = repo.computeCalibration(preds),
                    strategies = repo.getStrategies(),
                    agents = repo.getAgents(),
                    tasks = repo.getAgentTasks(),
                    workflows = repo.getAgentWorkflows(),
                    traces = traces,
                    benchCases = repo.getBenchmarkCases(),
                    benchRuns = repo.getBenchmarkRuns(),
                    keys = repo.getApiKeys(),
                    audits = repo.getAuditLogs(),
                    pipelines = repo.getPipelineRuns()
                )
            }
            _uiState.update { st ->
                st.copy(
                    config = snap.config,
                    dbSizeKb = snap.dbSizeKb,
                    memories = snap.memories,
                    knowledgeNodes = snap.knowledge,
                    consolidations = snap.consolidations,
                    kvItems = snap.kv,
                    storageArtifacts = snap.storage,
                    models = snap.models,
                    learningCandidates = snap.candidates,
                    predictions = snap.predictions,
                    calibration = snap.calibration,
                    strategies = snap.strategies,
                    agents = snap.agents,
                    agentTasks = snap.tasks,
                    agentWorkflows = snap.workflows,
                    flightTraces = snap.traces,
                    selectedTraceId = st.selectedTraceId?.takeIf { id -> snap.traces.any { it.traceId == id } }
                        ?: snap.traces.firstOrNull()?.traceId,
                    benchmarkCases = snap.benchCases,
                    benchmarkRuns = snap.benchRuns,
                    apiKeys = snap.keys,
                    auditLogs = snap.audits,
                    pipelineRuns = snap.pipelines
                )
            }
        }
    }

    private fun runOp(label: String, block: suspend () -> String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(busyAction = label, errorBanner = null, statusBanner = null) }
            try {
                val msg = withContext(Dispatchers.IO) { block() }
                refreshAll()
                _uiState.update { it.copy(busyAction = null, statusBanner = msg) }
            } catch (e: Exception) {
                _uiState.update { it.copy(busyAction = null, errorBanner = e.message ?: "Error operativo") }
            }
        }
    }

    fun runPipeline(objective: String, domain: String) = runOp("pipeline") {
        val run = repo.runAutonomousPipeline(objective, domain)
        _uiState.update { it.copy(latestPipelineRun = run) }
        "Pipeline ${run.id} completado (${run.totalLatencyMs} ms) · Traza ${run.traceId}"
    }

    fun runCognitive(prompt: String, mode: String, model: String, depth: String, useMemory: Boolean, persistEpisode: Boolean) = runOp("cognitive") {
        val res = repo.runCognitive(prompt, mode, model, depth, useMemory, persistEpisode)
        _uiState.update { it.copy(latestCognitiveResult = res) }
        "Cognitive Engine completado · ${res.traceId} (${res.latencyMs} ms)"
    }

    fun storeMemory(tier: String, title: String, content: String, tagsCsv: String) = runOp("memory") {
        val tags = tagsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
        val (dedup, entry) = repo.storeMemory(tier, title, content, tags)
        if (dedup) "Duplicado SHA-256 detectado: se conservó el registro existente." else "Memoria indexada (${entry.embeddingSource})."
    }

    fun searchMemory(query: String, tier: String) {
        if (query.isBlank()) {
            _uiState.update { it.copy(memorySearchResults = null) }
            return
        }
        viewModelScope.launch {
            val results = withContext(Dispatchers.IO) { repo.searchMemory(query, tier) }
            _uiState.update { it.copy(memorySearchResults = results) }
        }
    }

    fun clearMemorySearch() = _uiState.update { it.copy(memorySearchResults = null) }
    fun archiveMemory(id: String) = runOp("archive_mem") { repo.archiveMemory(id); "Memoria archivada." }
    fun addKnowledgeNode(title: String, category: String, state: String, summary: String) = runOp("add_kn") { repo.addKnowledgeNode(title, category, state, summary); "Nodo epistémico guardado." }
    fun updateKnowledgeState(id: String, state: String) = runOp("upd_kn") { repo.updateKnowledgeState(id, state); null }
    fun scanConsolidations() = runOp("cons_scan") {
        val count = repo.scanMemoryConsolidations()
        "Escaneo completado: $count propuesta(s) generada(s)."
    }
    fun resolveConsolidation(id: String, action: String) = runOp("cons_act") { repo.resolveConsolidation(id, action); "Propuesta $action." }
    fun saveKv(bucket: String, key: String, value: String) = runOp("kv_put") { repo.saveKv(bucket, key, value); "Clave guardada en /api/kv/$bucket/$key." }
    fun deleteKv(bucket: String, key: String) = runOp("kv_del") { repo.deleteKv(bucket, key); null }
    fun registerStorageUri(uri: String) = runOp("stg_put") { val a = repo.registerStorageUri(uri); "Artefacto registrado: ${a.uri}" }
    fun deleteStorage(id: String) = runOp("stg_del") { repo.deleteStorageArtifact(id); null }

    fun trainMlp(name: String, arch: String, csv: String, hiddenDim: Int, epochs: Int, lr: Double) = runOp("train_mlp") {
        val m = repo.trainMlpModel(name, arch, csv, hiddenDim, epochs, lr)
        "Modelo ${m.name} entrenado · R²=${m.r2Score} · Loss=${m.finalLoss}"
    }
    fun inferModel(modelId: String, featuresText: String) = runOp("infer") {
        val out = repo.inferModel(modelId, featuresText)
        _uiState.update { it.copy(latestInferOutput = out) }
        null
    }
    fun quantizeModel(modelId: String) = runOp("quantize") {
        val m = repo.quantizeModel(modelId)
        "${m.name} cuantizado a INT8 · MAE ${m.quantizationMae}"
    }
    fun trainBpe(name: String, corpus: String, merges: Int) = runOp("train_bpe") {
        val m = repo.trainBpeModel(name, corpus, merges)
        "Tokenizador ${m.name} entrenado (${m.vocabSize} tokens · ${m.compressionRatio}x)"
    }
    fun encodeBpe(modelId: String, text: String) = runOp("encode_bpe") {
        val out = repo.encodeWithBpe(modelId, text)
        _uiState.update { it.copy(latestBpeEncode = out) }
        null
    }
    fun observeLearning() = runOp("observe_lr") {
        val c = repo.observeLearningCandidate()
        "Candidata ${c.candidateVersion} propuesta."
    }
    fun updateLearning(id: String, action: String) = runOp("upd_lr") { repo.updateLearningCandidate(id, action); "Ciclo actualizado: $action." }

    fun createPrediction(hypothesis: String, domain: String, expected: String, confidence: Double) = runOp("pred_add") {
        val p = repo.createPrediction(hypothesis, domain, expected, confidence)
        "Predicción ${p.id} registrada."
    }
    fun evaluatePrediction(id: String, actual: String, correct: Boolean) = runOp("pred_eval") {
        repo.evaluatePrediction(id, actual, correct)
        "Predicción evaluada y Brier Score calculado."
    }

    fun simulateStrategy(name: String, domain: String, objective: String, algo: String, riskPct: Double, stopLossPct: Double) = runOp("strat_sim") {
        val s = repo.simulateStrategy(name, domain, objective, algo, riskPct, stopLossPct)
        "Estrategia ${s.name} simulada (analysis_only)."
    }

    fun createAgent(name: String, role: String, capsCsv: String) = runOp("ag_new") {
        repo.createAgent(name, role, capsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() })
        "Agente $name registrado."
    }
    fun dispatchAgentTask(agentId: String, goal: String, requireExternal: Boolean) = runOp("ag_task") {
        val t = repo.dispatchAgentTask(agentId, goal, requireExternal)
        "Tarea ${t.id} despachada (${t.status})."
    }
    fun resolveAgentTask(taskId: String, approve: Boolean) = runOp("ag_resolve") {
        repo.resolveAgentTask(taskId, approve)
        if (approve) "Tarea autorizada y ejecutada." else "Tarea rechazada."
    }
    fun launchDag(name: String, objective: String, useGate: Boolean) = runOp("ag_dag") {
        repo.launchSampleDag(name, objective, useGate)
        "Flujo DAG multi-agente orquestado."
    }

    fun selectTrace(traceId: String) = _uiState.update { it.copy(selectedTraceId = traceId) }
    fun evaluateTrace(traceId: String, summary: String, correct: Boolean, brierText: String) = runOp("trc_eval") {
        repo.evaluateFlightTrace(traceId, summary, correct, brierText.toDoubleOrNull())
        "Post-evaluación registrada en Flight Recorder."
    }

    fun runBenchmark(versionTag: String) = runOp("bench_run") {
        val r = repo.runBenchmarkSuite(versionTag)
        "Benchmark ${r.versionTag} completado · Regresiones: ${r.regressions.size}"
    }
    fun addBenchmarkCase(category: String, prompt: String, expected: String, keywordsCsv: String) = runOp("bench_add") {
        repo.addBenchmarkCase(category, prompt, expected, keywordsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() })
        "Caso holdout añadido a la suite."
    }

    fun createApiKey(name: String, role: String, rpm: Int) = runOp("key_new") {
        val (raw, _) = repo.createApiKey(name, role, rpm)
        _uiState.update { it.copy(latestIssuedKey = raw) }
        "Credencial emitida (cópiala ahora)."
    }
    fun revokeApiKey(id: String) = runOp("key_rev") { repo.revokeApiKey(id); "Credencial revocada." }

    fun saveConfig(cfg: SystemConfig) = runOp("cfg_save") { repo.saveConfig(cfg); "Configuración persistida en SQLite." }

    private data class RefreshPayload(
        val config: SystemConfig,
        val dbSizeKb: Long,
        val memories: List<MemoryEntry>,
        val knowledge: List<KnowledgeNode>,
        val consolidations: List<ConsolidationProposal>,
        val kv: List<KvItem>,
        val storage: List<StorageArtifact>,
        val models: List<NeuralModelRecord>,
        val candidates: List<LearningCandidate>,
        val predictions: List<PredictionRecord>,
        val calibration: CalibrationMetrics,
        val strategies: List<StrategyRecord>,
        val agents: List<AgentRecord>,
        val tasks: List<AgentTaskRecord>,
        val workflows: List<AgentWorkflowRecord>,
        val traces: List<FlightTraceRecord>,
        val benchCases: List<BenchmarkCase>,
        val benchRuns: List<BenchmarkRun>,
        val keys: List<ApiKeyRecord>,
        val audits: List<AuditLogRecord>,
        val pipelines: List<PipelineRunRecord>
    )
}
