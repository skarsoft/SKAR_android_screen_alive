package com.gointern.skarscreenalive

import org.junit.Assert.assertEquals
import org.junit.Test

class ScreenAliveControllerTest {

    @Test
    fun `restores the saved timeout when one exists`() {
        val result = ScreenAliveController.computeRestoreTimeoutMs(15_000L)
        assertEquals(15_000L, result)
    }

    @Test
    fun `falls back to default when nothing was saved`() {
        val result = ScreenAliveController.computeRestoreTimeoutMs(null)
        assertEquals(ScreenAliveController.DEFAULT_TIMEOUT_MS, result)
    }

    @Test
    fun `falls back to default when saved value is zero`() {
        val result = ScreenAliveController.computeRestoreTimeoutMs(0L)
        assertEquals(ScreenAliveController.DEFAULT_TIMEOUT_MS, result)
    }

    @Test
    fun `falls back to default when saved value is negative`() {
        val result = ScreenAliveController.computeRestoreTimeoutMs(-1L)
        assertEquals(ScreenAliveController.DEFAULT_TIMEOUT_MS, result)
    }
}
