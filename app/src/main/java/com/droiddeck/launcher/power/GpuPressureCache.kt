package com.droiddeck.launcher.power

/** Fresh, already-sampled GPU busy time; never requests additional GPU telemetry. */
internal class GpuPressureCache {
    private data class Reading(val percent: Long, val atMs: Long, val stable: Boolean)
    @Volatile private var last: Reading? = null

    fun record(percent: Long, nowMs: Long) {
        if (percent !in 0L..100L) {
            last = null
            return
        }
        val previous = last
        val stable = previous != null && nowMs - previous.atMs in 1L..MAX_AGE_MS &&
            kotlin.math.abs(percent - previous.percent) <= MAX_CHANGE_PERCENT
        last = Reading(percent, nowMs, stable)
    }

    fun clear() { last = null }

    /** Blend toward the old neutral heuristic: busy time is not the same as clock pressure. */
    fun pressure(nowMs: Long): Double? {
        val reading = last ?: return null
        if (!reading.stable || nowMs - reading.atMs !in 0L..MAX_AGE_MS) return null
        return 0.25 + 0.5 * (reading.percent / 100.0)
    }

    private companion object {
        const val MAX_AGE_MS = 1500L
        const val MAX_CHANGE_PERCENT = 15L
    }
}
