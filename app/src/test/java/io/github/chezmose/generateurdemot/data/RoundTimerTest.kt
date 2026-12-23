package io.github.chezmose.generateurdemot.data

import org.junit.Assert.assertEquals
import org.junit.Test

class RoundTimerTest {
    @Test
    fun beepsOnceAtTenThenEverySecondFromFive() {
        val beeps = (RoundTimer.DEFAULT downTo 0).filter(RoundTimer::beepsAt)
        assertEquals(listOf(10, 5, 4, 3, 2, 1), beeps)
    }

    @Test
    fun durationStepsAreReversibleAndBounded() {
        val up = generateSequence(RoundTimer.MIN) { d -> RoundTimer.longer(d).takeIf { it != d } }.toList()
        val down = generateSequence(RoundTimer.MAX) { d -> RoundTimer.shorter(d).takeIf { it != d } }.toList()
        assertEquals(up, down.reversed())
        assertEquals(RoundTimer.MAX, up.last())
        assertEquals(true, RoundTimer.DEFAULT in up)
    }

    @Test
    fun formatsMinutesAndSeconds() {
        assertEquals("1:00", RoundTimer.format(60))
        assertEquals("1:05", RoundTimer.format(65))
        assertEquals("0:09", RoundTimer.format(9))
        assertEquals("10:00", RoundTimer.format(600))
    }
}
