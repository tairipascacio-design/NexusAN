package com.example.model

import kotlinx.serialization.Serializable

enum class NexusPanel(
    val index: String,
    val label: String,
    val subtitle: String,
    val group: PanelGroup
) {
    COMMAND_CENTER("01", "Command Center", "Núcleo neuronal y telemetría operativa", PanelGroup.COMMAND),
    NEURAL_CORE("02", "Neural Core", "Cognitive Engine y razonamiento", PanelGroup.CORE),
    MEMORY_VAULT("03", "Memory Vault", "Memoria 4 niveles, consolidación y grafo", PanelGroup.MEMORY),
    MODEL_FOUNDRY("04", "Model Foundry", "Entrenamiento MLP, BPE y cuantización INT8", PanelGroup.LABS),
    PREDICTION_LAB("05", "Prediction Lab", "Hipótesis, calibración y Brier Score", PanelGroup.LABS),
    STRATEGY_LAB("06", "Strategy Lab", "Planificación y backtesting cuantitativo", PanelGroup.LABS),
    AGENT_ORCHESTRATOR("07", "Agent Orchestrator", "Agentes, flujos DAG y compuerta humana", PanelGroup.CORE),
    FLIGHT_RECORDER("08", "Flight Recorder", "Reconstrucción forense de trazas", PanelGroup.SYSTEM),
    BENCHMARK("09", "Intelligence Benchmark", "Evaluación holdout y regresiones", PanelGroup.LABS),
    SECURITY_GOVERNANCE("10", "Security & Governance", "RBAC API Keys, aprobaciones y auditoría", PanelGroup.SYSTEM),
    SYSTEM_TERMINAL("11", "System Terminal", "Stream de eventos en vivo y consola", PanelGroup.SYSTEM),
    CONFIGURATION("12", "Configuration", "WarCore Router, políticas y parámetros", PanelGroup.SYSTEM)
}

enum class PanelGroup(val label: String) {
    COMMAND("Command"),
    CORE("Core"),
    MEMORY("Memory"),
    LABS("Labs"),
    SYSTEM("System")
}

enum class EngineId(val label: String, val targetPanel: NexusPanel) {
    COGNITIVE("Cognitive Engine", NexusPanel.NEURAL_CORE),
    MEMORY("Memory Engine", NexusPanel.MEMORY_VAULT),
    LEARNING("Learning Engine", NexusPanel.MODEL_FOUNDRY),
    MODELS("Model Foundry", NexusPanel.MODEL_FOUNDRY),
    PREDICTION("Prediction Lab", NexusPanel.PREDICTION_LAB),
    STRATEGY("Strategy Engine", NexusPanel.STRATEGY_LAB),
    AGENTS("Agent Orchestrator", NexusPanel.AGENT_ORCHESTRATOR),
    BENCHMARK("Benchmark Suite", NexusPanel.BENCHMARK)
}

enum class OperationalState { IDLE, PROCESSING, LEARNING, ERROR }

data class EngineRuntimeStatus(
    val id: EngineId,
    val label: String = id.label,
    val state: OperationalState = OperationalState.IDLE,
    val activeTask: String? = null,
    val operationsCount: Int = 0,
    val lastError: String? = null,
    val lastActivityEpochMs: Long = System.currentTimeMillis()
)

@Serializable
data class MemoryEntry(
    val id: String,
    val tier: String, // episodic, semantic, procedural, operative
    val title: String,
    val content: String,
    val source: String,
    val confidence: Double,
    val version: Int = 1,
    val contentHash: String,
    val embedding: List<Double> = emptyList(),
    val embeddingSource: String = "local-ngram-128d",
    val tags: List<String> = emptyList(),
    val status: String = "active",
    val createdAt: String,
    val similarity: Double? = null
)

@Serializable
data class KnowledgeRelation(
    val targetId: String,
    val relation: String
)

@Serializable
data class KnowledgeNode(
    val id: String,
    val title: String,
    val category: String,
    val epistemicState: String, // confirmed, hypothesis, unknown, contradictory
    val summary: String,
    val sourceRef: String,
    val relations: List<KnowledgeRelation> = emptyList(),
    val createdAt: String
)

@Serializable
data class ConsolidationProposal(
    val id: String,
    val proposalType: String, // duplicate_merge, contradiction_resolution, experience_link
    val title: String,
    val rationale: String,
    val sourceIds: List<String>,
    val proposedContent: String,
    val proposedTier: String,
    val confidence: Double,
    val status: String, // pending, approved, rejected, reverted
    val createdAt: String
)

@Serializable
data class KvItem(
    val bucket: String,
    val key: String,
    val value: String,
    val source: String,
    val updatedAt: String
)

