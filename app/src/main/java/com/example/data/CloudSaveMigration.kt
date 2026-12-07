package com.example.data

import com.example.model.CardCatalog
import com.example.model.ShopCatalog
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.WriteBatch
import kotlinx.coroutines.tasks.await

internal object CloudSaveMigration {

    suspend fun ensureAccountAndMigrateLegacyIfNeeded(
        db: FirebaseFirestore,
        uid: String,
        displayName: String
    ): String {
        val userRef = db.collection("users").document(uid)
        val safeName = displayName.trim().ifBlank { "Smoke Champ" }.take(50)
        val rootSnap = userRef.get().await()
        val savesSnap = userRef.collection("saves").get().await()

        if (!rootSnap.exists()) {
            val nowMs = System.currentTimeMillis()
            val slot1Ref = userRef.collection("saves").document("slot_1")
            val batch = db.batch()
            batch.set(
                userRef,
                mapOf(
                    "userId" to uid,
                    "activeSlotId" to "slot_1",
                    "displayName" to safeName,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(slot1Ref, newSaveSlotMap(uid, "slot_1", "Main Career", nowMs))
            seedStarterCollection(batch, slot1Ref, uid)
            batch.commit().await()
            return "slot_1"
        }

        if (savesSnap.isEmpty) {
            val nowMs = System.currentTimeMillis()
            val slot1Ref = userRef.collection("saves").document("slot_1")
            val legacyTokens = (rootSnap.getLong("terpTokens") ?: 300L).coerceIn(0L, 1_000_000L)
            val legacyPacks = (rootSnap.getLong("packsOpened") ?: 0L).coerceIn(0L, 100_000L)
            val legacyPlayed = (rootSnap.getLong("matchesPlayed") ?: 0L).coerceIn(0L, 100_000L)
            val legacyWon = (rootSnap.getLong("matchesWon") ?: 0L).coerceIn(0L, legacyPlayed)
            val legacyDealer = rootSnap.getBoolean("dealerUnlocked") ?: false
            val legacyGlass = rootSnap.getBoolean("glassShopUnlocked") ?: false
            val legacyCred = maxOf(
                legacyWon * 65L,
                if (legacyGlass) ShopCatalog.GLASS_SHOP_CRED_REQUIRED
                else if (legacyDealer) ShopCatalog.DEALER_CRED_REQUIRED
                else 0L
            ).coerceIn(0L, 1_000_000L)

            @Suppress("UNCHECKED_CAST")
            val legacyBought = (rootSnap.get("glassShopBoughtIds") as? List<*>)
                ?.filterIsInstance<String>()
                ?.take(12)
                ?: emptyList()

            val slot1Data = mapOf<String, Any>(
                "userId" to uid,
                "slotId" to "slot_1",
                "slotName" to "Main Career",
                "terpTokens" to legacyTokens,
                "streetCred" to legacyCred,
                "packsOpened" to legacyPacks,
                "matchesPlayed" to legacyPlayed,
                "matchesWon" to legacyWon,
                "glassShopSeed" to (rootSnap.getLong("glassShopSeed") ?: (nowMs % 100000L).coerceAtLeast(1L)),
                "glassShopRefreshEpochMs" to (rootSnap.getLong("glassShopRefreshEpochMs") ?: nowMs),
                "glassShopBoughtIds" to legacyBought,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val legacyCollection = userRef.collection("collection").get().await()
            val legacyDecks = userRef.collection("decks").get().await()
            val legacyMatches = userRef.collection("matches")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(40)
                .get()
                .await()

            val batch = db.batch()
            batch.set(slot1Ref, slot1Data)
            if (legacyCollection.isEmpty) {
                seedStarterCollection(batch, slot1Ref, uid)
            } else {
                legacyCollection.documents.forEach { doc ->
                    val cardId = doc.getString("cardId") ?: doc.id
                    val qty = (doc.getLong("quantity") ?: 1L).coerceIn(1L, 99L)
                    batch.set(
                        slot1Ref.collection("collection").document(cardId),
                        mapOf(
                            "userId" to uid,
                            "cardId" to cardId,
                            "quantity" to qty,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            legacyDecks.documents.forEach { doc ->
                @Suppress("UNCHECKED_CAST")
                val ids = (doc.get("cardIds") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
                if (ids.size == 50) {
                    batch.set(
                        slot1Ref.collection("decks").document(doc.id),
                        mapOf(
                            "userId" to uid,
                            "name" to (doc.getString("name") ?: "Deck").take(40),
                            "archetypeTag" to (doc.getString("archetypeTag") ?: "Custom").take(30),
                            "cardIds" to ids,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            legacyMatches.documents.forEach { doc ->
                batch.set(
                    slot1Ref.collection("matches").document(doc.id),
                    mapOf(
                        "userId" to uid,
                        "mode" to (doc.getString("mode") ?: "AI_BOT"),
                        "aiDifficulty" to "BALANCED",
                        "player1DeckName" to (doc.getString("player1DeckName") ?: "Player 1").take(40),
                        "player2DeckName" to (doc.getString("player2DeckName") ?: "Opponent").take(40),
                        "player1Score" to (doc.getLong("player1Score") ?: 0L).coerceIn(0L, 9999L),
                        "player2Score" to (doc.getLong("player2Score") ?: 0L).coerceIn(0L, 9999L),
                        "winnerLabel" to (doc.getString("winnerLabel") ?: "Match").take(40),
                        "turnsPlayed" to (doc.getLong("turnsPlayed") ?: 1L).coerceIn(1L, 500L),
                        "streetCredEarned" to 0L,
                        "createdAt" to (doc.getTimestamp("createdAt") ?: FieldValue.serverTimestamp())
                    )
                )
            }
            batch.commit().await()

            val activeId = rootSnap.getString("activeSlotId")?.takeIf { it.isNotBlank() } ?: "slot_1"
            if (rootSnap.getString("activeSlotId").isNullOrBlank()) {
                userRef.update(
                    mapOf(
                        "activeSlotId" to activeId,
                        "displayName" to safeName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            return activeId
        }

        val existingActive = rootSnap.getString("activeSlotId")
        val validActive = savesSnap.documents.firstOrNull { it.id == existingActive }?.id
            ?: savesSnap.documents.first().id
        if (existingActive != validActive) {
            userRef.update(
                mapOf(
                    "activeSlotId" to validActive,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        return validActive
    }

    fun newSaveSlotMap(
        uid: String,
        slotId: String,
        slotName: String,
        nowMs: Long
    ): Map<String, Any> = mapOf(
        "userId" to uid,
        "slotId" to slotId,
        "slotName" to slotName,
        "terpTokens" to 300L,
        "streetCred" to 0L,
        "packsOpened" to 0L,
        "matchesPlayed" to 0L,
        "matchesWon" to 0L,
        "glassShopSeed" to (nowMs % 100000L).coerceAtLeast(1L),
        "glassShopRefreshEpochMs" to nowMs,
        "glassShopBoughtIds" to emptyList<String>(),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun seedStarterCollection(
        batch: WriteBatch,
        slotDocRef: com.google.firebase.firestore.DocumentReference,
        uid: String
    ) {
        CardCatalog.starterCollectionCounts().forEach { (cardId, qty) ->
            batch.set(
                slotDocRef.collection("collection").document(cardId),
                mapOf(
                    "userId" to uid,
                    "cardId" to cardId,
                    "quantity" to qty.toLong(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
    }
}
