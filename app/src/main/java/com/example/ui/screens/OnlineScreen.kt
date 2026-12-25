package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.remote.GoogleSignInButton
import com.example.data.remote.OnlineRepository
import com.example.data.remote.attemptAutoSignIn
import com.example.data.remote.signOutWithCleanup
import com.example.model.OnlineMatch
import com.example.model.OnlineMatchStatus
import com.example.model.OnlineProfile
import com.example.model.PlayerProfile
import com.example.ui.theme.CardBorderDim
import com.example.ui.theme.CardSurface
import com.example.ui.theme.EgoGold
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.MidnightTurf
import com.example.ui.theme.NeonCyanAura
import com.example.ui.theme.ObsidianPitch
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.RivalCrimson
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.OnlineViewModel
import com.example.ui.viewmodel.UiState
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

private enum class OnlineSubTab {
    LOBBIES,
    LEADERBOARD
}

@Composable
fun OnlineModeScreen(
    localProfile: PlayerProfile,
    onBackToOffline: () -> Unit,
    onShowBanner: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToOffline() }

    val auth = remember { FirebaseAuth.getInstance() }
    var currentUser by remember { mutableStateOf(auth.currentUser) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        OnlineAuthGateScreen(
            onBackToOffline = onBackToOffline,
            onAuthSuccess = { currentUser = auth.currentUser },
            onAuthError = onShowBanner,
            modifier = modifier
        )
    } else {
        val uid = user.uid
        key(uid) {
            val onlineViewModel: OnlineViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val dbId = context.applicationContext.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        OnlineViewModel(
                            userId = uid,
                            repository = OnlineRepository(db = db, auth = auth)
                        )
                    }
                }
            )
            OnlineAuthenticatedHub(
                localProfile = localProfile,
                viewModel = onlineViewModel,
                onBackToOffline = onBackToOffline,
                onSignOut = {
                    signOutWithCleanup(
                        credentialManager = credentialManager,
                        scope = scope,
                        onBeforeSignOut = { onlineViewModel.closeMatch() },
                        onSignOutComplete = { currentUser = null }
                    )
                },
                onShowBanner = onShowBanner,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun OnlineAuthGateScreen(
    onBackToOffline: () -> Unit,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianPitch)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackToOffline,
                modifier = Modifier.testTag("online_auth_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to offline arena",
                    tint = TextPrimary
                )
            }
            Text(
                text = "ONLINE PvP ARENA",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = NeonCyanAura
            )
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CardSurface,
            border = BorderStroke(1.2.dp, NeonCyanAura.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_arena_pitch),
                        contentDescription = "Blue Lock Online Arena",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ObsidianPitch.copy(alpha = 0.2f),
                                        CardSurface
                                    )
                                )
                            )
                    )
                    Surface(
                        shape = CircleShape,
                        color = ObsidianPitch.copy(alpha = 0.85f),
                        border = BorderStroke(1.5.dp, NeonCyanAura),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Public,
                                contentDescription = null,
                                tint = NeonCyanAura,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "STEP ONTO THE WORLD STAGE",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Sign in with Google to challenge real Egoists in live 1v1 Pocket matches, climb the global Elo leaderboard, and sync your 8-card squad.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OnlineFeatureBadge("LIVE 1v1", NeonCyanAura, Modifier.weight(1f))
                        OnlineFeatureBadge("ELO RANK", EgoGold, Modifier.weight(1f))
                        OnlineFeatureBadge("REAL-TIME", PitchEmerald, Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    GoogleSignInButton(
                        onAuthSuccess = onAuthSuccess,
                        onAuthError = onAuthError,
                        label = "Sign in with Google"
                    )

                    Text(
                        text = "Offline Bots, Packs, Missions & Squad remain playable anytime without signing in.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        OutlinedButton(
            onClick = onBackToOffline,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, CardBorderDim),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("online_continue_offline_button")
        ) {
            Text(
                text = "BACK TO OFFLINE BOTS",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun OnlineAuthenticatedHub(
    localProfile: PlayerProfile,
    viewModel: OnlineViewModel,
    onBackToOffline: () -> Unit,
    onSignOut: () -> Unit,
    onShowBanner: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val myProfileState by viewModel.myProfileState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val openMatchesState by viewModel.openMatchesState.collectAsStateWithLifecycle()
    val myMatchesState by viewModel.myMatchesState.collectAsStateWithLifecycle()
    val activeMatchState by viewModel.activeMatchState.collectAsStateWithLifecycle()
    val energyBufferedForTurn by viewModel.energyBufferedForTurn.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val onlineMessage by viewModel.onlineMessage.collectAsStateWithLifecycle()

    var subTab by remember { mutableStateOf(OnlineSubTab.LOBBIES) }

    LaunchedEffect(viewModel.userId, localProfile.activeDeckIds, localProfile.blueLockRank) {
        viewModel.syncProfile(localProfile)
    }

    LaunchedEffect(onlineMessage) {
        val msg = onlineMessage ?: return@LaunchedEffect
        onShowBanner(msg)
        viewModel.clearMessage()
    }

    val openMatch = (activeMatchState as? UiState.Success)?.data
    if (openMatch != null) {
        OnlineBattleScreen(
            match = openMatch,
            currentUserId = viewModel.userId,
            energyBufferedForTurn = energyBufferedForTurn,
            isBusy = isBusy,
            onAttachEnergy = viewModel::bufferEnergyForTurn,
            onAttack = { attackIdx -> viewModel.playTurn(openMatch, attackIdx) },
            onChargeAndPass = { viewModel.playTurn(openMatch, null) },
            onForfeitOrCancel = { viewModel.forfeitOrCancel(openMatch) },
            onExitToLobby = viewModel::closeMatch,
            modifier = modifier
        )
        return
    }

    val myOnlineProfile = (myProfileState as? UiState.Success)?.data

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianPitch),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onBackToOffline,
                        modifier = Modifier.testTag("online_hub_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to offline bots",
                            tint = TextPrimary
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Wifi,
                                contentDescription = null,
                                tint = PitchEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "ONLINE PvP ARENA",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = viewModel.currentDisplayName(),
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyanAura
                        )
                    }
                }

                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("online_sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Sign out",
                        tint = TextSecondary
                    )
                }
            }
        }

        // Player Online Rating Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardSurface,
                border = BorderStroke(1.2.dp, NeonCyanAura.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(MidnightTurf, CardSurface, ElectricCobalt.copy(alpha = 0.22f))
                            )
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OnlineStatCell(
                            label = "PvP RATING",
                            value = "${myOnlineProfile?.rating ?: 1000L}",
                            color = EgoGold,
                            modifier = Modifier.weight(1f)
                        )
                        OnlineStatCell(
                            label = "RECORD",
                            value = "${myOnlineProfile?.wins ?: 0L}W-${myOnlineProfile?.losses ?: 0L}L",
                            color = PitchEmerald,
                            modifier = Modifier.weight(1f)
                        )
                        OnlineStatCell(
                            label = "GOALS",
                            value = "${myOnlineProfile?.goalsScored ?: 0L}",
                            color = NeonCyanAura,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Button(
                        onClick = { viewModel.createMatch(localProfile) },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCobalt,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("online_create_match_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBusy) "CREATING ARENA..." else "CREATE 1v1 ARENA",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        // Sub-Tab Switcher
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OnlineTabChip(
                    label = "LIVE LOBBIES",
                    icon = Icons.Filled.SportsSoccer,
                    selected = subTab == OnlineSubTab.LOBBIES,
                    onClick = { subTab = OnlineSubTab.LOBBIES },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("online_tab_lobbies")
                )
                OnlineTabChip(
                    label = "LEADERBOARD",
                    icon = Icons.Filled.Leaderboard,
                    selected = subTab == OnlineSubTab.LEADERBOARD,
                    onClick = { subTab = OnlineSubTab.LEADERBOARD },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("online_tab_leaderboard")
                )
            }
        }

        if (subTab == OnlineSubTab.LOBBIES) {
            // My Active / Waiting Matches
            when (val myState = myMatchesState) {
                is UiState.Success -> {
                    val liveMine = myState.data.filter { it.parsedStatus != OnlineMatchStatus.FINISHED }
                    if (liveMine.isNotEmpty()) {
                        item {
                            Text(
                                text = "YOUR LIVE MATCHES (${liveMine.size})",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = NeonCyanAura
                            )
                        }
                        items(liveMine, key = { "my_${it.id}" }) { match ->
                            OnlineMatchCard(
                                match = match,
                                currentUserId = viewModel.userId,
                                isMine = true,
                                isBusy = isBusy,
                                onPrimaryAction = { viewModel.openMatch(match.id) },
                                onCancelAction = { viewModel.forfeitOrCancel(match) }
                            )
                        }
                    }
                }
                is UiState.Error -> {
                    item { InlineErrorCard(myState.message) }
                }
                is UiState.Loading -> Unit
            }

            // Open Waiting Lobbies
            item {
                Text(
                    text = "OPEN CHALLENGERS",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = EgoGold
                )
            }

            when (val openState = openMatchesState) {
                is UiState.Loading -> {
                    item { CenteredLoader("Searching live arenas...") }
                }
                is UiState.Error -> {
                    item { InlineErrorCard(openState.message) }
                }
                is UiState.Success -> {
                    val joinable = openState.data.filter { it.hostUid != viewModel.userId }
                    if (joinable.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No Open Arenas Right Now",
                                subtitle = "Tap CREATE 1v1 ARENA above to host a live match for other Egoists to join!"
                            )
                        }
                    } else {
                        items(joinable, key = { "open_${it.id}" }) { match ->
                            OnlineMatchCard(
                                match = match,
                                currentUserId = viewModel.userId,
                                isMine = false,
                                isBusy = isBusy,
                                onPrimaryAction = { viewModel.joinMatch(match, localProfile) },
                                onCancelAction = null
                            )
                        }
                    }
                }
            }
        } else {
            // Global Leaderboard
            when (val lbState = leaderboardState) {
                is UiState.Loading -> {
                    item { CenteredLoader("Loading global leaderboard...") }
                }
                is UiState.Error -> {
                    item { InlineErrorCard(lbState.message) }
                }
                is UiState.Success -> {
                    if (lbState.data.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No Ranked Egoists Yet",
                                subtitle = "Your profile is syncing to the Blue Lock global leaderboard."
                            )
                        }
                    } else {
                        itemsIndexed(lbState.data, key = { _, p -> p.userId.ifBlank { p.id } }) { index, entry ->
                            LeaderboardRow(
                                rank = index + 1,
                                entry = entry,
                                isCurrentUser = entry.userId == viewModel.userId
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun OnlineMatchCard(
    match: OnlineMatch,
    currentUserId: String,
    isMine: Boolean,
    isBusy: Boolean,
    onPrimaryAction: () -> Unit,
    onCancelAction: (() -> Unit)?
) {
    val isWaiting = match.parsedStatus == OnlineMatchStatus.WAITING
    val isMyTurn = match.parsedStatus == OnlineMatchStatus.ACTIVE && match.turnUid == currentUserId

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(
            width = 1.dp,
            color = when {
                isMyTurn -> PitchEmerald
                isMine -> NeonCyanAura.copy(alpha = 0.65f)
                else -> CardBorderDim
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = if (isMine && !isWaiting) "vs ${match.opponentName(currentUserId)}" else "${match.hostName}'s Arena",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        isWaiting && isMine -> "Waiting for opponent..."
                        isWaiting -> "${match.hostDeckCardIds.size}-Card Deck • Open Challenge"
                        isMyTurn -> "YOUR TURN • Score ${match.myPoints(currentUserId)}-${match.opponentPoints(currentUserId)}"
                        else -> "Opponent's turn • Score ${match.myPoints(currentUserId)}-${match.opponentPoints(currentUserId)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = when {
                        isMyTurn -> PitchEmerald
                        isWaiting && isMine -> EgoGold
                        else -> TextSecondary
                    }
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (onCancelAction != null && isWaiting) {
                    IconButton(
                        onClick = onCancelAction,
                        enabled = !isBusy,
                        modifier = Modifier.testTag("online_cancel_match_${match.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Cancel waiting lobby",
                            tint = RivalCrimson
                        )
                    }
                }
                Button(
                    onClick = onPrimaryAction,
                    enabled = !isBusy,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isMine) NeonCyanAura else ElectricCobalt,
                        contentColor = if (isMine) ObsidianPitch else Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag(if (isMine) "online_resume_${match.id}" else "online_join_${match.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isMine) "OPEN" else "JOIN",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun LeaderboardRow(
    rank: Int,
    entry: OnlineProfile,
    isCurrentUser: Boolean
) {
    val rankColor = when (rank) {
        1 -> EgoGold
        2 -> Color(0xFFD1D5DB)
        3 -> Color(0xFFCD7F32)
        else -> TextMuted
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isCurrentUser) ElevatedSlate else CardSurface,
        border = BorderStroke(
            width = if (isCurrentUser) 1.5.dp else 1.dp,
            color = if (isCurrentUser) NeonCyanAura else CardBorderDim
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = rankColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, rankColor.copy(alpha = 0.6f)),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "#$rank",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = rankColor
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = entry.displayName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isCurrentUser) NeonCyanAura else TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isCurrentUser) {
                        Text(
                            text = "(YOU)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = NeonCyanAura
                        )
                    }
                }
                Text(
                    text = "${entry.wins}W-${entry.losses}L • ${entry.goalsScored} Goals • OVR ${entry.squadAvgOvr}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = EgoGold,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${entry.rating}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = EgoGold
                )
            }
        }
    }
}

@Composable
private fun OnlineTabChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) NeonCyanAura.copy(alpha = 0.2f) else ElevatedSlate,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) NeonCyanAura else CardBorderDim
        ),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) NeonCyanAura else TextMuted,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) NeonCyanAura else TextSecondary
            )
        }
    }
}

@Composable
private fun OnlineStatCell(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = ObsidianPitch.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, CardBorderDim),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = color
            )
        }
    }
}

@Composable
private fun OnlineFeatureBadge(label: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = color
            )
        }
    }
}

@Composable
private fun CenteredLoader(text: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CircularProgressIndicator(color = NeonCyanAura, modifier = Modifier.size(30.dp))
        Text(text = text, style = MaterialTheme.typography.bodySmall, color = TextMuted)
    }
}

@Composable
private fun InlineErrorCard(message: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, RivalCrimson.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = RivalCrimson,
            modifier = Modifier.padding(14.dp)
        )
    }
}

@Composable
private fun EmptyStateCard(title: String, subtitle: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, CardBorderDim),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}