@Serializable
data class StorageArtifact(
    val id: String,
    val name: String,
    val uri: String,
    val bucket: String,
    val sizeBytes: Long,
    val status: String,
    val createdAt: String
)

@Serializable
data class LossPoint(
    val epoch: Int,
    val loss: Double,
    val valLoss: Double
)

@Serializable
data class MlpWeights(
    val inputDim: Int,
    val hiddenDim: Int,
    val outputDim: Int = 1,
    val w1: List<List<Double>>,
    val b1: List<Double>,
    val w2: List<List<Double>>,
    val b2: List<Double>,
    val featureMean: List<Double>,
    val featureStd: List<Double>,
    val targetMean: Double,
    val targetStd: Double
)

@Serializable
data class BpeState(
    val vocab: List<String>,
    val merges: List<List<String>>,
    val charCount: Int
)

@Serializable
data class NeuralModelRecord(
    val id: String,
    val name: String,
    val architecture: String, // MLP, LinearRegressor, TokenizerBPE
    val format: String,
    val status: String,
    val paramsCount: Int,
    val quantization: String, // fp32, int8
    val lossHistory: List<LossPoint> = emptyList(),
    val finalLoss: Double? = null,
    val r2Score: Double? = null,
    val quantizationMae: Double? = null,
    val sizeBytes: Int = 0,
    val compressedBytes: Int? = null,
    val vocabSize: Int? = null,
    val compressionRatio: Double? = null,
    val weightsJson: String = "",
    val vocabJson: String = "",
    val version: Int = 1,
    val createdAt: String
)

@Serializable
data class LearningCandidate(
    val id: String,
    val cyclePhase: String, // proposed, evaluated, promoted, rejected, reverted
    val candidateVersion: String,
    val baselineVersion: String,
    val opportunitySource: String,
    val diagnosis: String,
    val patchSummary: String,
    val deltaScore: Double? = null,
    val traceId: String? = null,
    val createdAt: String
)

@Serializable
data class PredictionRecord(
    val id: String,
    val hypothesis: String,
    val domain: String,
    val expectedOutcome: String,
    val confidence: Double,
    val actualOutcome: String? = null,
    val outcomeCorrect: Boolean? = null,
    val brierScore: Double? = null,
    val status: String = "pending", // pending, evaluated
    val createdAt: String
)

data class CalibrationBin(
    val label: String,
    val count: Int,
    val avgConf: Double,
    val observedAcc: Double
)

data class CalibrationMetrics(
    val totalPredictions: Int,
    val evaluatedCount: Int,
    val meanBrierScore: Double?,
    val accuracyPct: Double?,
    val bins: List<CalibrationBin>
)

@Serializable
data class StrategyAlternative(
    val name: String,
    val rationale: String,
    val expectedScore: Double,
    val riskLevel: String
)

@Serializable
data class EquityPoint(
    val step: Int,
    val label: String,
    val equity: Double
)

@Serializable
data class BacktestMetrics(
    val totalReturnPct: Double,
    val sharpeRatio: Double,
    val maxDrawdownPct: Double,
    val winRatePct: Double,
    val profitFactor: Double,
    val var95Pct: Double,
    val tradesCount: Int,
    val trendRegime: String,
    val annualizedVolPct: Double,
    val equityCurve: List<EquityPoint>
)

@Serializable
data class StrategyRecord(
    val id: String,
    val name: String,
    val domain: String,
    val objective: String,
    val algo: String,
    val alternatives: List<StrategyAlternative>,
    val selectedPlan: String,
    val backtestMetrics: BacktestMetrics? = null,
    val createdAt: String
)

@Serializable
data class AgentRecord(
    val id: String,
    val name: String,
    val role: String,
    val capabilities: List<String>,
    val permissions: List<String>,
    val modelProfile: String = "warcore-local-v1",
    val status: String = "idle"
)

@Serializable
data class AgentStep(
    val step: Int,
    val action: String,
    val output: String,
    val timestamp: String
)

@Serializable
data class AgentTaskRecord(
    val id: String,
    val agentId: String,
    val goal: String,
    val steps: List<AgentStep>,
    val result: String? = null,
    val requiresApproval: Boolean = false,
    val approvalStatus: String = "none", // none, pending, approved, rejected
    val status: String = "completed", // completed, awaiting_approval, failed, rejected
    val workflowId: String? = null,
    val nodeKey: String? = null,
    val createdAt: String
)

@Serializable
data class DagNodeState(
    val nodeKey: String,
    val agentId: String,
    val goal: String,
    val dependsOn: List<String>,
    val requireExternalAction: Boolean,
    val status: String, // queued, running, awaiting_approval, completed, rejected
    val taskId: String? = null,
    val outputSummary: String? = null
)

