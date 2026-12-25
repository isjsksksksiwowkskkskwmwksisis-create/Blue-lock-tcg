package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.BlueLockRepository
import com.example.data.local.BlueLockDatabase
import com.example.model.MissionCatalog
import com.example.ui.screens.ArenaScreen
import com.example.ui.screens.BattleArenaScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.OnlineModeScreen
import com.example.ui.screens.PacksScreen
import com.example.ui.screens.RecordsScreen
import com.example.ui.screens.SquadScreen
import com.example.ui.theme.DeepCobaltContainer
import com.example.ui.theme.MidnightTurf
import com.example.ui.theme.NeonCyanAura
import com.example.ui.theme.ObsidianPitch
import com.example.ui.theme.RivalCrimson
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.UiState

@Composable
fun BlueLockApp() {
    val viewModel: MainViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val database = BlueLockDatabase.getInstance(app)
                MainViewModel(repository = BlueLockRepository(database))
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val lastPackOpening by viewModel.lastPackOpening.collectAsStateWithLifecycle()
    val isOpeningPack by viewModel.isOpeningPack.collectAsStateWithLifecycle()
    val isClaimingMissionId by viewModel.isClaimingMissionId.collectAsStateWithLifecycle()
    val packCountdownMillis by viewModel.packCountdownMillis.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val activeBattle by viewModel.battleState.collectAsStateWithLifecycle()
    var showOnlineMode by remember { mutableStateOf(false) }
    var onlineBannerMessage by remember { mutableStateOf<String?>(null) }

    val claimableMissions = (profileState as? UiState.Success)?.data?.let {
        remember(it) { MissionCatalog.countClaimable(it) }
    } ?: 0

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        val msg = statusBanner ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusBanner()
    }

    LaunchedEffect(onlineBannerMessage) {
        val msg = onlineBannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        onlineBannerMessage = null
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianPitch)
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianPitch,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail && activeBattle == null && !showOnlineMode) {
                    NavigationBar(
                        containerColor = MidnightTurf,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    if (tab == MainTab.MISSIONS && claimableMissions > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge { Text("$claimableMissions") }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = tabIcon(tab, selected),
                                                contentDescription = tabLabel(tab)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tabLabel(tab)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = tabLabel(tab),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NeonCyanAura,
                                    selectedTextColor = NeonCyanAura,
                                    indicatorColor = DeepCobaltContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail && activeBattle == null && !showOnlineMode) {
                    NavigationRail(
                        containerColor = MidnightTurf,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    if (tab == MainTab.MISSIONS && claimableMissions > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge { Text("$claimableMissions") }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = tabIcon(tab, selected),
                                                contentDescription = tabLabel(tab)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = tabIcon(tab, selected),
                                            contentDescription = tabLabel(tab)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = tabLabel(tab),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NeonCyanAura,
                                    selectedTextColor = NeonCyanAura,
                                    indicatorColor = DeepCobaltContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxSize()
                    ) {
                        when (val state = profileState) {
                            is UiState.Loading -> {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(
                                        color = NeonCyanAura,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Loading Blue Lock Vault...",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TextSecondary
                                    )
                                }
                            }
                            is UiState.Error -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Vault Error",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = RivalCrimson
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = state.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                            is UiState.Success -> {
                                val profile = state.data
                                val battle = activeBattle
                                if (battle != null) {
                                    BattleArenaScreen(
                                        battleState = battle,
                                        onAttachEnergyToActive = viewModel::attachEnergyToActive,
                                        onAttachEnergyToBench = viewModel::attachEnergyToBench,
                                        onDeployToBench = viewModel::deployBattleCardToBench,
                                        onRetreatToBench = viewModel::retreatActiveToBench,
                                        onAttack = viewModel::attackWithActive,
                                        onEndTurn = viewModel::endTurnWithoutAttack,
                                        onPromoteFromBench = viewModel::promoteFromBench,
                                        onRematch = viewModel::rematchBattle,
                                        onExitBattle = viewModel::exitBattle
                                    )
                                } else if (showOnlineMode) {
                                    OnlineModeScreen(
                                        localProfile = profile,
                                        onBackToOffline = { showOnlineMode = false },
                                        onShowBanner = { msg -> onlineBannerMessage = msg }
                                    )
                                } else {
                                    when (selectedTab) {
                                        MainTab.PACKS -> PacksScreen(
                                            profile = profile,
                                            packCountdownMillis = packCountdownMillis,
                                            isOpeningPack = isOpeningPack,
                                            lastPackOpening = lastPackOpening,
                                            onOpenMissions = viewModel::openMissionsTab,
                                            onOpenOnlineMode = { showOnlineMode = true },
                                            onOpenRandomPack = viewModel::openRandomPack,
                                            onOpenPack = viewModel::openPack,
                                            onDismissPackOpening = viewModel::dismissPackOpening,
                                            onDraftPulledCard = viewModel::toggleCardInDeck
                                        )
                                        MainTab.ARENA -> ArenaScreen(
                                            profile = profile,
                                            onStartBattle = viewModel::startBattle,
                                            onOpenOnlineMode = { showOnlineMode = true }
                                        )
                                        MainTab.MISSIONS -> MissionsScreen(
                                            profile = profile,
                                            claimingMissionId = isClaimingMissionId,
                                            onClaimMission = viewModel::claimMission
                                        )
                                        MainTab.SQUAD -> SquadScreen(
                                            profile = profile,
                                            onUnlockCard = viewModel::unlockCard,
                                            onSwapDeckSlot = viewModel::swapDeckSlot,
                                            onDraftCard = viewModel::toggleCardInDeck
                                        )
                                        MainTab.RECORDS -> RecordsScreen(profile = profile)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun tabLabel(tab: MainTab): String = when (tab) {
    MainTab.PACKS -> stringResource(R.string.tab_packs)
    MainTab.ARENA -> stringResource(R.string.tab_arena)
    MainTab.MISSIONS -> stringResource(R.string.tab_missions)
    MainTab.SQUAD -> stringResource(R.string.tab_squad)
    MainTab.RECORDS -> stringResource(R.string.tab_records)
}

private fun tabIcon(tab: MainTab, selected: Boolean) = when (tab) {
    MainTab.PACKS -> if (selected) Icons.Filled.Style else Icons.Outlined.Style
    MainTab.ARENA -> if (selected) Icons.Filled.SportsSoccer else Icons.Outlined.SportsSoccer
    MainTab.MISSIONS -> if (selected) Icons.Filled.TaskAlt else Icons.Outlined.TaskAlt
    MainTab.SQUAD -> if (selected) Icons.Filled.Groups else Icons.Outlined.Groups
    MainTab.RECORDS -> if (selected) Icons.Filled.EmojiEvents else Icons.Outlined.EmojiEvents
}
