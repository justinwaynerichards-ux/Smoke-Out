package com.example.data

import android.content.Context
import com.example.R
import com.example.model.CardCatalog
import com.example.model.SeshCard
import com.example.model.ShopCatalog
import com.example.model.SmokeOffCard
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class SmokeOffRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun slotRef(uid: String, slotId: String) =
        db.collection("users").document(uid).collection("saves").document(slotId)

    fun observeAccountRoot(userId: String): Flow<UserAccountRoot?> = flow {
        require(userId.isNotBlank()) { "userId cannot be blank" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserAccountRoot::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeSaveSlots(userId: String): Flow<List<SaveSlotProfile>> = flow {
        require(userId.isNotBlank()) { "userId cannot be blank" }
        val path = "users/$userId/saves"
        emitAll(
            db.collection("users").document(userId).collection("saves")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SaveSlotProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeSaveSlot(userId: String, slotId: String): Flow<SaveSlotProfile?> = flow {
        require(userId.isNotBlank() && slotId.isNotBlank()) { "userId and slotId cannot be blank" }
        val path = "users/$userId/saves/$slotId"
        emitAll(
            slotRef(userId, slotId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            SaveSlotProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeCollection(userId: String, slotId: String): Flow<List<CollectionCard>> = flow {
        require(userId.isNotBlank() && slotId.isNotBlank()) { "userId and slotId cannot be blank" }
        val path = "users/$userId/saves/$slotId/collection"
        emitAll(
            slotRef(userId, slotId).collection("collection")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CollectionCard::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeDecks(userId: String, slotId: String): Flow<List<SavedDeck>> = flow {
        require(userId.isNotBlank() && slotId.isNotBlank()) { "userId and slotId cannot be blank" }
        val path = "users/$userId/saves/$slotId/decks"
        emitAll(
            slotRef(userId, slotId).collection("decks")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedDeck::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeMatchHistory(userId: String, slotId: String): Flow<List<MatchRecord>> = flow {
        require(userId.isNotBlank() && slotId.isNotBlank()) { "userId and slotId cannot be blank" }
        val path = "users/$userId/saves/$slotId/matches"
        emitAll(
            slotRef(userId, slotId).collection("matches")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(25)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MatchRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logIfActiveUser(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun ensureAccountAndMigrateLegacyIfNeeded(displayName: String): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val activeSlot = CloudSaveMigration.ensureAccountAndMigrateLegacyIfNeeded(
                db = db,
                uid = uid,
                displayName = displayName
            )
            Result.success(activeSlot)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createSaveSlot(slotName: String): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves"
        return try {
            val uid = requireUserId()
            val cleanName = slotName.trim().take(30)
            require(cleanName.isNotEmpty()) { "Save file name cannot be empty." }

            val userRef = db.collection("users").document(uid)
            val existingSlots = userRef.collection("saves").get().await()
            require(existingSlots.size() < SaveSlotProfile.MAX_SAVE_SLOTS) {
                "Maximum of ${SaveSlotProfile.MAX_SAVE_SLOTS} Cloud Save slots reached. Delete one first."
            }

            val newSlotId = "slot_${UUID.randomUUID().toString().replace("-", "").take(10)}"
            val newSlotRef = slotRef(uid, newSlotId)
            docPath = newSlotRef.path
            val nowMs = System.currentTimeMillis()

            val batch = db.batch()
            batch.set(newSlotRef, CloudSaveMigration.newSaveSlotMap(uid, newSlotId, cleanName, nowMs))
            CloudSaveMigration.seedStarterCollection(batch, newSlotRef, uid)
            batch.update(
                userRef,
                mapOf(
                    "activeSlotId" to newSlotId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(newSlotId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun switchSaveSlot(slotId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            require(slotId.isNotBlank()) { "slotId cannot be blank" }
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            val targetSnap = slotRef(uid, slotId).get().await()
            require(targetSnap.exists()) { "Selected save slot does not exist." }
            userRef.update(
                mapOf(
                    "activeSlotId" to slotId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun renameSaveSlot(slotId: String, newName: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$slotId"
        return try {
            val uid = requireUserId()
            val cleanName = newName.trim().take(30)
            require(cleanName.isNotEmpty()) { "Save file name cannot be empty." }
            val targetRef = slotRef(uid, slotId)
            docPath = targetRef.path
            targetRef.update(
                mapOf(
                    "slotName" to cleanName,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSaveSlot(slotId: String): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$slotId"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val allSlots = userRef.collection("saves").orderBy("createdAt", Query.Direction.ASCENDING).get().await()
            require(allSlots.size() > 1) { "You must keep at least 1 active Save File." }
            val fallbackSlotId = allSlots.documents.firstOrNull { it.id != slotId }?.id
                ?: throw IllegalStateException("No remaining save slot available.")

            val targetRef = slotRef(uid, slotId)
            docPath = targetRef.path

            val rootSnap = userRef.get().await()
            if (rootSnap.getString("activeSlotId") == slotId) {
                userRef.update(
                    mapOf(
                        "activeSlotId" to fallbackSlotId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            deleteSubcollectionInBatches(targetRef.collection("collection"))
            deleteSubcollectionInBatches(targetRef.collection("decks"))
            deleteSubcollectionInBatches(targetRef.collection("matches"))
            targetRef.delete().await()

            val nextActive = if (rootSnap.getString("activeSlotId") == slotId) fallbackSlotId else (rootSnap.getString("activeSlotId") ?: fallbackSlotId)
            Result.success(nextActive)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveDeck(
        slotId: String,
        deckId: String?,
        name: String,
        archetypeTag: String,
        cardIds: List<String>
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$slotId/decks"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(40)
            require(cleanName.isNotEmpty()) { "Deck name cannot be empty." }
            val cleanTag = archetypeTag.trim().ifBlank { "Custom Build" }.take(30)
            val validation = CardCatalog.validateDeck(cardIds)
            require(validation.isCompleteAndValid) {
                "Deck must be 50 cards (10 Stash / 40 Sesh) and follow Heady limits."
            }

            val decksCol = slotRef(uid, slotId).collection("decks")
            val targetId = deckId?.takeIf { it.isNotBlank() }
                ?: "deck_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val docRef = decksCol.document(targetId)
            docPath = docRef.path

            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "name" to cleanName,
                        "archetypeTag" to cleanTag,
                        "cardIds" to cardIds,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "name" to cleanName,
                        "archetypeTag" to cleanTag,
                        "cardIds" to cardIds,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(targetId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteDeck(slotId: String, deckId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$slotId/decks/$deckId"
        return try {
            val uid = requireUserId()
            require(deckId.isNotBlank()) { "Deck ID cannot be blank." }
            val docRef = slotRef(uid, slotId).collection("decks").document(deckId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun openPackAndRecordPulls(
        slotId: String,
        packCost: Long,
        requiresDealerUnlock: Boolean,
        pulledCards: List<SmokeOffCard>,
        currentCounts: Map<String, Int>
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$slotId"
        return try {
            val uid = requireUserId()
            val targetRef = slotRef(uid, slotId)
            docPath = targetRef.path
            val deltaByCard = pulledCards.groupingBy { it.id }.eachCount()

            db.runTransaction { transaction ->
                val slotSnap = transaction.get(targetRef)
                val currentTokens = slotSnap.getLong("terpTokens") ?: 0L
                val currentCred = slotSnap.getLong("streetCred") ?: 0L
                val currentPacks = slotSnap.getLong("packsOpened") ?: 0L
                if (requiresDealerUnlock) {
                    require(currentCred >= ShopCatalog.DEALER_CRED_REQUIRED) {
                        "Need ${ShopCatalog.DEALER_CRED_REQUIRED} Street Cred to buy from The Dealer."
                    }
                }
                require(currentTokens >= packCost) { "Not enough Terp Tokens to open this pack." }

                val existingDocs = deltaByCard.keys.associateWith { cardId ->
                    transaction.get(targetRef.collection("collection").document(cardId))
                }

                transaction.update(
                    targetRef,
                    mapOf(
                        "terpTokens" to (currentTokens - packCost).coerceAtLeast(0L),
                        "packsOpened" to (currentPacks + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                deltaByCard.forEach { (cardId, addedQty) ->
                    val colRef = targetRef.collection("collection").document(cardId)
                    val colSnap = existingDocs[cardId]
                    if (colSnap != null && colSnap.exists()) {
                        val existingQty = colSnap.getLong("quantity") ?: (currentCounts[cardId]?.toLong() ?: 0L)
                        transaction.update(
                            colRef,
                            mapOf(
                                "quantity" to (existingQty + addedQty).coerceAtMost(99L),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    } else {
                        transaction.set(
                            colRef,
                            mapOf(
                                "userId" to uid,
                                "cardId" to cardId,
                                "quantity" to addedQty.toLong().coerceAtMost(99L),
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun refreshGlassShop(
        slotId: String,
        newSeed: Long,
        refreshEpochMs: Long,
        feeTokens: Long
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$slotId"
        return try {
            val uid = requireUserId()
            val targetRef = slotRef(uid, slotId)
            docPath = targetRef.path

            db.runTransaction { transaction ->
                val slotSnap = transaction.get(targetRef)
                val currentTokens = slotSnap.getLong("terpTokens") ?: 0L
                val currentCred = slotSnap.getLong("streetCred") ?: 0L
                require(currentCred >= ShopCatalog.GLASS_SHOP_CRED_REQUIRED) {
                    "Need ${ShopCatalog.GLASS_SHOP_CRED_REQUIRED} Street Cred for The Glass Shop."
                }
                require(currentTokens >= feeTokens) { "Need $feeTokens Terp Tokens to restock shelves." }

                transaction.update(
                    targetRef,
                    mapOf(
                        "terpTokens" to (currentTokens - feeTokens).coerceAtLeast(0L),
                        "glassShopSeed" to newSeed.coerceIn(1L, 999_999_999L),
                        "glassShopRefreshEpochMs" to refreshEpochMs.coerceAtLeast(1L),
                        "glassShopBoughtIds" to emptyList<String>(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun purchaseGlassShopPiece(
        slotId: String,
        card: SeshCard,
        priceTokens: Long,
        currentOwnedQty: Int
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$slotId"
        return try {
            val uid = requireUserId()
            val targetRef = slotRef(uid, slotId)
            docPath = targetRef.path
            val colRef = targetRef.collection("collection").document(card.id)

            db.runTransaction { transaction ->
                val slotSnap = transaction.get(targetRef)
                val colSnap = transaction.get(colRef)
                val currentTokens = slotSnap.getLong("terpTokens") ?: 0L
                val currentCred = slotSnap.getLong("streetCred") ?: 0L
                require(currentCred >= ShopCatalog.GLASS_SHOP_CRED_REQUIRED) {
                    "Need ${ShopCatalog.GLASS_SHOP_CRED_REQUIRED} Street Cred for The Glass Shop."
                }
                @Suppress("UNCHECKED_CAST")
                val existingBought = (slotSnap.get("glassShopBoughtIds") as? List<*>)
                    ?.filterIsInstance<String>() ?: emptyList()

                require(currentTokens >= priceTokens) { "Need $priceTokens Terp Tokens to buy ${card.name}." }
                require(card.id !in existingBought) { "${card.name} was already purchased from this shelf cycle." }

                val nextBought = (existingBought + card.id).takeLast(12)
                transaction.update(
                    targetRef,
                    mapOf(
                        "terpTokens" to (currentTokens - priceTokens).coerceAtLeast(0L),
                        "glassShopBoughtIds" to nextBought,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                if (colSnap.exists()) {
                    val existingQty = colSnap.getLong("quantity") ?: currentOwnedQty.toLong()
                    transaction.update(
                        colRef,
                        mapOf(
                            "quantity" to (existingQty + 1L).coerceAtMost(99L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    transaction.set(
                        colRef,
                        mapOf(
                            "userId" to uid,
                            "cardId" to card.id,
                            "quantity" to 1L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordMatchOutcome(
        slotId: String,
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
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/saves/$slotId/matches"
        return try {
            val uid = requireUserId()
            val targetRef = slotRef(uid, slotId)
            val matchDocId = deterministicMatchDocId?.takeIf { it.isNotBlank() }
                ?: "match_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val matchRef = targetRef.collection("matches").document(matchDocId)
            docPath = matchRef.path

            db.runTransaction { transaction ->
                if (deterministicMatchDocId != null) {
                    val existingMatch = transaction.get(matchRef)
                    if (existingMatch.exists()) return@runTransaction
                }

                val slotSnap = transaction.get(targetRef)
                val currentTokens = slotSnap.getLong("terpTokens") ?: 0L
                val currentCred = slotSnap.getLong("streetCred") ?: 0L
                val currentPlayed = slotSnap.getLong("matchesPlayed") ?: 0L
                val currentWon = slotSnap.getLong("matchesWon") ?: 0L

                transaction.update(
                    targetRef,
                    mapOf(
                        "terpTokens" to (currentTokens + rewardTokens.coerceAtLeast(0L)).coerceAtMost(1_000_000L),
                        "streetCred" to (currentCred + streetCredEarned.coerceAtLeast(0L)).coerceAtMost(1_000_000L),
                        "matchesPlayed" to (currentPlayed + 1L),
                        "matchesWon" to (currentWon + if (didWin) 1L else 0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                transaction.set(
                    matchRef,
                    mapOf(
                        "userId" to uid,
                        "mode" to mode,
                        "aiDifficulty" to aiDifficulty,
                        "player1DeckName" to player1DeckName.trim().take(40).ifBlank { "Player 1" },
                        "player2DeckName" to player2DeckName.trim().take(40).ifBlank { "Opponent" },
                        "player1Score" to player1Score.coerceIn(0, 9999).toLong(),
                        "player2Score" to player2Score.coerceIn(0, 9999).toLong(),
                        "winnerLabel" to winnerLabel.trim().take(40).ifBlank { "Match" },
                        "turnsPlayed" to turnsPlayed.coerceIn(1, 500).toLong(),
                        "streetCredEarned" to streetCredEarned.coerceIn(0L, 10000L),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun deleteSubcollectionInBatches(colRef: com.google.firebase.firestore.CollectionReference) {
        val docs = colRef.get().await().documents
        docs.chunked(400).forEach { chunk ->
            val batch = db.batch()
            chunk.forEach { batch.delete(it.reference) }
            batch.commit().await()
        }
    }

    private fun logIfActiveUser(
        error: Throwable,
        userId: String,
        op: OperationType,
        path: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }
}