@Serializable
data class AgentWorkflowRecord(
    val id: String,
    val name: String,
    val objective: String,
    val nodes: List<DagNodeState>,
    val executionOrder: List<String>,
    val status: String,
    val currentWave: Int,
    val createdAt: String
)

@Serializable
data class FlightStage(
    val stage: String,
    val summary: String,
    val confidence: Double? = null,
    val latencyMs: Long? = null
)

@Serializable
data class FlightEvaluation(
    val outcomeSummary: String,
    val verifiedCorrect: Boolean,
    val brierScore: Double? = null,
    val evaluatedAt: String
)

@Serializable
data class FlightTraceRecord(
    val traceId: String,
    val operationType: String,
    val engine: String,
    val inputSummary: String,
    val modelSelected: String,
    val contextRetrieved: List<String> = emptyList(),
    val toolsExecuted: List<String> = emptyList(),
    val alternativesEvaluated: List<String> = emptyList(),
    val processingStages: List<FlightStage> = emptyList(),
    val decisionOutput: String,
    val uncertaintyScore: Double? = null,
    val latencyMs: Long = 0L,
    val status: String = "completed", // completed, pending_evaluation, error
    val errorMessage: String? = null,
    val postEvaluation: FlightEvaluation? = null,
    val createdAt: String
)

@Serializable
data class BenchmarkCase(
    val id: String,
    val suiteName: String,
    val category: String, // retrieval, reasoning, numeric_holdout
    val promptOrQuery: String,
    val expectedAnswer: String,
    val expectedKeywords: List<String>,
    val createdAt: String
)

@Serializable
data class BenchmarkCaseResult(
    val caseId: String,
    val category: String,
    val passed: Boolean,
    val score: Double,
    val latencyMs: Long,
    val outputExcerpt: String,
    val note: String
)

@Serializable
data class BenchmarkRegression(
    val metric: String,
    val previous: Double,
    val current: Double,
    val delta: Double
)

@Serializable
data class BenchmarkRun(
    val id: String,
    val versionTag: String,
    val baselineRunId: String? = null,
    val accuracy: Double? = null,
    val calibration: Double? = null,
    val predictionError: Double? = null,
    val latencyMs: Long? = null,
    val memoryRetrievalScore: Double? = null,
    val taskCompletionRate: Double? = null,
    val regressions: List<BenchmarkRegression> = emptyList(),
    val details: List<BenchmarkCaseResult> = emptyList(),
    val traceId: String? = null,
    val createdAt: String
)

@Serializable
data class ApiKeyRecord(
    val id: String,
    val name: String,
    val keyPrefix: String,
    val keyHash: String,
    val role: String, // admin, researcher, operator, readonly
    val rateLimitRpm: Int = 120,
    val revoked: Boolean = false,
    val createdAt: String
)

@Serializable
data class AuditLogRecord(
    val id: String,
    val actor: String,
    val module: String,
    val action: String,
    val resource: String,
    val decision: String, // allow, deny, pending
    val createdAt: String
)

@Serializable
data class PipelineStageResult(
    val engine: String,
    val action: String,
    val status: String,
    val summary: String,
    val latencyMs: Long
)

@Serializable
data class PipelineRunRecord(
    val id: String,
    val traceId: String,
    val objective: String,
    val domain: String,
    val tradingMode: String = "analysis_only",
    val stages: List<PipelineStageResult>,
    val cognitiveAnswer: String,
    val uncertaintyScore: Double,
    val totalLatencyMs: Long,
    val createdAt: String
)

data class CognitiveResult(
    val id: String,
    val traceId: String,
    val provider: String,
    val mode: String,
    val reasoningDepth: String,
    val decomposition: List<String>,
    val stages: List<FlightStage>,
    val contradictions: List<String>,
    val uncertaintyScore: Double,
    val answer: String,
    val recommendedActions: List<String>,
    val memoryUsed: List<String>,
    val knowledgeUsed: List<String>,
    val latencyMs: Long
)

data class LiveEvent(
    val id: String,
    val type: String,
    val module: String,
    val message: String,
    val timestamp: String
)

@Serializable
data class SystemConfig(
    val systemName: String = "NEXUS Ω",
    val defaultProvider: String = "warcore-local-v1",
    val warcoreBaseUrl: String = "",
    val warcoreApiKey: String = "",
    val reasoningDepth: String = "MEDIUM",
    val tradingMode: String = "analysis_only",
    val activeVersion: String = "v1.0.0-stable",
    val autonomousEnabled: Boolean = false,
    val vectorDimensions: Int = 128
)
