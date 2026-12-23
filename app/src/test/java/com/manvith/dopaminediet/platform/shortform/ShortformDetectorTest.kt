package com.manvith.dopaminediet.platform.shortform

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShortformDetectorTest {

    @Test
    fun `instagram counts each settled index once`() {
        val detector = ShortformDetector(900L)
        assertTrue(detector.shouldRecordInstagram(1, 1, 30))
        assertFalse(detector.shouldRecordInstagram(1, 1, 30))
        assertTrue(detector.shouldRecordInstagram(2, 2, 30))
        assertFalse(detector.shouldRecordInstagram(2, 2, 30))
    }

    @Test
    fun `instagram ignores unfinished swipe and missing indices`() {
        val detector = ShortformDetector(900L)
        assertFalse(detector.shouldRecordInstagram(1, 2, 30))
        assertFalse(detector.shouldRecordInstagram(-1, -1, -1))
        assertTrue(detector.shouldRecordInstagram(2, 2, 30))
    }

    @Test
    fun `instagram does not recount positions when swiping backwards`() {
        val detector = ShortformDetector(900L)
        assertTrue(detector.shouldRecordInstagram(1, 1, 30))
        assertTrue(detector.shouldRecordInstagram(2, 2, 30))
        assertFalse(detector.shouldRecordInstagram(1, 1, 30))
        assertFalse(detector.shouldRecordInstagram(2, 2, 30))
        assertTrue(detector.shouldRecordInstagram(3, 3, 30))
    }

    @Test
    fun `instagram detects refresh only when count shrinks and index moves back`() {
        val detector = ShortformDetector(900L)
        assertTrue(detector.shouldRecordInstagram(8, 8, 30))
        assertTrue(detector.shouldRecordInstagram(9, 9, 30))
        assertTrue(detector.shouldRecordInstagram(0, 0, 8))
        assertFalse(detector.shouldRecordInstagram(0, 0, 8))
    }

    @Test
    fun `shorts requires a new event and minimum interval`() {
        val detector = ShortformDetector(900L)
        assertTrue(detector.shouldRecordShorts(100L, 1_000L))
        assertFalse(detector.shouldRecordShorts(100L, 2_000L))
        assertFalse(detector.shouldRecordShorts(200L, 1_500L))
        assertTrue(detector.shouldRecordShorts(300L, 2_000L))
    }
}
