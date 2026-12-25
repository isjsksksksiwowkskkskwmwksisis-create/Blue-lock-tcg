package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class OnlineMatchStatus(val wireValue: String) {
    WAITING("waiting"),
    ACTIVE("active"),
    FINISHED("finished");

    companion object {
        fun fromWire(raw: String?): OnlineMatchStatus =
            entries.firstOrNull { it.wireValue == raw } ?: WAITING
    }
}

@Keep
@IgnoreExtraProperties
data class OnlineProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Egoist",
    val blueLockRank: Long = 299L,
    val rating: Long = 1000L,
    val wins: Long = 0L,
    val losses: Long = 0L,
    val goalsScored: Long = 0L,
    val squadAvgOvr: Long = 80L,
    val deckCardIds: List<String> = emptyList(),
    val publicListing: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OnlineMatch(
    @DocumentId val id: String = "",
    val hostUid: String = "",
    val hostName: String = "Host",
    val hostDeckCardIds: List<String> = emptyList(),
    val guestUid: String? = null,
    val guestName: String? = null,
    val guestDeckCardIds: List<String>? = null,
    val memberUids: List<String> = emptyList(),
    val status: String = OnlineMatchStatus.WAITING.wireValue,
    val turnUid: String = "",
    val turnNumber: Long = 1L,
    val hostPoints: Long = 0L,
    val guestPoints: Long = 0L,
    val winnerUid: String? = null,
    val hostActiveCardId: String = "",
    val hostActiveHp: Long = 0L,
    val hostActiveMaxHp: Long = 100L,
    val hostActiveEnergy: Long = 0L,
    val hostActiveIndex: Long = 0L,
    val guestActiveCardId: String? = null,
    val guestActiveHp: Long = 0L,
    val guestActiveMaxHp: Long = 0L,
    val guestActiveEnergy: Long = 0L,
    val guestActiveIndex: Long = 0L,
    val lastActionMessage: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedStatus: OnlineMatchStatus
        get() = OnlineMatchStatus.fromWire(status)

    fun isHost(uid: String): Boolean = hostUid == uid

    fun opponentName(uid: String): String =
        if (isHost(uid)) (guestName ?: "Waiting...") else hostName

    fun opponentUid(uid: String): String? =
        if (isHost(uid)) guestUid else hostUid

    fun myPoints(uid: String): Int =
        (if (isHost(uid)) hostPoints else guestPoints).toInt()

    fun opponentPoints(uid: String): Int =
        (if (isHost(uid)) guestPoints else hostPoints).toInt()

    fun myActiveSlot(uid: String): PocketStrikerSlot? {
        val cardId = if (isHost(uid)) hostActiveCardId else guestActiveCardId
        if (cardId.isNullOrBlank()) return null
        val card = BlueLockCatalog.getCard(cardId)
        val hp = (if (isHost(uid)) hostActiveHp else guestActiveHp).toInt().coerceAtLeast(0)
        val maxHp = (if (isHost(uid)) hostActiveMaxHp else guestActiveMaxHp).toInt().coerceAtLeast(1)
        val energy = (if (isHost(uid)) hostActiveEnergy else guestActiveEnergy).toInt().coerceAtLeast(0)
        return PocketStrikerSlot(
            instanceId = "online_me_${card.id}",
            card = card,
            maxHp = maxHp,
            currentHp = hp,
            attachedEnergy = energy
        )
    }

    fun opponentActiveSlot(uid: String): PocketStrikerSlot? {
        val cardId = if (isHost(uid)) guestActiveCardId else hostActiveCardId
        if (cardId.isNullOrBlank()) return null
        val card = BlueLockCatalog.getCard(cardId)
        val hp = (if (isHost(uid)) guestActiveHp else hostActiveHp).toInt().coerceAtLeast(0)
        val maxHp = (if (isHost(uid)) guestActiveMaxHp else hostActiveMaxHp).toInt().coerceAtLeast(1)
        val energy = (if (isHost(uid)) guestActiveEnergy else hostActiveEnergy).toInt().coerceAtLeast(0)
        return PocketStrikerSlot(
            instanceId = "online_opp_${card.id}",
            card = card,
            maxHp = maxHp,
            currentHp = hp,
            attachedEnergy = energy
        )
    }

    fun myRemainingDeckPreview(uid: String): List<StrikerCard> {
        val deck = if (isHost(uid)) hostDeckCardIds else (guestDeckCardIds ?: emptyList())
        val activeIdx = (if (isHost(uid)) hostActiveIndex else guestActiveIndex).toInt()
        if (activeIdx + 1 >= deck.size) return emptyList()
        return deck.drop(activeIdx + 1).take(3).map { BlueLockCatalog.getCard(it) }
    }
}

object OnlineConstants {
    const val POINTS_TO_WIN = 3L
    const val INITIAL_RATING = 1000L
    const val WIN_RATING_DELTA = 28L
    const val LOSS_RATING_DELTA = 16L
    const val MAX_DISPLAY_NAME_LEN = 40
    const val MAX_MESSAGE_LEN = 160

    fun computeMaxHp(card: StrikerCard): Long {
        val raw = 80 + ((card.ovr - 70).coerceAtLeast(0) * 2)
        return ((((raw + 5) / 10) * 10).coerceIn(60, 300)).toLong()
    }

    fun sanitizeName(raw: String?): String {
        val trimmed = raw?.trim().orEmpty()
        return if (trimmed.isEmpty()) "Egoist" else trimmed.take(MAX_DISPLAY_NAME_LEN)
    }

    fun sanitizeMessage(raw: String): String = raw.trim().take(MAX_MESSAGE_LEN)
}
