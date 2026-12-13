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
        for ((load, expected) in listOf(0L to 0.25, 50L to 0.5, 100L to 0.75)) {
            cache.record(load, 100L)
            assertEquals(expected, cache.pressure(100L)!!, 0.000001)
        }
    }
    @Test fun staleOrFutureReadingIsRejected() {
        val cache = GpuPressureCache()
        cache.record(80L, 100L)
        assertEquals(0.65, cache.pressure(1600L)!!, 0.000001)
        assertNull(cache.pressure(1601L))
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
        cache.clear()
        assertNull(cache.pressure(103L))
    }
}
