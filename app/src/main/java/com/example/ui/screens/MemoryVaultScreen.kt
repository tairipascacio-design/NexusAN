package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.*
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NexusColors
import com.example.viewmodel.NexusUiState
import com.example.viewmodel.NexusViewModel
import java.util.Locale

@Composable
fun MemoryVaultScreen(
    state: NexusUiState,
    vm: NexusViewModel
) {
    var activeTab by remember { mutableStateOf("tiers") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            index = "03",
            title = "Memory Vault",
            subtitle = "Memoria vectorial 128D, grafo epistémico, consolidación y KV/Storage"
        )

        NexusChipRow(
            options = listOf(
                "tiers" to "Memory Tiers (${state.memories.size})",
                "graph" to "Knowledge Graph (${state.knowledgeNodes.size})",
                "consolidation" to "Consolidación (${state.consolidations.size})",
                "vault" to "Vault KV & Storage"
            ),
            selected = activeTab,
            onSelect = { activeTab = it }
        )

        when (activeTab) {
            "tiers" -> MemoryTiersTab(state, vm)
            "graph" -> KnowledgeGraphTab(state, vm)
            "consolidation" -> ConsolidationTab(state, vm)
            "vault" -> VaultKvStorageTab(state, vm)
        }
    }
}

@Composable
private fun MemoryTiersTab(state: NexusUiState, vm: NexusViewModel) {
    var tier by remember { mutableStateOf("semantic") }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf("nexus, investigación") }

    var filterTier by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }

    InstrumentCard(accentColor = NexusColors.CyanPrimary) {
        Text("INGESTAR NUEVA MEMORIA (SHA-256 + EMBEDDING 128D)", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
        Spacer(Modifier.height(10.dp))
        NexusChipRow(
            options = listOf(
                "episodic" to "Episodic",
                "semantic" to "Semantic",
                "procedural" to "Procedural",
                "operative" to "Operative"
            ),
            selected = tier,
            onSelect = { tier = it }
        )
        Spacer(Modifier.height(10.dp))
        NexusTextField(value = title, onValueChange = { title = it }, label = "Título", placeholder = "Ej. Protocolo de calibración Brier", tag = "memory_title_input")
        Spacer(Modifier.height(8.dp))
        NexusTextField(value = content, onValueChange = { content = it }, label = "Contenido", placeholder = "Conocimiento verificado, episodio o procedimiento...", minLines = 2, maxLines = 5, tag = "memory_content_input")
        Spacer(Modifier.height(8.dp))
        NexusTextField(value = tags, onValueChange = { tags = it }, label = "Etiquetas (CSV)", tag = "memory_tags_input")
        Spacer(Modifier.height(12.dp))
        NexusPrimaryButton(
            text = "Indexar en Memory Vault",
            onClick = {
                vm.storeMemory(tier, title, content, tags)
                title = ""
                content = ""
            },
            enabled = title.isNotBlank() && content.isNotBlank(),
            loading = state.busyAction == "memory",
            tag = "store_memory_button",
            modifier = Modifier.fillMaxWidth()
        )
    }

    InstrumentCard {
        Text("BÚSQUEDA VECTORIAL SEMÁNTICA", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
        Spacer(Modifier.height(8.dp))
        NexusChipRow(
            options = listOf(
                "all" to "Todos",
                "episodic" to "Episodic",
                "semantic" to "Semantic",
                "procedural" to "Procedural",
                "operative" to "Operative"
            ),
            selected = filterTier,
            onSelect = {
                filterTier = it
                if (searchQuery.isNotBlank()) vm.searchMemory(searchQuery, it)
            }
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NexusTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = "Consulta semántica",
                placeholder = "Buscar por similitud coseno...",
                modifier = Modifier.weight(1f),
                tag = "memory_search_input"
            )
            IconButton(
                onClick = { vm.searchMemory(searchQuery, filterTier) },
                modifier = Modifier.size(48.dp).testTag("memory_search_button")
            ) {
                Icon(Icons.Filled.Search, contentDescription = "Buscar memoria", tint = NexusColors.CyanBright)
            }
        }
        if (state.memorySearchResults != null) {
            Spacer(Modifier.height(6.dp))
            TextButton(onClick = { searchQuery = ""; vm.clearMemorySearch() }) {
                Text("Limpiar búsqueda (${state.memorySearchResults.size} coincidencias)", color = NexusColors.AmberWarn)
            }
        }

        Spacer(Modifier.height(8.dp))
        val displayed = state.memorySearchResults ?: state.memories.filter { filterTier == "all" || it.tier == filterTier }
        if (displayed.isEmpty()) {
            Text("Sin registros en este filtro.", style = MaterialTheme.typography.bodySmall, color = NexusColors.TextMuted)
        } else {
            displayed.forEach { mem ->
                Surface(
                    color = NexusColors.DeepSurface,
                    border = BorderStroke(1.dp, NexusColors.BorderSubtle),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                StatusPill(text = mem.tier, color = NexusColors.CyanPrimary)
                                if (mem.similarity != null) {
                                    StatusPill(
                                        text = "Sim ${String.format(Locale.US, "%.2f", mem.similarity)}",
                                        color = NexusColors.EmeraldOk
                                    )
                                }
                            }
                            IconButton(
                                onClick = { vm.archiveMemory(mem.id) },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Archivar memoria", tint = NexusColors.TextMuted)
                            }
                        }
                        Text(mem.title, style = MaterialTheme.typography.titleSmall, color = NexusColors.TextPrimary)
                        Spacer(Modifier.height(4.dp))
                        Text(mem.content, style = MaterialTheme.typography.bodySmall, color = NexusColors.TextSecondary)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Hash ${mem.contentHash.take(10)} · ${mem.embeddingSource} · Conf ${(mem.confidence * 100).toInt()}%",
                            fontFamily = MonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = NexusColors.TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KnowledgeGraphTab(state: NexusUiState, vm: NexusViewModel) {
    var selectedId by remember(state.knowledgeNodes) { mutableStateOf(state.knowledgeNodes.firstOrNull()?.id) }
    var newTitle by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("architecture") }
    var newState by remember { mutableStateOf("hypothesis") }
    var newSummary by remember { mutableStateOf("") }

    InstrumentCard(accentColor = NexusColors.SpectralBlue) {
        Text("GRAFO EPISTÉMICO", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
        Spacer(Modifier.height(10.dp))
        EpistemicGraphCanvas(
            nodes = state.knowledgeNodes,
            selectedNodeId = selectedId,
            onSelectNode = { selectedId = it }
        )

        val current = state.knowledgeNodes.find { it.id == selectedId } ?: state.knowledgeNodes.firstOrNull()
        if (current != null) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = NexusColors.BorderSubtle)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(current.title, style = MaterialTheme.typography.titleMedium, color = NexusColors.TextPrimary, modifier = Modifier.weight(1f))
                StatusPill(
                    text = current.epistemicState,
                    color = when (current.epistemicState) {
                        "confirmed" -> NexusColors.EmeraldOk
                        "contradictory" -> NexusColors.RoseError
                        "hypothesis" -> NexusColors.CyanBright
                        else -> NexusColors.AmberWarn
                    }
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(current.summary, style = MaterialTheme.typography.bodySmall, color = NexusColors.TextSecondary)
            Spacer(Modifier.height(10.dp))
            Text("ACTUALIZAR ESTADO EPISTÉMICO", style = MaterialTheme.typography.labelSmall, color = NexusColors.TextMuted)
            Spacer(Modifier.height(6.dp))
            NexusChipRow(
                options = listOf(
                    "confirmed" to "Confirmed",
                    "hypothesis" to "Hypothesis",
                    "unknown" to "Unknown",
                    "contradictory" to "Contradictory"
                ),
                selected = current.epistemicState,
                onSelect = { vm.updateKnowledgeState(current.id, it) }
            )
        }
    }

    InstrumentCard {
        Text("AÑADIR NODO AL GRAFO", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
        Spacer(Modifier.height(10.dp))
        NexusTextField(value = newTitle, onValueChange = { newTitle = it }, label = "Título del concepto", tag = "kn_title_input")
        Spacer(Modifier.height(8.dp))
        NexusTextField(value = newCategory, onValueChange = { newCategory = it }, label = "Categoría", tag = "kn_cat_input")
        Spacer(Modifier.height(8.dp))
        NexusChipRow(
            options = listOf("confirmed" to "Confirmed", "hypothesis" to "Hypothesis", "unknown" to "Unknown", "contradictory" to "Contradictory"),
            selected = newState,
            onSelect = { newState = it }
        )
        Spacer(Modifier.height(8.dp))
        NexusTextField(value = newSummary, onValueChange = { newSummary = it }, label = "Resumen epistémico", minLines = 2, tag = "kn_summary_input")
        Spacer(Modifier.height(12.dp))
        NexusPrimaryButton(
            text = "Guardar Nodo Epistémico",
            onClick = {
                vm.addKnowledgeNode(newTitle, newCategory, newState, newSummary)
                newTitle = ""
                newSummary = ""
            },
            enabled = newTitle.isNotBlank() && newSummary.isNotBlank(),
            loading = state.busyAction == "add_kn",
            tag = "add_kn_button",
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ConsolidationTab(state: NexusUiState, vm: NexusViewModel) {
    InstrumentCard(accentColor = NexusColors.AmberWarn) {
        Text("MOTOR DE CONSOLIDACIÓN DE MEMORIA", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
        Spacer(Modifier.height(4.dp))
        Text(
            "Detecta duplicados semánticos (>0.78 coseno) y contradicciones para fusionar bajo supervisión.",
            style = MaterialTheme.typography.bodySmall,
            color = NexusColors.TextSecondary
        )
        Spacer(Modifier.height(12.dp))
        NexusPrimaryButton(
            text = "Escanear Memoria",
            onClick = { vm.scanConsolidations() },
            loading = state.busyAction == "cons_scan",
            tag = "scan_consolidation_button",
            modifier = Modifier.fillMaxWidth()
        )
    }

    if (state.consolidations.isEmpty()) {
        InstrumentCard {
            Text("Sin propuestas de consolidación todavía.", style = MaterialTheme.typography.bodySmall, color = NexusColors.TextMuted)
        }
    } else {
        state.consolidations.forEach { prop ->
            InstrumentCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(prop.title, style = MaterialTheme.typography.titleSmall, color = NexusColors.TextPrimary, modifier = Modifier.weight(1f))
                    StatusPill(
                        text = prop.status,
                        color = when (prop.status) {
                            "approved" -> NexusColors.EmeraldOk
                            "rejected" -> NexusColors.RoseError
                            "reverted" -> NexusColors.AmberWarn
                            else -> NexusColors.CyanBright
                        }
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(prop.rationale, style = MaterialTheme.typography.bodySmall, color = NexusColors.TextSecondary)
                Spacer(Modifier.height(6.dp))
                Text(prop.proposedContent, style = MaterialTheme.typography.bodySmall, color = NexusColors.TextPrimary)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (prop.status == "pending") {
                        NexusPrimaryButton(
                            text = "Aprobar",
                            onClick = { vm.resolveConsolidation(prop.id, "approved") },
                            containerColor = NexusColors.EmeraldOk,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = { vm.resolveConsolidation(prop.id, "rejected") },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text("Rechazar", color = NexusColors.RoseError)
                        }
                    } else if (prop.status == "approved") {
                        OutlinedButton(
                            onClick = { vm.resolveConsolidation(prop.id, "reverted") },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Text("Rollback a Pendiente", color = NexusColors.AmberWarn)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultKvStorageTab(state: NexusUiState, vm: NexusViewModel) {
    var bucket by remember { mutableStateOf("runtime") }
    var kvKey by remember { mutableStateOf("") }
    var kvVal by remember { mutableStateOf("") }
    var storageUri by remember { mutableStateOf("gs://nexus-vault/checkpoints/warcore_v1.bin") }

    InstrumentCard(accentColor = NexusColors.CyanPrimary) {
        Text("KEY-VALUE VAULT (/api/kv)", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
        Spacer(Modifier.height(8.dp))
        NexusTextField(value = bucket, onValueChange = { bucket = it }, label = "Bucket", tag = "kv_bucket_input")
        Spacer(Modifier.height(8.dp))
        NexusTextField(value = kvKey, onValueChange = { kvKey = it }, label = "Clave", tag = "kv_key_input")
        Spacer(Modifier.height(8.dp))
        NexusTextField(value = kvVal, onValueChange = { kvVal = it }, label = "Valor (JSON o texto)", mono = true, tag = "kv_val_input")
        Spacer(Modifier.height(10.dp))
        NexusPrimaryButton(
            text = "Guardar Clave KV",
            onClick = {
                vm.saveKv(bucket, kvKey, kvVal)
                kvKey = ""
                kvVal = ""
            },
            enabled = bucket.isNotBlank() && kvKey.isNotBlank(),
            tag = "save_kv_button",
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        state.kvItems.forEach { item ->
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
                    Text("${item.bucket}/${item.key}", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
                    Text(item.value, style = MaterialTheme.typography.bodySmall, color = NexusColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = { vm.deleteKv(item.bucket, item.key) }, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar clave KV", tint = NexusColors.RoseError)
                }
            }
        }
    }

    InstrumentCard(accentColor = NexusColors.SpectralBlue) {
        Text("STORAGE URI SANITIZER (gs://)", style = MaterialTheme.typography.labelMedium, color = NexusColors.CyanBright)
        Spacer(Modifier.height(8.dp))
        NexusTextField(value = storageUri, onValueChange = { storageUri = it }, label = "URI del artefacto", mono = true, tag = "storage_uri_input")
        Spacer(Modifier.height(10.dp))
        NexusPrimaryButton(
            text = "Sanitizar y Registrar URI",
            onClick = { vm.registerStorageUri(storageUri) },
            enabled = storageUri.isNotBlank(),
            tag = "register_storage_button",
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        state.storageArtifacts.forEach { art ->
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
                    Text(art.name, style = MaterialTheme.typography.labelMedium, color = NexusColors.TextPrimary)
                    Text(art.uri, fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = NexusColors.CyanBright, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = { vm.deleteStorage(art.id) }, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar artefacto", tint = NexusColors.RoseError)
                }
            }
        }
    }
}
