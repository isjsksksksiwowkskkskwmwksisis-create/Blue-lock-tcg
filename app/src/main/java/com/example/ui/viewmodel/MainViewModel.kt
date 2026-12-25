package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BlueLockRepository
import com.example.game.BattleEngine
import com.example.model.BattleState
import com.example.model.BlueLockCatalog
import com.example.model.BotTier
import com.example.model.CardPack
import com.example.model.PackOpeningResult
import com.example.model.PackStamina
import com.example.model.PlayerProfile
import com.example.model.PocketTurnPhase
import com.example.model.RivalStratum
import com.example.model.StrikerCard
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class MainTab {
    PACKS,
    ARENA,
    MISSIONS,
    SQUAD,
    RECORDS
}

class MainViewModel(
    private val repository: BlueLockRepository
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(MainTab.PACKS)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _lastPackOpening = MutableStateFlow<PackOpeningResult?>(null)
    val lastPackOpening: StateFlow<PackOpeningResult?> = _lastPackOpening.asStateFlow()

    private val _isOpeningPack = MutableStateFlow(false)
    val isOpeningPack: StateFlow<Boolean> = _isOpeningPack.asStateFlow()

    private val _isClaimingMissionId = MutableStateFlow<String?>(null)
    val isClaimingMissionId: StateFlow<String?> = _isClaimingMissionId.asStateFlow()

    private val _packCountdownMillis = MutableStateFlow(0L)
    val packCountdownMillis: StateFlow<Long> = _packCountdownMillis.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _battleState = MutableStateFlow<BattleState?>(null)
    val battleState: StateFlow<BattleState?> = _battleState.asStateFlow()

    private var rivalTurnJob: Job? = null

    val profileState: StateFlow<UiState<PlayerProfile>> = repository.observeProfile()
        .map<PlayerProfile?, UiState<PlayerProfile>> { profile ->
            if (profile != null) {
                UiState.Success(profile)
            } else {
                UiState.Loading
            }
        }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing local player profile", error)
            emit(UiState.Error(error.message ?: "Failed to load Egoist profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    init {
        viewModelScope.launch {
            val result = repository.ensureProfileInitialized()
            result.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to initialize Egoist profile"
            }
        }
        startPackCountdownTicker()
    }

    private fun startPackCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                val profile = (profileState.value as? UiState.Success)?.data
                if (profile != null) {
                    val now = System.currentTimeMillis()
                    val snapshot = PackStamina.sync(
                        storedCharges = profile.freePackCharges,
                        lastTimestampMs = profile.lastPackChargeTimestampMs,
                        nowMs = now
                    )
                    _packCountdownMillis.value = snapshot.millisUntilNextCharge
                    if (snapshot.charges != profile.freePackCharges) {
                        repository.syncPackStaminaAndDailyReset(now)
                    }
                }
                delay(1000L)
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun openMissionsTab() {
        _selectedTab.value = MainTab.MISSIONS
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun claimMission(missionId: String) {
        if (_isClaimingMissionId.value != null) return
        _isClaimingMissionId.value = missionId
        viewModelScope.launch {
            val result = repository.claimMission(missionId)
            _isClaimingMissionId.value = null
            result.onSuccess { earnedEp ->
                _statusBanner.value = "+$earnedEp EP earned from Mission!"
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to claim mission reward"
            }
        }
    }

    fun openRandomPack() {
        if (_isOpeningPack.value) return
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val now = System.currentTimeMillis()
        val stamina = PackStamina.sync(profile.freePackCharges, profile.lastPackChargeTimestampMs, now)
        val useFreeCharge = stamina.charges > 0
        val cost = BlueLockCatalog.RANDOM_PACK_COST

        if (!useFreeCharge && profile.egoPoints < cost) {
            _statusBanner.value = "0 free packs (next in ${PackStamina.formatCountdown(stamina.millisUntilNextCharge)}) & need ${cost - profile.egoPoints} EP — complete Missions!"
            return
        }

        _isOpeningPack.value = true
        val openingResult = BlueLockCatalog.openRandomPack(
            alreadyUnlockedIds = profile.unlockedCardIds.toSet(),
            usedFreeCharge = useFreeCharge
        )
        viewModelScope.launch {
            val result = repository.openPackAndSave(openingResult = openingResult, nowMs = now)
            _isOpeningPack.value = false
            result.onSuccess {
                _lastPackOpening.value = openingResult
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to open random pack"
            }
        }
    }

    fun openPack(pack: CardPack) {
        if (_isOpeningPack.value) return
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val now = System.currentTimeMillis()
        val stamina = PackStamina.sync(profile.freePackCharges, profile.lastPackChargeTimestampMs, now)
        val useFreeCharge = stamina.charges > 0

        if (!useFreeCharge && profile.egoPoints < pack.cost) {
            _statusBanner.value = "0 free packs (next in ${PackStamina.formatCountdown(stamina.millisUntilNextCharge)}) & need ${pack.cost - profile.egoPoints} EP — complete Missions!"
            return
        }

        _isOpeningPack.value = true
        val openingResult = BlueLockCatalog.openPack(
            pack = pack,
            alreadyUnlockedIds = profile.unlockedCardIds.toSet(),
            usedFreeCharge = useFreeCharge
        )
        viewModelScope.launch {
            val result = repository.openPackAndSave(openingResult = openingResult, nowMs = now)
            _isOpeningPack.value = false
            result.onSuccess {
                _lastPackOpening.value = openingResult
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to open pack"
            }
        }
    }

    fun dismissPackOpening() {
        _lastPackOpening.value = null
    }

    fun toggleCardInDeck(cardId: String) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        if (cardId !in profile.unlockedCardIds) return

        val currentDeck = profile.activeDeckIds.toMutableList()
        if (cardId in currentDeck) {
            _statusBanner.value = "Tap a slot in your Active 8-Card Deck above to swap positions."
            return
        }

        val updatedDeck = (listOf(cardId) + currentDeck).take(8)
        viewModelScope.launch {
            val result = repository.updateActiveDeck(updatedDeck)
            result.onSuccess {
                val card = BlueLockCatalog.getCard(cardId)
                _statusBanner.value = "${card.name} (${card.title}) drafted into active 8-card deck!"
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to update deck"
            }
        }
    }

    fun swapDeckSlot(slotIndex: Int, replacementCardId: String) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        if (slotIndex !in profile.activeDeckIds.indices) return
        if (replacementCardId !in profile.unlockedCardIds) return

        val updatedDeck = profile.activeDeckIds.toMutableList()
        val existingIdx = updatedDeck.indexOf(replacementCardId)
        if (existingIdx >= 0) {
            val temp = updatedDeck[slotIndex]
            updatedDeck[slotIndex] = replacementCardId
            updatedDeck[existingIdx] = temp
        } else {
            updatedDeck[slotIndex] = replacementCardId
        }

        viewModelScope.launch {
            val result = repository.updateActiveDeck(updatedDeck)
            result.onSuccess {
                _statusBanner.value = "Squad formation updated!"
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to update squad"
            }
        }
    }

    fun unlockCard(card: StrikerCard) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        if (card.id in profile.unlockedCardIds) return
        if (profile.egoPoints < card.unlockCost) {
            _statusBanner.value = "Need ${card.unlockCost - profile.egoPoints} more Ego Points to scout ${card.name}."
            return
        }

        viewModelScope.launch {
            val result = repository.unlockCard(
                cardId = card.id,
                cost = card.unlockCost
            )
            result.onSuccess {
                _statusBanner.value = "Scouted ${card.name} (${card.title})!"
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to unlock striker"
            }
        }
    }

    fun startBattle(rival: RivalStratum) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        rivalTurnJob?.cancel()
        _battleState.value = BattleEngine.startMatch(
            rival = rival,
            playerDeckIds = profile.activeDeckIds
        )
    }

    fun attachEnergyToActive() {
        val current = _battleState.value ?: return
        _battleState.value = BattleEngine.attachEnergyToActive(current)
    }

    fun attachEnergyToBench(benchInstanceId: String) {
        val current = _battleState.value ?: return
        _battleState.value = BattleEngine.attachEnergyToBench(current, benchInstanceId)
    }

    fun deployBattleCardToBench(card: StrikerCard) {
        val current = _battleState.value ?: return
        _battleState.value = BattleEngine.deployToBench(current, card)
    }

    fun retreatActiveToBench(benchInstanceId: String) {
        val current = _battleState.value ?: return
        _battleState.value = BattleEngine.retreatToBench(current, benchInstanceId)
    }

    fun attackWithActive(attackIndex: Int) {
        val current = _battleState.value ?: return
        val next = BattleEngine.playerAttack(current, attackIndex)
        if (next === current) return
        _battleState.value = next
        if (current.phase != PocketTurnPhase.FINISHED && next.phase == PocketTurnPhase.FINISHED) {
            saveFinishedMatch(next)
        } else if (next.phase == PocketTurnPhase.RIVAL_THINKING) {
            scheduleRivalTurn()
        }
    }

    fun endTurnWithoutAttack() {
        val current = _battleState.value ?: return
        val next = BattleEngine.endTurnWithoutAttack(current)
        if (next === current) return
        _battleState.value = next
        if (next.phase == PocketTurnPhase.RIVAL_THINKING) {
            scheduleRivalTurn()
        }
    }

    fun promoteFromBench(benchInstanceId: String) {
        val current = _battleState.value ?: return
        _battleState.value = BattleEngine.promoteFromBench(current, benchInstanceId)
    }

    private fun scheduleRivalTurn() {
        rivalTurnJob?.cancel()
        rivalTurnJob = viewModelScope.launch {
            delay(RIVAL_TURN_DELAY_MS)
            val current = _battleState.value ?: return@launch
            if (current.phase != PocketTurnPhase.RIVAL_THINKING) return@launch
            val next = BattleEngine.resolveRivalTurn(current)
            _battleState.value = next
            if (next.phase == PocketTurnPhase.FINISHED) {
                saveFinishedMatch(next)
            }
        }
    }

    fun rematchBattle() {
        val current = _battleState.value ?: return
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        rivalTurnJob?.cancel()
        _battleState.value = BattleEngine.startMatch(
            rival = current.rival,
            playerDeckIds = profile.activeDeckIds
        )
    }

    fun exitBattle() {
        rivalTurnJob?.cancel()
        _battleState.value = null
    }

    private fun saveFinishedMatch(finished: BattleState) {
        val rankClimb = if (finished.didPlayerWin) finished.rival.rankClimbOnWin else 0L
        val isGodTier = finished.rival.tier == BotTier.GOD_TIER
        viewModelScope.launch {
            val result = repository.recordMatchResult(
                won = finished.didPlayerWin,
                playerGoals = finished.goalsScoredByPlayer,
                isGodTierBot = isGodTier,
                rankClimb = rankClimb
            )
            result.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to save match stats"
            }
        }
    }

    private companion object {
        const val TAG = "MainVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
        const val RIVAL_TURN_DELAY_MS = 550L
    }
}
