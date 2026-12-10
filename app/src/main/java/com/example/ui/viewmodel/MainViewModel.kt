package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BlueLockRepository
import com.example.model.BlueLockCatalog
import com.example.model.CardPack
import com.example.model.PackOpeningResult
import com.example.model.PlayerProfile
import com.example.model.StrikerCard
import kotlinx.coroutines.CancellationException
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

    private val _isClaimingEgo = MutableStateFlow(false)
    val isClaimingEgo: StateFlow<Boolean> = _isClaimingEgo.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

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
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun claimTrainingEgoPoints() {
        if (_isClaimingEgo.value) return
        _isClaimingEgo.value = true
        viewModelScope.launch {
            val result = repository.claimEgoPoints(bonusAmount = 200L)
            _isClaimingEgo.value = false
            result.onSuccess {
                _statusBanner.value = "+200 Ego Points claimed!"
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to claim Ego Points"
            }
        }
    }

    fun openRandomPack() {
        if (_isOpeningPack.value) return
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val cost = BlueLockCatalog.RANDOM_PACK_COST
        if (profile.egoPoints < cost) {
            _statusBanner.value = "Need ${cost - profile.egoPoints} more Ego Points for a Random Pack. Tap Claim +200 EP!"
            return
        }

        _isOpeningPack.value = true
        val openingResult = BlueLockCatalog.openRandomPack(
            alreadyUnlockedIds = profile.unlockedCardIds.toSet()
        )
        viewModelScope.launch {
            val result = repository.openPackAndSave(openingResult = openingResult)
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
        if (profile.egoPoints < pack.cost) {
            _statusBanner.value = "Need ${pack.cost - profile.egoPoints} more Ego Points for ${pack.name}. Tap Claim +200 EP!"
            return
        }

        _isOpeningPack.value = true
        val openingResult = BlueLockCatalog.openPack(
            pack = pack,
            alreadyUnlockedIds = profile.unlockedCardIds.toSet()
        )
        viewModelScope.launch {
            val result = repository.openPackAndSave(openingResult = openingResult)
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

    private companion object {
        const val TAG = "MainVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
