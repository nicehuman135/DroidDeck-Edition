package com.droiddeck.launcher.power

/** Fresh, already-sampled GPU busy time; never requests additional GPU telemetry. */
internal class GpuPressureCache {
    private data class Reading(val percent: Long, val atMs: Long)
    @Volatile private var last: Reading? = null

    fun record(percent: Long, nowMs: Long) {
        last = if (percent in 0L..100L) Reading(percent, nowMs) else null
    }

    fun clear() { last = null }

    /** Blend toward the old neutral heuristic: busy time is not the same as clock pressure. */
    fun pressure(nowMs: Long): Double? {
        val reading = last ?: return null
        if (nowMs - reading.atMs !in 0L..1500L) return null
        return 0.25 + 0.5 * (reading.percent / 100.0)
    }
}
