package so.aurum.scan.core

import org.junit.Assert.*
import org.junit.Test

class SignalTest {
    private fun processor() = SignalProcessor(Calibration(100.0, 0.0), 100.0)
    private fun SignalProcessor.settle(raw: Double) = repeat(5) { process(raw) }

    @Test fun parsesOnlyValidLines() {
        assertEquals(Reading(5.0), parseLine("5"))
        assertEquals(Reading(5.0, 1.2, 'L', 80), parseLine("5,1.2,l,80"))
        assertNull(parseLine("NaN"))
        assertNull(parseLine("5,-1"))
        assertNull(parseLine("5,,X"))
        assertNull(parseLine("5,,,101"))
        assertNull(parseLine("hello"))
    }

    @Test fun noChangeIsSilent() {
        val p = processor().also { it.settle(100.0) }
        assertEquals(Level.NONE, p.level)
    }

    @Test fun levelsRiseWithSignal() {
        val p = processor()
        p.settle(120.0); assertEquals(Level.WEAK, p.level)
        p.settle(150.0); assertEquals(Level.MEDIUM, p.level)
        p.settle(170.0); assertEquals(Level.STRONG, p.level)
        p.settle(195.0); assertEquals(Level.VERY_STRONG, p.level)
        p.settle(100.0); assertEquals(Level.NONE, p.level)
    }

    @Test fun hysteresisHoldsLevel() {
        val p = processor()
        p.settle(116.0); p.settle(112.0)
        assertEquals(Level.WEAK, p.level)
        p.settle(109.0)
        assertEquals(Level.NONE, p.level)
    }

    @Test fun singleSpikeIsFiltered() {
        val p = processor().also { it.settle(100.0) }
        p.process(500.0)
        assertEquals(Level.NONE, p.level)
    }

    @Test fun louderAndFasterWhenStronger() {
        assertTrue(beepVolume(90.0, 1f) > beepVolume(20.0, 1f))
        assertTrue(beepGapMs(90.0) < beepGapMs(20.0))
    }

    @Test fun csvIsEscaped() {
        assertEquals("\"a,b\",'=1,-5.0", csvRow("a,b", "=1", -5.0))
    }
}
