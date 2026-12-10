package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.NexusPanel
import com.example.model.PanelGroup
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NexusColors
import com.example.ui.theme.NexusTheme
import com.example.viewmodel.NexusUiState
import com.example.viewmodel.NexusViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val windowSizeClass = calculateWindowSizeClass(this)
            NexusTheme {
                NexusOmegaApp(widthSizeClass = windowSizeClass.widthSizeClass)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NexusOmegaApp(
    widthSizeClass: WindowWidthSizeClass,
    vm: NexusViewModel = viewModel()
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var paletteOpen by remember { mutableStateOf(false) }

    BackHandler(enabled = state.activePanel != NexusPanel.COMMAND_CENTER) {
        vm.navigateBack()
    }

    val isExpanded = widthSizeClass != WindowWidthSizeClass.Compact

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = NexusColors.DeepSurface,
                drawerContentColor = NexusColors.TextPrimary,
                modifier = Modifier.widthIn(max = 310.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "NEXUS Ω",
                                style = MaterialTheme.typography.headlineSmall,
                                color = NexusColors.CyanBright,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "NEURAL COMMAND · 12 MÓDULOS",
                                style = MaterialTheme.typography.labelSmall,
                                color = NexusColors.TextMuted
                            )
                        }
                        StatusPill(
                            text = state.coreState.name,
                            color = operationalStateColor(state.coreState)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = NexusColors.BorderSubtle)
                    Spacer(Modifier.height(8.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(NexusPanel.entries) { panel ->
                            val selected = panel == state.activePanel
                            NavigationDrawerItem(
                                label = {
                                    Column {
                                        Text(
                                            text = "${panel.index}. ${panel.label}",
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = panel.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NexusColors.TextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                },
                                selected = selected,
                                onClick = {
                                    vm.navigateTo(panel)
                                    scope.launch { drawerState.close() }
                                },
                                colors = NavigationDrawerItemDefaults.colors(
                                    selectedContainerColor = NexusColors.CyanPrimary.copy(alpha = 0.16f),
                                    selectedTextColor = NexusColors.CyanBright,
                                    unselectedContainerColor = NexusColors.DeepSurface,
                                    unselectedTextColor = NexusColors.TextPrimary
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("drawer_panel_${panel.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .nexusGridBackdrop()
        ) {
            if (isExpanded) {
                NavigationRail(
                    containerColor = NexusColors.DeepSurface,
                    contentColor = NexusColors.TextPrimary,
                    modifier = Modifier.statusBarsPadding().navigationBarsPadding()
                ) {
                    Spacer(Modifier.height(8.dp))
                    IconButton(
                        onClick = { scope.launch { drawerState.open() } },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Filled.Menu, contentDescription = "Abrir menú de 12 módulos", tint = NexusColors.CyanBright)
                    }
                    Spacer(Modifier.height(8.dp))
                    PrimaryNavDestinations.forEach { dest ->
                        val selected = state.activePanel.group == dest.group
                        NavigationRailItem(
                            selected = selected,
                            onClick = { vm.navigateTo(dest.defaultPanel) },
                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                            label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = NexusColors.CyanBright,
                                selectedTextColor = NexusColors.CyanBright,
                                indicatorColor = NexusColors.CyanPrimary.copy(alpha = 0.18f),
                                unselectedIconColor = NexusColors.TextSecondary,
                                unselectedTextColor = NexusColors.TextSecondary
                            )
                        )
                    }
                }
            }

            Scaffold(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = NexusColors.DeepSurface.copy(alpha = 0.94f),
                            titleContentColor = NexusColors.TextPrimary
                        ),
                        navigationIcon = {
                            IconButton(
                                onClick = { scope.launch { drawerState.open() } },
                                modifier = Modifier.size(48.dp).testTag("open_drawer_button")
                            ) {
                                Icon(Icons.Filled.Menu, contentDescription = "Abrir navegación de módulos", tint = NexusColors.CyanBright)
                            }
                        },
                        title = {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "NEXUS Ω",
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = NexusColors.CyanBright
                                    )
                                    StatusPill(
                                        text = "CORE:${state.coreState.name}",
                                        color = operationalStateColor(state.coreState)
                                    )
                                }
                                Text(
                                    text = "${state.activePanel.index} / ${state.activePanel.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NexusColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { vm.navigateTo(NexusPanel.FLIGHT_RECORDER) },
                                modifier = Modifier.size(48.dp).testTag("flight_recorder_shortcut")
                            ) {
                                Icon(Icons.Filled.FlightTakeoff, contentDescription = "Abrir Flight Recorder", tint = NexusColors.CyanBright)
                            }
                            IconButton(
                                onClick = { paletteOpen = true },
                                modifier = Modifier.size(48.dp).testTag("command_palette_button")
                            ) {
                                Icon(Icons.Filled.Search, contentDescription = "Abrir Command Palette", tint = NexusColors.TextPrimary)
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!isExpanded) {
                        NavigationBar(
                            containerColor = NexusColors.DeepSurface.copy(alpha = 0.96f),
                            tonalElevation = 0.dp
                        ) {
                            PrimaryNavDestinations.forEach { dest ->
                                val selected = state.activePanel.group == dest.group
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { vm.navigateTo(dest.defaultPanel) },
                                    icon = { Icon(dest.icon, contentDescription = dest.label) },
                                    label = { Text(dest.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = NexusColors.CyanBright,
                                        selectedTextColor = NexusColors.CyanBright,
                                        indicatorColor = NexusColors.CyanPrimary.copy(alpha = 0.18f),
                                        unselectedIconColor = NexusColors.TextSecondary,
                                        unselectedTextColor = NexusColors.TextSecondary
                                    ),
                                    modifier = Modifier.testTag("bottom_nav_${dest.group.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Sub-module quick switcher for grouped labs/core/system panels
                        val groupPanels = NexusPanel.entries.filter { it.group == state.activePanel.group }
                        if (groupPanels.size > 1) {
                            NexusChipRow(
                                options = groupPanels.map { it to "${it.index}. ${it.label}" },
                                selected = state.activePanel,
                                onSelect = { vm.navigateTo(it) }
                            )
                        }

                        // Status / Error Banner
                        state.statusBanner?.let { msg ->
                            BannerMessage(text = msg, isError = false, onDismiss = { vm.clearBanners() })
                        }
                        state.errorBanner?.let { err ->
                            BannerMessage(text = err, isError = true, onDismiss = { vm.clearBanners() })
                        }

                        // Active Panel Content
                        ActivePanelHost(state = state, vm = vm)

                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }

    if (paletteOpen) {
        CommandPaletteDialog(
            onSelect = { panel ->
                vm.navigateTo(panel)
                paletteOpen = false
            },
            onDismiss = { paletteOpen = false }
        )
    }
}

@Composable
private fun ActivePanelHost(state: NexusUiState, vm: NexusViewModel) {
    when (state.activePanel) {
        NexusPanel.COMMAND_CENTER -> CommandCenterScreen(state, vm)
        NexusPanel.NEURAL_CORE -> NeuralCoreScreen(state, vm)
        NexusPanel.MEMORY_VAULT -> MemoryVaultScreen(state, vm)
        NexusPanel.MODEL_FOUNDRY -> ModelFoundryScreen(state, vm)
        NexusPanel.PREDICTION_LAB -> PredictionLabScreen(state, vm)
        NexusPanel.STRATEGY_LAB -> StrategyLabScreen(state, vm)
        NexusPanel.AGENT_ORCHESTRATOR -> AgentOrchestratorScreen(state, vm)
        NexusPanel.FLIGHT_RECORDER -> FlightRecorderScreen(state, vm)
        NexusPanel.BENCHMARK -> BenchmarkScreen(state, vm)
        NexusPanel.SECURITY_GOVERNANCE -> SecurityGovernanceScreen(state, vm)
        NexusPanel.SYSTEM_TERMINAL -> SystemTerminalScreen(state, vm)
        NexusPanel.CONFIGURATION -> ConfigurationScreen(state, vm)
    }
}

@Composable
private fun BannerMessage(text: String, isError: Boolean, onDismiss: () -> Unit) {
    val accent = if (isError) NexusColors.RoseError else NexusColors.EmeraldOk
    Surface(
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = NexusColors.TextPrimary,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Filled.Close, contentDescription = "Cerrar aviso", tint = accent)
            }
        }
    }
}

@Composable
private fun CommandPaletteDialog(
    onSelect: (NexusPanel) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val matches = NexusPanel.entries.filter { p ->
        query.isBlank() ||
            p.label.contains(query, ignoreCase = true) ||
            p.subtitle.contains(query, ignoreCase = true) ||
            p.index.contains(query)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NexusColors.GraphiteSurface,
        titleContentColor = NexusColors.CyanBright,
        title = { Text("NEXUS Ω · Command Palette", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                NexusTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = "Saltar a cualquier módulo...",
                    placeholder = "Ej. Flight, Memory, Strategy, BPE",
                    tag = "palette_search_input"
                )
                Column(
                    modifier = Modifier
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    matches.forEach { panel ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(NexusColors.DeepSurface)
                                .border(1.dp, NexusColors.BorderSubtle, RoundedCornerShape(8.dp))
                                .clickable { onSelect(panel) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${panel.index}. ${panel.label}", style = MaterialTheme.typography.labelLarge, color = NexusColors.TextPrimary)
                                Text(panel.subtitle, style = MaterialTheme.typography.labelSmall, color = NexusColors.TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Text(panel.group.label, style = MaterialTheme.typography.labelSmall, color = NexusColors.CyanBright)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = NexusColors.CyanBright)
            }
        }
    )
}

private data class PrimaryNavItem(
    val group: PanelGroup,
    val label: String,
    val icon: ImageVector,
    val defaultPanel: NexusPanel
)

private val PrimaryNavDestinations = listOf(
    PrimaryNavItem(PanelGroup.COMMAND, "Command", Icons.Filled.Dashboard, NexusPanel.COMMAND_CENTER),
    PrimaryNavItem(PanelGroup.CORE, "Core", Icons.Filled.Psychology, NexusPanel.NEURAL_CORE),
    PrimaryNavItem(PanelGroup.MEMORY, "Memory", Icons.Filled.Storage, NexusPanel.MEMORY_VAULT),
    PrimaryNavItem(PanelGroup.LABS, "Labs", Icons.Filled.Science, NexusPanel.MODEL_FOUNDRY),
    PrimaryNavItem(PanelGroup.SYSTEM, "System", Icons.Filled.Settings, NexusPanel.FLIGHT_RECORDER)
)
