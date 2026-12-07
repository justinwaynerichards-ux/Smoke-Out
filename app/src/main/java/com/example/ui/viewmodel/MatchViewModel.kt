package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.OnlineMatchRepository
import com.example.data.OnlineMatchRoom
import com.example.engine.AiBotEngine
import com.example.engine.AiDifficulty
import com.example.engine.GameMode
import com.example.engine.MatchState
import com.example.engine.MatchStateCodec
import com.example.engine.PlayerSlot
import com.example.engine.SmokeOffEngine
import com.example.model.DeckPile
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MatchViewModel : ViewModel() {

    private val _matchState = MutableStateFlow<MatchState?>(null)
    val matchState: StateFlow<MatchState?> = _matchState.asStateFlow()

    private val _isOnlineMatch = MutableStateFlow(false)
    val isOnlineMatch: StateFlow<Boolean> = _isOnlineMatch.asStateFlow()

    private val _localPlayerSlot = MutableStateFlow(PlayerSlot.PLAYER_1)
    val localPlayerSlot: StateFlow<PlayerSlot> = _localPlayerSlot.asStateFlow()

    private val _onlineRoom = MutableStateFlow<OnlineMatchRoom?>(null)
    val onlineRoom: StateFlow<OnlineMatchRoom?> = _onlineRoom.asStateFlow()

    private val _turnSecondsRemaining = MutableStateFlow<Int?>(null)
    val turnSecondsRemaining: StateFlow<Int?> = _turnSecondsRemaining.asStateFlow()

    private val _opponentDisconnectGraceSec = MutableStateFlow<Int?>(null)
    val opponentDisconnectGraceSec: StateFlow<Int?> = _opponentDisconnectGraceSec.asStateFlow()

    private val _onlineSyncBusy = MutableStateFlow(false)
    val onlineSyncBusy: StateFlow<Boolean> = _onlineSyncBusy.asStateFlow()

    private var botJob: Job? = null
    private var onlineCollectJob: Job? = null
    private var onlineTickerJob: Job? = null
    private var activeOnlineRepo: OnlineMatchRepository? = null
    private var attachedMatchId: String? = null
    private var attachedOutcomeMatchId: String? = null
    private var outcomeRecorded = false

    private var lastSyncedSeq: Long = -1L
    private var lastAutoSkipSeq: Long = -1L
    private var lastAutoForfeitSeq: Long = -1L
    private var lastOppHeartbeatEpoch: Long = -1L
    private var lastOppActivityLocalMs: Long = 0L
    private var lastTurnAnchorLocalMs: Long = 0L
    private var lastActiveUid: String = ""

    fun startMatch(
        mode: GameMode,
        player1Name: String,
        player1DeckName: String,
        player1CardIds: List<String>,
        player2Name: String,
        player2DeckName: String,
        player2CardIds: List<String>,
        firstPlayer: PlayerSlot,
        aiDifficulty: AiDifficulty = AiDifficulty.BALANCED
    ) {
        cancelOnlineJobs()
        botJob?.cancel()
        outcomeRecorded = false
        _isOnlineMatch.value = false
        _localPlayerSlot.value = PlayerSlot.PLAYER_1
        _onlineRoom.value = null
        _turnSecondsRemaining.value = null
        _opponentDisconnectGraceSec.value = null

        val initial = SmokeOffEngine.createMatch(
            mode = mode,
            player1Name = player1Name,
            player1DeckName = player1DeckName,
            player1CardIds = player1CardIds,
            player2Name = player2Name,
            player2DeckName = player2DeckName,
            player2CardIds = player2CardIds,
            firstPlayer = firstPlayer,
            aiDifficulty = aiDifficulty
        )
        _matchState.value = initial
        maybeRunAiBotTurn()
    }

    fun attachOnlineSession(
        matchId: String,
        roomFlow: Flow<OnlineMatchRoom?>,
        localUid: String,
        onlineRepository: OnlineMatchRepository
    ) {
        if (attachedMatchId == matchId && onlineCollectJob?.isActive == true) return
        cancelOnlineJobs()
        botJob?.cancel()

        attachedMatchId = matchId
        activeOnlineRepo = onlineRepository
        _isOnlineMatch.value = true
        if (attachedOutcomeMatchId != matchId) {
            attachedOutcomeMatchId = matchId
            outcomeRecorded = false
        }

        lastSyncedSeq = -1L
        lastAutoSkipSeq = -1L
        lastAutoForfeitSeq = -1L
        lastOppHeartbeatEpoch = -1L
        lastOppActivityLocalMs = System.currentTimeMillis()
        lastTurnAnchorLocalMs = System.currentTimeMillis()
        lastActiveUid = ""

        onlineCollectJob = viewModelScope.launch {
            roomFlow.collect { room ->
                if (room == null || room.matchId != matchId) return@collect
                _onlineRoom.value = room

                val mySlot = if (room.hostUid == localUid) PlayerSlot.PLAYER_1 else PlayerSlot.PLAYER_2
                _localPlayerSlot.value = mySlot

                val oppHb = if (mySlot == PlayerSlot.PLAYER_1) {
                    room.guestHeartbeatAt?.toDate()?.time ?: 0L
                } else {
                    room.hostHeartbeatAt?.toDate()?.time ?: 0L
                }
                if (oppHb > 0L && oppHb != lastOppHeartbeatEpoch) {
                    lastOppHeartbeatEpoch = oppHb
                    lastOppActivityLocalMs = System.currentTimeMillis()
                }
                if (room.actionSeq != lastSyncedSeq) {
                    lastOppActivityLocalMs = System.currentTimeMillis()
                }
                if (room.activeUid != lastActiveUid) {
                    lastActiveUid = room.activeUid
                    lastTurnAnchorLocalMs = room.turnStartedAt?.toDate()?.time ?: System.currentTimeMillis()
                }

                if ((room.status == "ACTIVE" || room.status == "FINISHED") && room.matchState.isNotEmpty()) {
                    if (room.actionSeq >= lastSyncedSeq) {
                        val decoded = MatchStateCodec.fromFirestoreMap(room.matchState)
                        if (decoded != null) {
                            lastSyncedSeq = room.actionSeq
                            _matchState.value = decoded
                        }
                    }
                }
            }
        }

        onlineTickerJob = viewModelScope.launch {
            var heartbeatTicks = 10 // Send initial heartbeat shortly after join
            while (true) {
                delay(1000L)
                val room = _onlineRoom.value ?: continue
                val current = _matchState.value ?: continue
                if (room.status != "ACTIVE" || current.isMatchOver) {
                    _turnSecondsRemaining.value = null
                    _opponentDisconnectGraceSec.value = null
                    continue
                }

                val mySlot = _localPlayerSlot.value
                val isHost = mySlot == PlayerSlot.PLAYER_1

                heartbeatTicks++
                if (heartbeatTicks >= 12) {
                    heartbeatTicks = 0
                    launch { onlineRepository.sendHeartbeat(room.matchId, isHost = isHost) }
                }

                // Turn Timer Countdown
                val timerSec = room.turnTimerSec.toInt()
                if (timerSec > 0) {
                    val startMs = room.turnStartedAt?.toDate()?.time ?: lastTurnAnchorLocalMs
                    val elapsedSec = ((System.currentTimeMillis() - startMs) / 1000L).coerceAtLeast(0L).toInt()
                    val remaining = (timerSec - elapsedSec).coerceAtLeast(0)
                    _turnSecondsRemaining.value = remaining

                    val shouldAutoSkipMine = remaining == 0 && current.activePlayer == mySlot
                    val shouldAutoSkipStaleOpp = elapsedSec >= (timerSec + 3) && current.activePlayer != mySlot
                    if ((shouldAutoSkipMine || shouldAutoSkipStaleOpp) &&
                        !_onlineSyncBusy.value &&
                        lastAutoSkipSeq != room.actionSeq
                    ) {
                        lastAutoSkipSeq = room.actionSeq
                        val skipped = SmokeOffEngine.skipExpiredTurn(current)
                        pushOnlineTransition(room, current, skipped)
                    }
                } else {
                    _turnSecondsRemaining.value = null
                }

                // Opponent Disconnect Grace Countdown (15s stale -> 45s grace -> Auto-Forfeit Win)
                val oppStaleSec = ((System.currentTimeMillis() - lastOppActivityLocalMs) / 1000L).toInt()
                if (oppStaleSec >= 15) {
                    val graceRemaining = (45 - (oppStaleSec - 15)).coerceAtLeast(0)
                    _opponentDisconnectGraceSec.value = graceRemaining
                    if (graceRemaining == 0 && lastAutoForfeitSeq != room.actionSeq) {
                        lastAutoForfeitSeq = room.actionSeq
                        val oppSlot = current.opponentOf(mySlot)
                        launch {
                            onlineRepository.forfeitOnlineMatch(
                                matchId = room.matchId,
                                forfeitingSlot = oppSlot,
                                reason = "DISCONNECT_FORFEIT"
                            )
                        }
                    }
                } else {
                    _opponentDisconnectGraceSec.value = null
                }
            }
        }
    }

    fun confirmPassHandoff() {
        val current = _matchState.value ?: return
        _matchState.value = SmokeOffEngine.confirmPassHandoff(current)
    }

    fun drawCard(pile: DeckPile) = applyAction { SmokeOffEngine.drawCard(it, pile) }

    fun mulliganHand() = applyAction { SmokeOffEngine.mulliganHand(it) }

    fun playStashCard(handIndex: Int) = applyAction { SmokeOffEngine.playStashCard(it, handIndex) }

    fun playSeshCard(
        handIndex: Int,
        lightTarget: String? = null,
        breakGlassTarget: String? = null
    ) = applyAction { SmokeOffEngine.playSeshCard(it, handIndex, lightTarget, breakGlassTarget) }

    fun packBowl() = applyAction { SmokeOffEngine.packBowl(it) }

    fun loadFlowerOntoPaper() = applyAction { SmokeOffEngine.loadFlowerOntoPaper(it) }

    fun loadDabIntoBanger() = applyAction { SmokeOffEngine.loadDabIntoBanger(it) }

    fun igniteTorch() = applyAction { SmokeOffEngine.igniteTorchFromBoard(it) }

    fun triggerEmergencySpark(targetPipeline: String? = null) =
        applyAction { SmokeOffEngine.triggerEmergencySpark(it, targetPipeline) }

    fun cycleSeshCard(handIndex: Int) =
        applyAction { SmokeOffEngine.cycleSeshCard(it, handIndex) }

    fun takeJointHit() = applyAction { SmokeOffEngine.takeJointHit(it) }

    fun takeDabHit() = applyAction { SmokeOffEngine.takeDabHit(it) }

    fun endTurn() {
        val current = _matchState.value ?: return
        if (_isOnlineMatch.value) {
            if (current.activePlayer != _localPlayerSlot.value || _onlineSyncBusy.value) return
            val next = SmokeOffEngine.endTurn(current)
            val room = _onlineRoom.value ?: return
            pushOnlineTransition(room, current, next)
        } else {
            if (current.activeBoard.isAiBot) return
            _matchState.value = SmokeOffEngine.endTurn(current)
            maybeRunAiBotTurn()
        }
    }

    fun forfeitCurrentMatch() {
        val current = _matchState.value ?: return
        if (current.isMatchOver) return
        if (_isOnlineMatch.value) {
            val room = _onlineRoom.value ?: return
            val repo = activeOnlineRepo ?: return
            val mySlot = _localPlayerSlot.value
            viewModelScope.launch {
                _onlineSyncBusy.value = true
                repo.forfeitOnlineMatch(room.matchId, mySlot, "FORFEIT")
                _onlineSyncBusy.value = false
            }
        } else {
            val forfeiting = if (current.mode == GameMode.AI_BOT) PlayerSlot.PLAYER_1 else current.activePlayer
            _matchState.value = SmokeOffEngine.resolveForfeit(current, forfeiting, "FORFEIT")
        }
    }

    fun markOutcomeRecorded(): Boolean {
        if (outcomeRecorded) return false
        outcomeRecorded = true
        return true
    }

    fun clearMatch() {
        cancelOnlineJobs()
        botJob?.cancel()
        _matchState.value = null
        _isOnlineMatch.value = false
        _onlineRoom.value = null
        _turnSecondsRemaining.value = null
        _opponentDisconnectGraceSec.value = null
    }

    private fun applyAction(transform: (MatchState) -> MatchState) {
        val current = _matchState.value ?: return
        if (current.isMatchOver) return

        if (_isOnlineMatch.value) {
            if (current.activePlayer != _localPlayerSlot.value || _onlineSyncBusy.value) return
            val next = transform(current)
            if (next == current) return
            val room = _onlineRoom.value ?: return
            pushOnlineTransition(room, current, next)
        } else {
            if (current.activeBoard.isAiBot) return
            val next = transform(current)
            _matchState.value = next
            if (next.activeBoard.isAiBot && !next.isMatchOver) {
                maybeRunAiBotTurn()
            }
        }
    }

    private fun pushOnlineTransition(
        room: OnlineMatchRoom,
        previousState: MatchState,
        nextState: MatchState
    ) {
        val repo = activeOnlineRepo ?: return
        val expectedSeq = maxOf(room.actionSeq, lastSyncedSeq)
        val turnChanged = previousState.activePlayer != nextState.activePlayer ||
            previousState.turnNumber != nextState.turnNumber
        lastSyncedSeq = expectedSeq + 1L
        _matchState.value = nextState

        viewModelScope.launch {
            _onlineSyncBusy.value = true
            val result = repo.pushOnlineMove(
                matchId = room.matchId,
                expectedSeq = expectedSeq,
                nextState = nextState,
                turnChanged = turnChanged
            )
            _onlineSyncBusy.value = false
            if (result.isFailure) {
                lastSyncedSeq = room.actionSeq
            }
        }
    }

    private fun maybeRunAiBotTurn() {
        val current = _matchState.value ?: return
        if (current.isMatchOver || !current.activeBoard.isAiBot) return

        botJob?.cancel()
        botJob = viewModelScope.launch {
            var safetyCounter = 0
            while (safetyCounter < 24) {
                safetyCounter++
                val latestDelay = (_matchState.value?.aiDifficulty ?: AiDifficulty.BALANCED).stepDelayMs
                delay(latestDelay)
                val latest = _matchState.value ?: break
                if (latest.isMatchOver || !latest.activeBoard.isAiBot) break
                val next = AiBotEngine.takeNextBotStep(latest)
                _matchState.value = next
                if (!next.activeBoard.isAiBot || next.isMatchOver) break
            }
        }
    }

    private fun cancelOnlineJobs() {
        onlineCollectJob?.cancel()
        onlineTickerJob?.cancel()
        onlineCollectJob = null
        onlineTickerJob = null
        attachedMatchId = null
        activeOnlineRepo = null
    }

    override fun onCleared() {
        super.onCleared()
        cancelOnlineJobs()
        botJob?.cancel()
    }
}
