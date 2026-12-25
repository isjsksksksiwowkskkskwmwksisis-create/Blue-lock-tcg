package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.OnlineRepository
import com.example.data.remote.unwrapFirestoreRootError
import com.example.model.OnlineMatch
import com.example.model.OnlineMatchStatus
import com.example.model.OnlineProfile
import com.example.model.PlayerProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class OnlineViewModel(
    val userId: String,
    private val repository: OnlineRepository
) : ViewModel() {

    private val _activeMatchId = MutableStateFlow<String?>(null)
    val activeMatchId: StateFlow<String?> = _activeMatchId.asStateFlow()

    private val _energyBufferedForTurn = MutableStateFlow<Long?>(null)
    val energyBufferedForTurn: StateFlow<Long?> = _energyBufferedForTurn.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _onlineMessage = MutableStateFlow<String?>(null)
    val onlineMessage: StateFlow<String?> = _onlineMessage.asStateFlow()

    private val recordedOutcomeMatchIds = mutableSetOf<String>()

    val myProfileState: StateFlow<UiState<OnlineProfile?>> = repository.observeMyProfile()
        .map<OnlineProfile?, UiState<OnlineProfile?>> { UiState.Success(it) }
        .catch { error ->
            val (firestoreError, root) = unwrapFirestoreRootError(error)
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error(root.message ?: "Failed to load online profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val leaderboardState: StateFlow<UiState<List<OnlineProfile>>> = repository.observeLeaderboard()
        .map<List<OnlineProfile>, UiState<List<OnlineProfile>>> { UiState.Success(it) }
        .catch { error ->
            val (firestoreError, root) = unwrapFirestoreRootError(error)
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error(root.message ?: "Failed to load leaderboard"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val openMatchesState: StateFlow<UiState<List<OnlineMatch>>> = repository.observeOpenMatches()
        .map<List<OnlineMatch>, UiState<List<OnlineMatch>>> { UiState.Success(it) }
        .catch { error ->
            val (firestoreError, root) = unwrapFirestoreRootError(error)
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error(root.message ?: "Failed to load lobbies"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val myMatchesState: StateFlow<UiState<List<OnlineMatch>>> = repository.observeMyMatches()
        .map<List<OnlineMatch>, UiState<List<OnlineMatch>>> { UiState.Success(it) }
        .catch { error ->
            val (firestoreError, root) = unwrapFirestoreRootError(error)
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error(root.message ?: "Failed to load your matches"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val activeMatchState: StateFlow<UiState<OnlineMatch?>> = _activeMatchId
        .flatMapLatest { matchId ->
            if (matchId.isNullOrBlank()) {
                flowOf(UiState.Success(null))
            } else {
                repository.observeMatch(matchId)
                    .map<OnlineMatch?, UiState<OnlineMatch?>> { match ->
                        if (match != null &&
                            match.parsedStatus == OnlineMatchStatus.FINISHED &&
                            match.winnerUid != null &&
                            recordedOutcomeMatchIds.add(match.id)
                        ) {
                            val didWin = match.winnerUid == userId
                            val myGoals = match.myPoints(userId)
                            viewModelScope.launch {
                                repository.recordMatchOutcome(won = didWin, goalsScored = myGoals)
                            }
                        }
                        UiState.Success(match)
                    }
                    .catch { error ->
                        val (firestoreError, root) = unwrapFirestoreRootError(error)
                        if (firestoreError == null && error is CancellationException) throw error
                        emit(UiState.Error(root.message ?: "Failed to sync match"))
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Success(null)
        )

    fun syncProfile(localProfile: PlayerProfile) {
        viewModelScope.launch {
            val result = repository.syncMyProfile(
                localProfile = localProfile,
                displayName = repository.currentDisplayName()
            )
            result.onFailure { err ->
                _onlineMessage.value = err.localizedMessage ?: "Failed to sync online profile"
            }
        }
    }

    fun clearMessage() {
        _onlineMessage.value = null
    }

    fun openMatch(matchId: String) {
        _energyBufferedForTurn.value = null
        _activeMatchId.value = matchId
    }

    fun closeMatch() {
        _energyBufferedForTurn.value = null
        _activeMatchId.value = null
    }

    fun bufferEnergyForTurn(turnNumber: Long) {
        _energyBufferedForTurn.value = turnNumber
    }

    fun createMatch(localProfile: PlayerProfile) {
        if (_isBusy.value) return
        _isBusy.value = true
        viewModelScope.launch {
            // Ensure profile exists before joining leaderboard
            repository.syncMyProfile(localProfile, repository.currentDisplayName())
            val result = repository.createMatch(
                hostName = repository.currentDisplayName(),
                deckCardIds = localProfile.activeDeckIds
            )
            _isBusy.value = false
            result.onSuccess { matchId ->
                _activeMatchId.value = matchId
                _onlineMessage.value = "Arena created! Waiting for an Egoist challenger..."
            }.onFailure { err ->
                _onlineMessage.value = err.localizedMessage ?: "Failed to create lobby"
            }
        }
    }

    fun joinMatch(match: OnlineMatch, localProfile: PlayerProfile) {
        if (_isBusy.value) return
        _isBusy.value = true
        viewModelScope.launch {
            repository.syncMyProfile(localProfile, repository.currentDisplayName())
            val result = repository.joinMatch(
                match = match,
                guestName = repository.currentDisplayName(),
                guestDeckCardIds = localProfile.activeDeckIds
            )
            _isBusy.value = false
            result.onSuccess {
                _activeMatchId.value = match.id
            }.onFailure { err ->
                _onlineMessage.value = err.localizedMessage ?: "Could not join match"
            }
        }
    }

    fun playTurn(match: OnlineMatch, attackIndex: Int?) {
        if (_isBusy.value) return
        val attachEnergy = _energyBufferedForTurn.value == match.turnNumber || attackIndex == null
        _isBusy.value = true
        viewModelScope.launch {
            val result = repository.submitTurnAction(
                match = match,
                attackIndex = attackIndex,
                attachEnergyThisTurn = attachEnergy
            )
            _isBusy.value = false
            result.onSuccess {
                _energyBufferedForTurn.value = null
            }.onFailure { err ->
                _onlineMessage.value = err.localizedMessage ?: "Move rejected"
            }
        }
    }

    fun forfeitOrCancel(match: OnlineMatch) {
        if (_isBusy.value) return
        _isBusy.value = true
        viewModelScope.launch {
            val result = if (match.parsedStatus == OnlineMatchStatus.WAITING && match.isHost(userId)) {
                repository.deleteWaitingMatch(match.id)
            } else {
                repository.forfeitOrCancelMatch(match)
            }
            _isBusy.value = false
            result.onSuccess {
                _activeMatchId.value = null
                _onlineMessage.value = if (match.parsedStatus == OnlineMatchStatus.WAITING) {
                    "Lobby cancelled."
                } else {
                    "Match forfeited."
                }
            }.onFailure { err ->
                _onlineMessage.value = err.localizedMessage ?: "Could not leave match"
            }
        }
    }

    fun currentDisplayName(): String = repository.currentDisplayName()

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
