package com.example.model

/**
 * Pure calculator for the 12-hour Free Pack Stamina system.
 * Players regenerate 1 free pack every 12 hours and can NEVER hold more than 2 packs.
 */
object PackStamina {
    const val MAX_FREE_PACKS = 2
    const val RECHARGE_INTERVAL_MS = 12L * 60L * 60L * 1000L // 12 hours

    data class StaminaSnapshot(
        val charges: Int,
        val lastTimestampMs: Long,
        val millisUntilNextCharge: Long
    ) {
        val isFull: Boolean get() = charges >= MAX_FREE_PACKS
    }

    fun sync(
        storedCharges: Int,
        lastTimestampMs: Long,
        nowMs: Long
    ): StaminaSnapshot {
        val clamped = storedCharges.coerceIn(0, MAX_FREE_PACKS)
        if (clamped >= MAX_FREE_PACKS) {
            return StaminaSnapshot(
                charges = MAX_FREE_PACKS,
                lastTimestampMs = nowMs,
                millisUntilNextCharge = 0L
            )
        }

        val anchor = if (lastTimestampMs <= 0L || lastTimestampMs > nowMs) nowMs else lastTimestampMs
        val elapsed = (nowMs - anchor).coerceAtLeast(0L)
        val gained = (elapsed / RECHARGE_INTERVAL_MS).toInt()
        val updatedCharges = (clamped + gained).coerceIn(0, MAX_FREE_PACKS)

        return if (updatedCharges >= MAX_FREE_PACKS) {
            StaminaSnapshot(
                charges = MAX_FREE_PACKS,
                lastTimestampMs = nowMs,
                millisUntilNextCharge = 0L
            )
        } else {
            val newAnchor = anchor + gained * RECHARGE_INTERVAL_MS
            val remainder = (nowMs - newAnchor).coerceIn(0L, RECHARGE_INTERVAL_MS)
            StaminaSnapshot(
                charges = updatedCharges,
                lastTimestampMs = newAnchor,
                millisUntilNextCharge = (RECHARGE_INTERVAL_MS - remainder).coerceAtLeast(0L)
            )
        }
    }

    fun consumeOne(
        storedCharges: Int,
        lastTimestampMs: Long,
        nowMs: Long
    ): StaminaSnapshot? {
        val synced = sync(storedCharges, lastTimestampMs, nowMs)
        if (synced.charges <= 0) return null

        val wasFull = synced.charges >= MAX_FREE_PACKS
        val newCharges = (synced.charges - 1).coerceIn(0, MAX_FREE_PACKS)
        val newAnchor = if (wasFull) nowMs else synced.lastTimestampMs
        val millisLeft = (RECHARGE_INTERVAL_MS - (nowMs - newAnchor).coerceAtLeast(0L))
            .coerceIn(0L, RECHARGE_INTERVAL_MS)

        return StaminaSnapshot(
            charges = newCharges,
            lastTimestampMs = newAnchor,
            millisUntilNextCharge = millisLeft
        )
    }

    fun formatCountdown(millis: Long): String {
        val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return "%02d:%02d:%02d".format(hours, minutes, seconds)
    }
}
