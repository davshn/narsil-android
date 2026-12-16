package io.github.davshn.narsil

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DaylightTest {
    @Test
    fun isDayFromSixToBeforeEighteen() {
        assertFalse(Daylight.isDay(5))
        assertTrue(Daylight.isDay(6))
        assertTrue(Daylight.isDay(17))
        assertFalse(Daylight.isDay(18))
        assertFalse(Daylight.isDay(0))
        assertFalse(Daylight.isDay(23))
    }
}
