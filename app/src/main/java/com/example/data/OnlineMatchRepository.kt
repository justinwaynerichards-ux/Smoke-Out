package com.example.data

import android.content.Context
import com.example.R
import com.example.engine.GameMode
import com.example.engine.MatchState
import com.example.engine.MatchStateCodec
import com.example.engine.PlayerSlot
import com.example.engine.SmokeOffEngine
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom
import java.util.UUID

class OnlineMatchRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        private const val CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        private val rng = SecureRandom()
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Google Sign-In required for Online VS.")

    fun observeOnlineMatch(matchId: String): Flow<OnlineMatchRoom?> = flow {
        require(matchId.isNotBlank()) { "matchId cannot be blank" }
        val path = "onlineMatches/$matchId"
        emitAll(
            db.collection("onlineMatches").document(matchId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(
                            OnlineMatchRoom::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    logError(error, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeMyWaitingOrActiveMatches(uid: String): Flow<List<OnlineMatchRoom>> = flow {
        require(uid.isNotBlank()) { "uid cannot be blank" }
        val path = "onlineMatches"
        emitAll(
            db.collection("onlineMatches")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        OnlineMatchRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).filter { it.status == "WAITING" || it.status == "ACTIVE" }
                }
                .catch { error ->
                    logError(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun findAndJoinPublicMatchOrCreate(
        playerName: String,
        slotId: String,
        deckName: String,
        deckCardIds: List<String>,
        playerCred: Long
    ): Result<OnlineMatchRoom> {
        var docPath = "onlineMatches"
        return try {
            val uid = requireUserId()
            require(deckCardIds.size == 50) { "Deck must contain exactly 50 cards." }
            val safeName = playerName.trim().ifBlank { "Player" }.take(50)
            val safeDeck = deckName.trim().ifBlank { "Deck" }.take(40)

            val waitingSnap = db.collection("onlineMatches")
                .whereEqualTo("publicRoom", true)
                .whereEqualTo("status", "WAITING")
                .limit(10)
                .get()
                .await()

            val candidate = waitingSnap.documents.firstOrNull { doc ->
                val hostUid = doc.getString("hostUid")
                val hostIdCount = (doc.get("hostDeckCardIds") as? List<*>)?.size ?: 0
                !hostUid.isNullOrBlank() && hostUid != uid && hostIdCount == 50
            }

            if (candidate != null) {
                docPath = candidate.reference.path
                val joinedRoom = runJoinTransaction(
                    matchId = candidate.id,
                    guestUid = uid,
                    guestName = safeName,
                    guestSlotId = slotId,
                    guestDeckName = safeDeck,
                    guestDeckCardIds = deckCardIds,
                    guestCred = playerCred
                )
                if (joinedRoom != null) {
                    return Result.success(joinedRoom)
                }
            }

            val matchId = "online_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val matchRef = db.collection("onlineMatches").document(matchId)
            docPath = matchRef.path
            val payload = buildWaitingMatchPayload(
                matchId = matchId,
                publicRoom = true,
                roomCode = "",
                turnTimerSec = 60L,
                hostUid = uid,
                hostName = safeName,
                hostSlotId = slotId,
                hostDeckName = safeDeck,
                hostDeckCardIds = deckCardIds,
                hostCred = playerCred
            )
            matchRef.set(payload).await()
            val created = matchRef.get().await().toObject(
                OnlineMatchRoom::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: OnlineMatchRoom(
                matchId = matchId,
                publicRoom = true,
                roomCode = "",
                status = "WAITING",
                turnTimerSec = 60L,
                hostUid = uid,
                hostName = safeName,
                hostSlotId = slotId,
                hostDeckName = safeDeck,
                hostDeckCardIds = deckCardIds,
                hostCred = playerCred,
                participantUids = listOf(uid),
                activeUid = uid
            )
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createPrivateRoom(
        hostName: String,
        hostSlotId: String,
        hostDeckName: String,
        hostDeckCardIds: List<String>,
        hostCred: Long,
        turnTimerSec: Long
    ): Result<OnlineMatchRoom> {
        var docPath = "onlineMatches"
        return try {
            val uid = requireUserId()
            require(hostDeckCardIds.size == 50) { "Deck must contain exactly 50 cards." }
            require(turnTimerSec in listOf(0L, 30L, 45L, 60L, 90L, 120L)) { "Unsupported turn timer." }

            val safeName = hostName.trim().ifBlank { "Host" }.take(50)
            val safeDeck = hostDeckName.trim().ifBlank { "Deck" }.take(40)
            val code = generateUniqueRoomCode()
            val matchId = "online_${UUID.randomUUID().toString().replace("-", "").take(16)}"

            val matchRef = db.collection("onlineMatches").document(matchId)
            val codeRef = db.collection("roomCodes").document(code)
            docPath = matchRef.path

            val matchPayload = buildWaitingMatchPayload(
                matchId = matchId,
                publicRoom = false,
                roomCode = code,
                turnTimerSec = turnTimerSec,
                hostUid = uid,
                hostName = safeName,
                hostSlotId = hostSlotId,
                hostDeckName = safeDeck,
                hostDeckCardIds = hostDeckCardIds,
                hostCred = hostCred
            )
            val codePayload = mapOf(
                "roomCode" to code,
                "matchId" to matchId,
                "hostUid" to uid,
                "status" to "WAITING",
                "turnTimerSec" to turnTimerSec,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(matchRef, matchPayload)
            batch.set(codeRef, codePayload)
            batch.commit().await()

            val created = matchRef.get().await().toObject(
                OnlineMatchRoom::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: OnlineMatchRoom(
                matchId = matchId,
                publicRoom = false,
                roomCode = code,
                status = "WAITING",
                turnTimerSec = turnTimerSec,
                hostUid = uid,
                hostName = safeName,
                hostSlotId = hostSlotId,
                hostDeckName = safeDeck,
                hostDeckCardIds = hostDeckCardIds,
                hostCred = hostCred,
                participantUids = listOf(uid),
                activeUid = uid
            )
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinPrivateRoomByCode(
        rawCode: String,
        guestName: String,
        guestSlotId: String,
        guestDeckName: String,
        guestDeckCardIds: List<String>,
        guestCred: Long
    ): Result<OnlineMatchRoom> {
        val code = rawCode.trim().uppercase()
        var docPath = "roomCodes/$code"
        return try {
            val uid = requireUserId()
            require(Regex("^[A-Z0-9]{6}$").matches(code)) { "Enter a valid 6-character room code." }
            require(guestDeckCardIds.size == 50) { "Deck must contain exactly 50 cards." }

            val codeSnap = db.collection("roomCodes").document(code).get().await()
            require(codeSnap.exists()) { "No private room found for code $code." }
            require(codeSnap.getString("status") == "WAITING") { "That room is no longer accepting players." }
            val matchId = codeSnap.getString("matchId")
                ?: throw IllegalStateException("Room lookup missing matchId.")
            docPath = "onlineMatches/$matchId"

            val joined = runJoinTransaction(
                matchId = matchId,
                guestUid = uid,
                guestName = guestName.trim().ifBlank { "Guest" }.take(50),
                guestSlotId = guestSlotId,
                guestDeckName = guestDeckName.trim().ifBlank { "Deck" }.take(40),
                guestDeckCardIds = guestDeckCardIds,
                guestCred = guestCred,
                roomCodeToMarkJoined = code
            ) ?: throw IllegalStateException("Could not join room $code.")
            Result.success(joined)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun cancelWaitingRoom(matchId: String, roomCode: String): Result<Unit> {
        val docPath = "onlineMatches/$matchId"
        return try {
            requireUserId()
            val matchRef = db.collection("onlineMatches").document(matchId)
            val snap = matchRef.get().await()
            if (!snap.exists() || snap.getString("status") != "WAITING") {
                return Result.success(Unit)
            }
            val batch = db.batch()
            batch.update(
                matchRef,
                mapOf(
                    "status" to "CANCELLED",
                    "finishReason" to "CANCELLED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (roomCode.length == 6) {
                batch.update(
                    db.collection("roomCodes").document(roomCode),
                    mapOf(
                        "status" to "CANCELLED",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun pushOnlineMove(
        matchId: String,
        expectedSeq: Long,
        nextState: MatchState,
        turnChanged: Boolean
    ): Result<Unit> {
        val docPath = "onlineMatches/$matchId"
        return try {
            val uid = requireUserId()
            val matchRef = db.collection("onlineMatches").document(matchId)

            db.runTransaction { tx ->
                val snap = tx.get(matchRef)
                val status = snap.getString("status") ?: ""
                val currentSeq = snap.getLong("actionSeq") ?: -1L
                val hostUid = snap.getString("hostUid") ?: ""
                val guestUid = snap.getString("guestUid") ?: ""
                if (status != "ACTIVE") return@runTransaction
                if (currentSeq != expectedSeq) {
                    throw IllegalStateException("Stale turn sequence (expected $expectedSeq, found $currentSeq)")
                }

                val nextActiveUid = if (nextState.activePlayer == PlayerSlot.PLAYER_1) hostUid else guestUid
                val encodedState = MatchStateCodec.toFirestoreMap(nextState)

                if (nextState.isMatchOver) {
                    val winnerSlotStr = when {
                        nextState.isTie || nextState.winner == null -> "TIE"
                        else -> nextState.winner.name
                    }
                    val winnerUidStr = when (winnerSlotStr) {
                        "PLAYER_1" -> hostUid
                        "PLAYER_2" -> guestUid
                        else -> ""
                    }
                    tx.update(
                        matchRef,
                        mapOf(
                            "status" to "FINISHED",
                            "activeUid" to nextActiveUid,
                            "actionSeq" to (expectedSeq + 1L),
                            "turnNumber" to nextState.turnNumber.toLong().coerceIn(1L, 500L),
                            "player1Score" to nextState.player1.score.toLong().coerceIn(0L, 9999L),
                            "player2Score" to nextState.player2.score.toLong().coerceIn(0L, 9999L),
                            "winnerSlot" to winnerSlotStr,
                            "winnerUid" to winnerUidStr,
                            "finishReason" to (nextState.finishReason ?: "STASH_COMPLETE").take(32),
                            "matchState" to encodedState,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    val updates = mutableMapOf<String, Any>(
                        "activeUid" to nextActiveUid,
                        "actionSeq" to (expectedSeq + 1L),
                        "turnNumber" to nextState.turnNumber.toLong().coerceIn(1L, 500L),
                        "player1Score" to nextState.player1.score.toLong().coerceIn(0L, 9999L),
                        "player2Score" to nextState.player2.score.toLong().coerceIn(0L, 9999L),
                        "matchState" to encodedState,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (turnChanged) {
                        updates["turnStartedAt"] = FieldValue.serverTimestamp()
                    }
                    if (uid == hostUid) {
                        updates["hostHeartbeatAt"] = FieldValue.serverTimestamp()
                    } else if (uid == guestUid) {
                        updates["guestHeartbeatAt"] = FieldValue.serverTimestamp()
                    }
                    tx.update(matchRef, updates)
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendHeartbeat(matchId: String, isHost: Boolean): Result<Unit> {
        val docPath = "onlineMatches/$matchId"
        return try {
            requireUserId()
            val key = if (isHost) "hostHeartbeatAt" else "guestHeartbeatAt"
            db.collection("onlineMatches").document(matchId)
                .update(
                    mapOf(
                        key to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun forfeitOnlineMatch(
        matchId: String,
        forfeitingSlot: PlayerSlot,
        reason: String
    ): Result<Unit> {
        val docPath = "onlineMatches/$matchId"
        return try {
            requireUserId()
            val matchRef = db.collection("onlineMatches").document(matchId)
            db.runTransaction { tx ->
                val snap = tx.get(matchRef)
                if (!snap.exists() || snap.getString("status") != "ACTIVE") return@runTransaction

                val hostUid = snap.getString("hostUid") ?: ""
                val guestUid = snap.getString("guestUid") ?: ""
                val currentSeq = snap.getLong("actionSeq") ?: 0L
                @Suppress("UNCHECKED_CAST")
                val rawState = snap.get("matchState") as? Map<String, Any?> ?: return@runTransaction
                val decoded = MatchStateCodec.fromFirestoreMap(rawState) ?: return@runTransaction
                val finishedState = SmokeOffEngine.resolveForfeit(decoded, forfeitingSlot, reason)
                val winnerSlot = finishedState.winner ?: finishedState.opponentOf(forfeitingSlot)
                val winnerUid = if (winnerSlot == PlayerSlot.PLAYER_1) hostUid else guestUid
                val activeUid = if (finishedState.activePlayer == PlayerSlot.PLAYER_1) hostUid else guestUid

                tx.update(
                    matchRef,
                    mapOf(
                        "status" to "FINISHED",
                        "activeUid" to activeUid,
                        "actionSeq" to (currentSeq + 1L),
                        "turnNumber" to finishedState.turnNumber.toLong().coerceIn(1L, 500L),
                        "player1Score" to finishedState.player1.score.toLong().coerceIn(0L, 9999L),
                        "player2Score" to finishedState.player2.score.toLong().coerceIn(0L, 9999L),
                        "winnerSlot" to winnerSlot.name,
                        "winnerUid" to winnerUid,
                        "finishReason" to reason.take(32),
                        "matchState" to MatchStateCodec.toFirestoreMap(finishedState),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun runJoinTransaction(
        matchId: String,
        guestUid: String,
        guestName: String,
        guestSlotId: String,
        guestDeckName: String,
        guestDeckCardIds: List<String>,
        guestCred: Long,
        roomCodeToMarkJoined: String? = null
    ): OnlineMatchRoom? {
        val matchRef = db.collection("onlineMatches").document(matchId)
        val codeRef = roomCodeToMarkJoined?.let { db.collection("roomCodes").document(it) }

        return db.runTransaction { tx ->
            val snap = tx.get(matchRef)
            if (!snap.exists() || snap.getString("status") != "WAITING") return@runTransaction null
            val hostUid = snap.getString("hostUid") ?: return@runTransaction null
            if (hostUid == guestUid) throw IllegalStateException("You cannot join your own room.")

            if (codeRef != null) {
                val codeSnap = tx.get(codeRef)
                if (!codeSnap.exists() || codeSnap.getString("status") != "WAITING") {
                    return@runTransaction null
                }
            }

            val hostName = snap.getString("hostName") ?: "Player 1"
            val hostDeckName = snap.getString("hostDeckName") ?: "Host Deck"
            @Suppress("UNCHECKED_CAST")
            val hostDeckIds = (snap.get("hostDeckCardIds") as? List<*>)
                ?.filterIsInstance<String>()
                ?: emptyList()
            if (hostDeckIds.size != 50) return@runTransaction null

            val initialMatch = SmokeOffEngine.createMatch(
                mode = GameMode.ONLINE_VS,
                player1Name = hostName,
                player1DeckName = hostDeckName,
                player1CardIds = hostDeckIds,
                player2Name = guestName,
                player2DeckName = guestDeckName,
                player2CardIds = guestDeckCardIds,
                firstPlayer = PlayerSlot.PLAYER_1
            )
            val seq = (snap.getLong("actionSeq") ?: 0L) + 1L

            tx.update(
                matchRef,
                mapOf(
                    "guestUid" to guestUid,
                    "guestName" to guestName,
                    "guestSlotId" to guestSlotId,
                    "guestDeckName" to guestDeckName,
                    "guestCred" to guestCred.coerceIn(0L, 1_000_000L),
                    "participantUids" to listOf(hostUid, guestUid),
                    "status" to "ACTIVE",
                    "activeUid" to hostUid,
                    "actionSeq" to seq,
                    "turnNumber" to 1L,
                    "matchState" to MatchStateCodec.toFirestoreMap(initialMatch),
                    "turnStartedAt" to FieldValue.serverTimestamp(),
                    "guestHeartbeatAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (codeRef != null) {
                tx.update(
                    codeRef,
                    mapOf(
                        "status" to "JOINED",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            matchId
        }.await()?.let { id ->
            db.collection("onlineMatches").document(id).get().await().toObject(
                OnlineMatchRoom::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
        }
    }

    private fun buildWaitingMatchPayload(
        matchId: String,
        publicRoom: Boolean,
        roomCode: String,
        turnTimerSec: Long,
        hostUid: String,
        hostName: String,
        hostSlotId: String,
        hostDeckName: String,
        hostDeckCardIds: List<String>,
        hostCred: Long
    ): Map<String, Any> = mapOf(
        "matchId" to matchId,
        "publicRoom" to publicRoom,
        "roomCode" to roomCode,
        "status" to "WAITING",
        "turnTimerSec" to turnTimerSec,
        "hostUid" to hostUid,
        "hostName" to hostName,
        "hostSlotId" to hostSlotId,
        "hostDeckName" to hostDeckName,
        "hostDeckCardIds" to hostDeckCardIds,
        "hostCred" to hostCred.coerceIn(0L, 1_000_000L),
        "guestUid" to "",
        "guestName" to "",
        "guestSlotId" to "",
        "guestDeckName" to "",
        "guestCred" to 0L,
        "participantUids" to listOf(hostUid),
        "activeUid" to hostUid,
        "actionSeq" to 0L,
        "turnNumber" to 1L,
        "player1Score" to 0L,
        "player2Score" to 0L,
        "winnerSlot" to "",
        "winnerUid" to "",
        "finishReason" to "",
        "matchState" to emptyMap<String, Any>(),
        "hostHeartbeatAt" to FieldValue.serverTimestamp(),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private suspend fun generateUniqueRoomCode(): String {
        repeat(6) {
            val code = buildString(6) {
                repeat(6) { append(CODE_CHARS[rng.nextInt(CODE_CHARS.length)]) }
            }
            val existing = db.collection("roomCodes").document(code).get().await()
            if (!existing.exists()) return code
        }
        return buildString(6) {
            repeat(6) { append(CODE_CHARS[rng.nextInt(CODE_CHARS.length)]) }
        }
    }

    private fun logError(error: Throwable, op: OperationType, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser != null) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }
}
