package com.droiddeck.launcher.power

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GpuPressureCacheTest {
    @Test fun noReadingUsesOriginalFallback() {
        assertNull(GpuPressureCache().pressure(100L))
    }
    @Test fun validSamplesAreBlended() {
        val cache = GpuPressureCache()
        var now = 100L
        for ((load, expected) in listOf(0L to 0.25, 50L to 0.5, 100L to 0.75)) {
            cache.record(load, now)
            assertNull(cache.pressure(now))
            cache.record(load, now + 500L)
            assertEquals(expected, cache.pressure(now + 500L)!!, 0.000001)
            now += 1000L
        }
    }
    @Test fun staleOrFutureReadingIsRejected() {
        val cache = GpuPressureCache()
        cache.record(80L, 100L)
        cache.record(80L, 600L)
        assertEquals(0.65, cache.pressure(2100L)!!, 0.000001)
        assertNull(cache.pressure(2101L))
        assertNull(cache.pressure(99L))
    }
    @Test fun invalidReadingsAndClearDropSample() {
        val cache = GpuPressureCache()
        cache.record(40L, 100L)
        cache.record(101L, 101L)
        assertNull(cache.pressure(101L))
        cache.record(-1L, 102L)
        assertNull(cache.pressure(102L))
        cache.record(40L, 103L)
        cache.record(40L, 603L)
        cache.clear()
        assertNull(cache.pressure(603L))
    }

    @Test fun changingSceneNeedsTwoComparableReadings() {
        val cache = GpuPressureCache()
        cache.record(20L, 100L)
        cache.record(20L, 600L)
        assertEquals(0.35, cache.pressure(600L)!!, 0.000001)
        cache.record(90L, 1100L)
        assertNull(cache.pressure(1100L))
        cache.record(89L, 1600L)
        assertEquals(0.695, cache.pressure(1600L)!!, 0.000001)
        cache.record(89L, 1600L)
        assertNull(cache.pressure(1600L))
    }
}
