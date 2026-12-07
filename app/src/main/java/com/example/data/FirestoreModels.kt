package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserAccountRoot(
    @DocumentId val id: String = "",
    val userId: String = "",
    val activeSlotId: String = "slot_1",
    val displayName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SaveSlotProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val slotId: String = "slot_1",
    val slotName: String = "Main Career",
    val terpTokens: Long = 300L,
    val streetCred: Long = 0L,
    val packsOpened: Long = 0L,
    val matchesPlayed: Long = 0L,
    val matchesWon: Long = 0L,
    val glassShopSeed: Long = 1L,
    val glassShopRefreshEpochMs: Long = 0L,
    val glassShopBoughtIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        const val MAX_SAVE_SLOTS = 4
    }
}

@Keep
@IgnoreExtraProperties
data class CollectionCard(
    @DocumentId val id: String = "",
    val userId: String = "",
    val cardId: String = "",
    val quantity: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedDeck(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val archetypeTag: String = "",
    val cardIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MatchRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val mode: String = "AI_BOT",
    val aiDifficulty: String = "BALANCED",
    val player1DeckName: String = "",
    val player2DeckName: String = "",
    val player1Score: Long = 0L,
    val player2Score: Long = 0L,
    val winnerLabel: String = "",
    val turnsPlayed: Long = 1L,
    val streetCredEarned: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OnlineMatchRoom(
    @DocumentId val id: String = "",
    val matchId: String = "",
    val publicRoom: Boolean = true,
    val roomCode: String = "",
    val status: String = "WAITING",
    val turnTimerSec: Long = 60L,
    val hostUid: String = "",
    val hostName: String = "",
    val hostSlotId: String = "",
    val hostDeckName: String = "",
    val hostDeckCardIds: List<String> = emptyList(),
    val hostCred: Long = 0L,
    val guestUid: String = "",
    val guestName: String = "",
    val guestSlotId: String = "",
    val guestDeckName: String = "",
    val guestCred: Long = 0L,
    val participantUids: List<String> = emptyList(),
    val activeUid: String = "",
    val actionSeq: Long = 0L,
    val turnNumber: Long = 1L,
    val player1Score: Long = 0L,
    val player2Score: Long = 0L,
    val winnerSlot: String = "",
    val winnerUid: String = "",
    val finishReason: String = "",
    val matchState: Map<String, Any?> = emptyMap(),
    @ServerTimestamp val turnStartedAt: Timestamp? = null,
    @ServerTimestamp val hostHeartbeatAt: Timestamp? = null,
    @ServerTimestamp val guestHeartbeatAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomCodeLookup(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val matchId: String = "",
    val hostUid: String = "",
    val status: String = "WAITING",
    val turnTimerSec: Long = 60L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
