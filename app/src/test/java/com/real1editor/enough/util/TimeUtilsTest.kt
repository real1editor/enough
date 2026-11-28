package com.real1editor.enough.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeUtilsTest {

    @Test
    fun `formats zero`() {
        assertEquals("0:00", TimeUtils.formatElapsed(0L))
    }

    @Test
    fun `formats under a minute`() {
        assertEquals("0:59", TimeUtils.formatElapsed(59L))
    }

    @Test
    fun `formats whole minutes`() {
        assertEquals("1:00", TimeUtils.formatElapsed(60L))
    }

    @Test
    fun `formats hours with padded minutes and seconds`() {
        assertEquals("1:01:01", TimeUtils.formatElapsed(3_661L))
    }

    @Test
    fun `clamps negative input`() {
        assertEquals("0:00", TimeUtils.formatElapsed(-42L))
    }
}
