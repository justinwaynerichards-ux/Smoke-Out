package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CollectionCard
import com.example.data.MatchRecord
import com.example.data.OnlineMatchRepository
import com.example.data.OnlineMatchRoom
import com.example.data.SaveSlotProfile
import com.example.data.SavedDeck
import com.example.data.SmokeOffRepository
import com.example.data.UserAccountRoot
import com.example.model.GlassShopListing
import com.example.model.PackSku
import com.example.model.ShopCatalog
import com.example.model.ShopVenue
import com.example.model.SmokeOffCard
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class PackPullSession(
    val sku: PackSku,
    val pulledCards: List<SmokeOffCard>,
    val newlyUnlockedIds: Set<String>
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: SmokeOffRepository,
    val onlineRepository: OnlineMatchRepository,
    val currentUserId: String,
    private val initialDisplayName: String
) : ViewModel() {

    private companion object {
        const val TAG = "MainVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    private val _selectedSlotId = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            repository.ensureAccountAndMigrateLegacyIfNeeded(initialDisplayName)
                .onSuccess { slotId ->
                    if (_selectedSlotId.value == null) {
                        _selectedSlotId.value = slotId
                    }
                }
        }
    }

    val accountRootState: StateFlow<UiState<UserAccountRoot?>> = repository.observeAccountRoot(currentUserId)
        .asUiState("Failed to load account")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val saveSlotsState: StateFlow<UiState<List<SaveSlotProfile>>> = repository.observeSaveSlots(currentUserId)
        .asUiState("Failed to load save files")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    private val activeSlotIdFlow: Flow<String> = combine(_selectedSlotId, accountRootState) { localId, rootState ->
        val remoteId = (rootState as? UiState.Success)?.data?.activeSlotId?.takeIf { it.isNotBlank() }
        localId ?: remoteId
    }.filterNotNull().distinctUntilChanged()

    val activeSaveSlotState: StateFlow<UiState<SaveSlotProfile?>> = activeSlotIdFlow
        .flatMapLatest { slotId -> repository.observeSaveSlot(currentUserId, slotId) }
        .asUiState("Failed to load active save")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val collectionState: StateFlow<UiState<Map<String, Int>>> = activeSlotIdFlow
        .flatMapLatest { slotId ->
            repository.observeCollection(currentUserId, slotId)
                .map { list -> list.associate { it.cardId to it.quantity.toInt() } }
        }
        .asUiState("Failed to load collection")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val decksState: StateFlow<UiState<List<SavedDeck>>> = activeSlotIdFlow
        .flatMapLatest { slotId -> repository.observeDecks(currentUserId, slotId) }
        .asUiState("Failed to load saved decks")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val matchHistoryState: StateFlow<UiState<List<MatchRecord>>> = activeSlotIdFlow
        .flatMapLatest { slotId -> repository.observeMatchHistory(currentUserId, slotId) }
        .asUiState("Failed to load match history")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val myActiveOnlineMatches: StateFlow<List<OnlineMatchRoom>> =
        onlineRepository.observeMyWaitingOrActiveMatches(currentUserId)
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    private val _activeOnlineMatchId = MutableStateFlow<String?>(null)
    val onlineRoomState: StateFlow<OnlineMatchRoom?> = _activeOnlineMatchId
        .flatMapLatest { matchId ->
            if (matchId.isNullOrBlank()) flowOf(null)
            else onlineRepository.observeOnlineMatch(matchId).catch { emit(null) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    private val _isOnlineSearching = MutableStateFlow(false)
    val isOnlineSearching: StateFlow<Boolean> = _isOnlineSearching.asStateFlow()

    private val _packSession = MutableStateFlow<PackPullSession?>(null)
    val packSession: StateFlow<PackPullSession?> = _packSession.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private var lastAutoRefreshMs: Long = 0L

    private fun currentSlotIdOrNull(): String? =
        (activeSaveSlotState.value as? UiState.Success)?.data?.slotId
            ?: _selectedSlotId.value
            ?: (accountRootState.value as? UiState.Success)?.data?.activeSlotId?.takeIf { it.isNotBlank() }

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun clearPackSession() {
        _packSession.value = null
    }

    // === MULTI-SLOT CLOUD SAVES ===

    fun switchSaveSlot(slotId: String) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.switchSaveSlot(slotId)
            _isBusy.value = false
            result.onSuccess {
                _selectedSlotId.value = slotId
                _actionMessage.value = "Loaded save slot!"
            }.onFailure { err ->
                _actionMessage.value = err.message ?: "Failed to switch save slot"
            }
        }
    }

    fun createSaveSlot(slotName: String) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createSaveSlot(slotName)
            _isBusy.value = false
            result.onSuccess { newSlotId ->
                _selectedSlotId.value = newSlotId
                _actionMessage.value = "Created save file \"$slotName\"!"
            }.onFailure { err ->
                _actionMessage.value = err.message ?: "Could not create save file"
            }
        }
    }

    fun renameSaveSlot(slotId: String, newName: String) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.renameSaveSlot(slotId, newName)
            _isBusy.value = false
            result.onSuccess {
                _actionMessage.value = "Renamed save to \"$newName\"."
            }.onFailure { err ->
                _actionMessage.value = err.message ?: "Failed to rename save file"
            }
        }
    }

    fun deleteSaveSlot(slotId: String) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.deleteSaveSlot(slotId)
            _isBusy.value = false
            result.onSuccess { remainingActiveId ->
                _selectedSlotId.value = remainingActiveId
                _actionMessage.value = "Deleted save file."
            }.onFailure { err ->
                _actionMessage.value = err.message ?: "Could not delete save file"
            }
        }
    }

    // === SHOPS & STREET CRED ===

    fun openShopPack(sku: PackSku) {
        if (_isBusy.value) return
        val slot = (activeSaveSlotState.value as? UiState.Success)?.data ?: return
        if (sku.venue == ShopVenue.THE_DEALER && !ShopCatalog.isDealerUnlocked(slot)) {
            _actionMessage.value = "Earn ${ShopCatalog.DEALER_CRED_REQUIRED} Street Cred to unlock The Dealer!"
            return
        }
        val currentCounts = (collectionState.value as? UiState.Success)?.data ?: emptyMap()
        val pulls = ShopCatalog.openPack(sku, currentCounts)
        val newlyUnlocked = pulls.filter { (currentCounts[it.id] ?: 0) == 0 }.map { it.id }.toSet()

        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.openPackAndRecordPulls(
                slotId = slot.slotId,
                packCost = sku.costTokens,
                requiresDealerUnlock = sku.venue == ShopVenue.THE_DEALER,
                pulledCards = pulls,
                currentCounts = currentCounts
            )
            _isBusy.value = false
            result.onSuccess {
                _packSession.value = PackPullSession(sku, pulls, newlyUnlocked)
            }.onFailure { err ->
                _actionMessage.value = err.message ?: "Could not open ${sku.title}"
            }
        }
    }

    fun refreshGlassShopIfExpired(slot: SaveSlotProfile?) {
        if (slot == null || !ShopCatalog.isGlassShopUnlocked(slot) || _isBusy.value) return
        val now = System.currentTimeMillis()
        val last = slot.glassShopRefreshEpochMs
        val expired = last <= 0L || (now - last) >= ShopCatalog.GLASS_SHOP_REFRESH_INTERVAL_MS
        if (!expired || (now - lastAutoRefreshMs) < 4000L) return

        lastAutoRefreshMs = now
        val nextSeed = Random(now).nextLong(1L, 999_999_999L)
        viewModelScope.launch {
            repository.refreshGlassShop(
                slotId = slot.slotId,
                newSeed = nextSeed,
                refreshEpochMs = now,
                feeTokens = 0L
            )
        }
    }

    fun manualRefreshGlassShop() {
        if (_isBusy.value) return
        val slot = (activeSaveSlotState.value as? UiState.Success)?.data ?: return
        val now = System.currentTimeMillis()
        val nextSeed = Random(now).nextLong(1L, 999_999_999L)
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.refreshGlassShop(
                slotId = slot.slotId,
                newSeed = nextSeed,
                refreshEpochMs = now,
                feeTokens = ShopCatalog.GLASS_SHOP_REFRESH_FEE
            )
            _isBusy.value = false
            result.onSuccess {
                _actionMessage.value = "Glassblower stocked fresh Heady shelves!"
            }.onFailure { err ->
                _actionMessage.value = err.message ?: "Could not restock Glass Shop"
            }
        }
    }

    fun purchaseGlassShopPiece(listing: GlassShopListing) {
        if (_isBusy.value || listing.isPurchasedThisCycle) return
        val slotId = currentSlotIdOrNull() ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.purchaseGlassShopPiece(
                slotId = slotId,
                card = listing.card,
                priceTokens = listing.priceTokens,
                currentOwnedQty = listing.ownedCopies
            )
            _isBusy.value = false
            result.onSuccess {
                _actionMessage.value = "Added ${listing.card.name} to your Collection Binder!"
            }.onFailure { err ->
                _actionMessage.value = err.message ?: "Purchase failed"
            }
        }
    }

    fun saveDeck(
        deckId: String?,
        name: String,
        archetypeTag: String,
        cardIds: List<String>,
        onSuccess: () -> Unit
    ) {
        if (_isBusy.value) return
        val slotId = currentSlotIdOrNull() ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.saveDeck(slotId, deckId, name, archetypeTag, cardIds)
            _isBusy.value = false
            result.onSuccess {
                _actionMessage.value = "Saved \"$name\" (50/50 cards)!"
                onSuccess()
            }.onFailure { err ->
                _actionMessage.value = err.message ?: "Failed to save deck"
            }
        }
    }

    fun deleteDeck(deckId: String) {
        val slotId = currentSlotIdOrNull() ?: return
        viewModelScope.launch {
            repository.deleteDeck(slotId, deckId).onFailure { err ->
                _actionMessage.value = err.message ?: "Failed to delete deck"
            }
        }
    }

    fun recordCompletedMatch(
        mode: String,
        aiDifficulty: String,
        player1DeckName: String,
        player2DeckName: String,
        player1Score: Int,
        player2Score: Int,
        winnerLabel: String,
        turnsPlayed: Int,
        didWin: Boolean,
        rewardTokens: Long,
        streetCredEarned: Long,
        deterministicMatchDocId: String? = null
    ) {
        val slotId = currentSlotIdOrNull() ?: return
        viewModelScope.launch {
            repository.recordMatchOutcome(
                slotId = slotId,
                mode = mode,
                aiDifficulty = aiDifficulty,
                player1DeckName = player1DeckName,
                player2DeckName = player2DeckName,
                player1Score = player1Score,
                player2Score = player2Score,
                winnerLabel = winnerLabel,
                turnsPlayed = turnsPlayed,
                didWin = didWin,
                rewardTokens = rewardTokens,
                streetCredEarned = streetCredEarned,
                deterministicMatchDocId = deterministicMatchDocId
            )
        }
    }

    // === ONLINE VS LOBBIES ===

    fun findOrHostQuickMatch(deckName: String, deckCardIds: List<String>) {
        if (_isOnlineSearching.value) return
        val slot = (activeSaveSlotState.value as? UiState.Success)?.data
        val slotId = slot?.slotId ?: currentSlotIdOrNull() ?: "slot_1"
        val displayName = (accountRootState.value as? UiState.Success)?.data?.displayName ?: initialDisplayName
        viewModelScope.launch {
            _isOnlineSearching.value = true
            val result = onlineRepository.findAndJoinPublicMatchOrCreate(
                playerName = displayName,
                slotId = slotId,
                deckName = deckName,
                deckCardIds = deckCardIds,
                playerCred = slot?.streetCred ?: 0L
            )
            _isOnlineSearching.value = false
            result.onSuccess { room ->
                _activeOnlineMatchId.value = room.matchId
            }.onFailure { err ->
                _actionMessage.value = err.message ?: "Quick Match unavailable"
            }
        }
    }

    fun createPrivateRoom(deckName: String, deckCardIds: List<String>, turnTimerSec: Long) {
        if (_isOnlineSearching.value) return
        val slot = (activeSaveSlotState.value as? UiState.Success)?.data
        val slotId = slot?.slotId ?: currentSlotIdOrNull() ?: "slot_1"
        val displayName = (accountRootState.value as? UiState.Success)?.data?.displayName ?: initialDisplayName
        viewModelScope.launch {
            _isOnlineSearching.value = true
            val result = onlineRepository.createPrivateRoom(
                hostName = displayName,
                hostSlotId = slotId,
                hostDeckName = deckName,
                hostDeckCardIds = deckCardIds,
                hostCred = slot?.streetCred ?: 0L,
                turnTimerSec = turnTimerSec
            )
            _isOnlineSearching.value = false
            result.onSuccess { room ->
                _activeOnlineMatchId.value = room.matchId
            }.onFailure { err ->
                _actionMessage.value = err.message ?: "Could not create private room"
            }
        }
    }

    fun joinPrivateRoom(roomCode: String, deckName: String, deckCardIds: List<String>) {
        if (_isOnlineSearching.value) return
        val slot = (activeSaveSlotState.value as? UiState.Success)?.data
        val slotId = slot?.slotId ?: currentSlotIdOrNull() ?: "slot_1"
        val displayName = (accountRootState.value as? UiState.Success)?.data?.displayName ?: initialDisplayName
        viewModelScope.launch {
            _isOnlineSearching.value = true
            val result = onlineRepository.joinPrivateRoomByCode(
                rawCode = roomCode,
                guestName = displayName,
                guestSlotId = slotId,
                guestDeckName = deckName,
                guestDeckCardIds = deckCardIds,
                guestCred = slot?.streetCred ?: 0L
            )
            _isOnlineSearching.value = false
            result.onSuccess { room ->
                _activeOnlineMatchId.value = room.matchId
            }.onFailure { err ->
                _actionMessage.value = err.message ?: "Could not join private room"
            }
        }
    }

    fun cancelOnlineMatchLobby() {
        val room = onlineRoomState.value
        _activeOnlineMatchId.value = null
        if (room != null && room.status == "WAITING") {
            viewModelScope.launch {
                onlineRepository.cancelWaitingRoom(room.matchId, room.roomCode)
            }
        }
    }

    fun resumeOnlineRoom(matchId: String) {
        _activeOnlineMatchId.value = matchId
    }

    fun clearActiveOnlineRoom() {
        _activeOnlineMatchId.value = null
    }

    private fun <T> Flow<T>.asUiState(fallbackMsg: String): Flow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallbackMsg, rootError)
                emit(UiState.Error(rootError.message ?: fallbackMsg))
            }
}
