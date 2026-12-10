package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.components.*
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NexusColors
import com.example.viewmodel.NexusUiState
import com.example.viewmodel.NexusViewModel

@Composable
fun ModelFoundryScreen(
    state: NexusUiState,
    vm: NexusViewModel
) {
    var activeTab by remember { mutableStateOf("mlp") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            index = "04",
            title = "Model Foundry",
            subtitle = "Entrenamiento MLP/SGD real, tokenizador BPE, cuantización INT8 y Continuous Learning"
        )

        NexusChipRow(
            options = listOf(
                "mlp" to "MLP Trainer",
                "bpe" to "BPE Tokenizer",
                "registry" to "Registro (${state.models.size})",
                "learning" to "Continuous Learning"
            ),
            selected = activeTab,
            onSelect = { activeTab = it }
        )

        when (activeTab) {
            "mlp" -> MlpTrainerTab(state, vm)
            "bpe" -> BpeTokenizerTab(state, vm)
            "registry" -> RegistryTab(state, vm)
            "learning" -> ContinuousLearningTab(state, vm)
        }
    }
}

@Composable
private fun MlpTrainerTab(state: NexusUiState, vm: NexusViewModel) {
    var modelName by remember { mutableStateOf("nexus-alpha-mlp") }
    var arch by remember { mutableStateOf("MLP") }
    var hiddenDim by remember { mutableStateOf("10") }
    var epochs by remember { mutableStateOf("120") }
    var lr by remember { mutableStateOf("0.04") }
    var csvData by remember {
        mutableStateOf(
            "0.2,0.4,0.8,0.65\n0.5,0.6,0.2,0.88\n0.9,0.8,0.1,1.35\n0.1,0.2,0.9,0.41\n0.7,0.5,0.3,1.02\n0.4,0.9,0.4,1.08\n0.8,0.3,0.6,0.91\n0.3,0.7,0.5,0.82\n0.6,0.8,0.2,1.15\n0.95,0.9,0.1,1.48"
        )
    }
    val mlpModels = state.models.filter { it.architecture != "TokenizerBPE" }
    var inferModelId by remember(mlpModels) { mutableStateOf(mlpModels.firstOrNull()?.id ?: "") }
    var inferFeatures by remember { mutableStateOf("0.7, 0.8, 0.2") }

    InstrumentCard(accentColor = NexusColors.CyanPrimary) {
        Text("ENTRENAR RED NEURONAL LOCAL (BACKPROP + Z-SCORE)", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
        Spacer(Modifier.height(10.dp))
        NexusChipRow(
            options = listOf("MLP" to "MLP (Tanh Hidden)", "LinearRegressor" to "Linear Regressor"),
            selected = arch,
            onSelect = { arch = it }
        )
        Spacer(Modifier.height(10.dp))
        NexusTextField(value = modelName, onValueChange = { modelName = it }, label = "Nombre del modelo", tag = "mlp_name_input")
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NexusTextField(value = hiddenDim, onValueChange = { hiddenDim = it }, label = "Hidden", mono = true, modifier = Modifier.weight(1f))
            NexusTextField(value = epochs, onValueChange = { epochs = it }, label = "Epochs", mono = true, modifier = Modifier.weight(1f))
            NexusTextField(value = lr, onValueChange = { lr = it }, label = "LR", mono = true, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        NexusTextField(
            value = csvData,
            onValueChange = { csvData = it },
            label = "Dataset CSV (x1,x2,...,y)",
            minLines = 4,
            maxLines = 6,
            mono = true,
            tag = "mlp_csv_input"
        )
        Spacer(Modifier.height(12.dp))
        NexusPrimaryButton(
            text = "Entrenar Modelo",
            onClick = {
                vm.trainMlp(
                    name = modelName,
                    arch = arch,
                    csv = csvData,
                    hiddenDim = hiddenDim.toIntOrNull() ?: 8,
                    epochs = epochs.toIntOrNull() ?: 120,
                    lr = lr.toDoubleOrNull() ?: 0.04
                )
            },
            enabled = modelName.isNotBlank() && csvData.isNotBlank(),
            loading = state.busyAction == "train_mlp",
            tag = "train_mlp_button",
            modifier = Modifier.fillMaxWidth()
        )
    }

    val latestMlp = mlpModels.firstOrNull { it.lossHistory.isNotEmpty() } ?: mlpModels.firstOrNull()
    if (latestMlp != null) {
        InstrumentCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("CURVA DE PÉRDIDA · ${latestMlp.name}", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
                Text("R² = ${latestMlp.r2Score ?: "-"}", style = MaterialTheme.typography.labelMedium, color = NexusColors.EmeraldOk)
            }
            Spacer(Modifier.height(8.dp))
            PrecisionLineChart(
                primaryValues = latestMlp.lossHistory.map { it.loss },
                secondaryValues = latestMlp.lossHistory.map { it.valLoss },
                emptyText = "Entrena un modelo MLP para visualizar Train vs Val Loss."
            )
        }
    }

    if (mlpModels.isNotEmpty()) {
        InstrumentCard(accentColor = NexusColors.EmeraldOk) {
            Text("INFERENCIA EN VIVO", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
            Spacer(Modifier.height(8.dp))
            NexusChipRow(
                options = mlpModels.map { it.id to it.name },
                selected = inferModelId,
                onSelect = { inferModelId = it }
            )
            Spacer(Modifier.height(8.dp))
            NexusTextField(value = inferFeatures, onValueChange = { inferFeatures = it }, label = "Vector de entrada (CSV)", mono = true, tag = "infer_features_input")
            Spacer(Modifier.height(10.dp))
            NexusPrimaryButton(
                text = "Ejecutar Inferencia",
                onClick = { vm.inferModel(inferModelId, inferFeatures) },
                enabled = inferModelId.isNotBlank() && inferFeatures.isNotBlank(),
                loading = state.busyAction == "infer",
                tag = "run_infer_button",
                modifier = Modifier.fillMaxWidth()
            )
            state.latestInferOutput?.let { out ->
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = NexusColors.DeepSurface,
                    border = BorderStroke(1.dp, NexusColors.EmeraldOk.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = out,
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = NexusColors.EmeraldOk,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BpeTokenizerTab(state: NexusUiState, vm: NexusViewModel) {
    var tokName by remember { mutableStateOf("nexus-bpe-es") }
    var merges by remember { mutableStateOf("40") }
    var corpus by remember {
        mutableStateOf(
            "nexus omega neural command cognitive engine memory vault prediction lab calibration brier score strategy backtesting warcore local inference quantization int8"
        )
    }
    val bpeModels = state.models.filter { it.architecture == "TokenizerBPE" }
    var selectedBpe by remember(bpeModels) { mutableStateOf(bpeModels.firstOrNull()?.id ?: "") }
    var encodeInput by remember { mutableStateOf("nexus omega cognitive quantization") }

    InstrumentCard(accentColor = NexusColors.SpectralBlue) {
        Text("ENTRENAR TOKENIZADOR BPE REAL", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NexusTextField(value = tokName, onValueChange = { tokName = it }, label = "Nombre", modifier = Modifier.weight(2f), tag = "bpe_name_input")
            NexusTextField(value = merges, onValueChange = { merges = it }, label = "Merges", mono = true, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        NexusTextField(value = corpus, onValueChange = { corpus = it }, label = "Corpus de entrenamiento", minLines = 3, maxLines = 5, mono = true, tag = "bpe_corpus_input")
        Spacer(Modifier.height(12.dp))
        NexusPrimaryButton(
            text = "Entrenar Tokenizador BPE",
            onClick = { vm.trainBpe(tokName, corpus, merges.toIntOrNull() ?: 40) },
            enabled = tokName.isNotBlank() && corpus.isNotBlank(),
            loading = state.busyAction == "train_bpe",
            tag = "train_bpe_button",
            modifier = Modifier.fillMaxWidth()
        )
    }

    if (bpeModels.isNotEmpty()) {
        InstrumentCard {
            Text("CODIFICADOR BPE EN VIVO", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
            Spacer(Modifier.height(8.dp))
            NexusChipRow(
                options = bpeModels.map { it.id to "${it.name} (${it.vocabSize ?: 0})" },
                selected = selectedBpe,
                onSelect = { selectedBpe = it }
            )
            Spacer(Modifier.height(8.dp))
            NexusTextField(value = encodeInput, onValueChange = { encodeInput = it }, label = "Texto a tokenizar", tag = "bpe_encode_input")
            Spacer(Modifier.height(10.dp))
            NexusPrimaryButton(
                text = "Tokenizar",
                onClick = { vm.encodeBpe(selectedBpe, encodeInput) },
                enabled = selectedBpe.isNotBlank() && encodeInput.isNotBlank(),
                tag = "encode_bpe_button",
                modifier = Modifier.fillMaxWidth()
            )
            state.latestBpeEncode?.let { res ->
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Tokens (${res.tokens.size}) · Compresión ${res.compressionRatio}x",
                    style = MaterialTheme.typography.labelMedium,
                    color = NexusColors.EmeraldOk
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = res.tokens.joinToString(" | "),
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = NexusColors.CyanBright
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "IDs: [${res.tokenIds.joinToString(", ")}]",
                    fontFamily = MonoFontFamily,
                    style = MaterialTheme.typography.labelSmall,
                    color = NexusColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun RegistryTab(state: NexusUiState, vm: NexusViewModel) {
    state.models.forEach { m ->
        InstrumentCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(m.name, style = MaterialTheme.typography.titleMedium, color = NexusColors.TextPrimary)
                    Text(
                        "${m.architecture} · ${m.paramsCount} params · ${m.quantization.uppercase()} · v${m.version}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NexusColors.TextSecondary
                    )
                }
                StatusPill(text = m.status, color = NexusColors.EmeraldOk)
            }
            Spacer(Modifier.height(6.dp))
            val detailLine = buildString {
                if (m.r2Score != null) append("R²=${m.r2Score}  ")
                if (m.finalLoss != null) append("Loss=${m.finalLoss}  ")
                if (m.quantizationMae != null) append("INT8 MAE=${m.quantizationMae}  ")
                if (m.vocabSize != null) append("Vocab=${m.vocabSize}  ")
                append("Size=${m.sizeBytes}B")
                if (m.compressedBytes != null) append(" → ${m.compressedBytes}B")
            }
            Text(detailLine, fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = NexusColors.CyanBright)

            if (m.architecture != "TokenizerBPE" && m.weightsJson.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { vm.quantizeModel(m.id) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(
                        if (m.quantization == "int8") "Recalibrar Cuantización INT8" else "Cuantizar Pesos a INT8",
                        color = NexusColors.CyanBright
                    )
                }
            }
        }
    }
}

@Composable
private fun ContinuousLearningTab(state: NexusUiState, vm: NexusViewModel) {
    InstrumentCard(accentColor = NexusColors.AmberWarn) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("CONTINUOUS LEARNING ENGINE", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
                Text("Versión activa: ${state.config.activeVersion}", style = MaterialTheme.typography.titleSmall, color = NexusColors.TextPrimary)
            }
            StatusPill(text = "SUPERVISADO", color = NexusColors.AmberWarn)
        }
        Spacer(Modifier.height(10.dp))
        NexusPrimaryButton(
            text = "Observar y Proponer Candidata",
            onClick = { vm.observeLearning() },
            loading = state.busyAction == "observe_lr",
            tag = "observe_learning_button",
            modifier = Modifier.fillMaxWidth()
        )
    }

    if (state.learningCandidates.isEmpty()) {
        InstrumentCard {
            Text("Sin candidatas de aprendizaje propuestas.", style = MaterialTheme.typography.bodySmall, color = NexusColors.TextMuted)
        }
    } else {
        state.learningCandidates.forEach { cand ->
            InstrumentCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(cand.candidateVersion, style = MaterialTheme.typography.titleSmall, color = NexusColors.CyanBright)
                    StatusPill(
                        text = cand.cyclePhase,
                        color = when (cand.cyclePhase) {
                            "promoted" -> NexusColors.EmeraldOk
                            "rejected" -> NexusColors.RoseError
                            "reverted" -> NexusColors.AmberWarn
                            else -> NexusColors.CyanBright
                        }
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text("Diagnóstico: ${cand.diagnosis}", style = MaterialTheme.typography.bodySmall, color = NexusColors.TextPrimary)
                Text("Parche: ${cand.patchSummary}", style = MaterialTheme.typography.bodySmall, color = NexusColors.TextSecondary)
                if (cand.deltaScore != null) {
                    Text(
                        "Delta evaluación: +${cand.deltaScore}",
                        fontFamily = MonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = NexusColors.EmeraldOk
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (cand.cyclePhase) {
                        "proposed" -> {
                            NexusPrimaryButton(
                                text = "Evaluar",
                                onClick = { vm.updateLearning(cand.id, "evaluated") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = { vm.updateLearning(cand.id, "rejected") },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) { Text("Rechazar", color = NexusColors.RoseError) }
                        }
                        "evaluated" -> {
                            NexusPrimaryButton(
                                text = "Promover",
                                onClick = { vm.updateLearning(cand.id, "promoted") },
                                containerColor = NexusColors.EmeraldOk,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = { vm.updateLearning(cand.id, "rejected") },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            ) { Text("Rechazar", color = NexusColors.RoseError) }
                        }
                        "promoted" -> {
                            OutlinedButton(
                                onClick = { vm.updateLearning(cand.id, "reverted") },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) { Text("Rollback a ${cand.baselineVersion}", color = NexusColors.AmberWarn) }
                        }
                    }
                }
            }
        }
    }
}
