package com.pancoast.brickpuzzler.util

import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceUsageTrackerTest {
    @Test
    fun mergeEventIntoJson_aggregatesSessionsAndEvents() {
        val first = DeviceUsageTracker.mergeEventIntoJson(
            existingJson = null,
            appName = "BrickPuzzler",
            incrementSession = true,
            type = "screen_view",
            screen = "MainActivity"
        )
        val second = DeviceUsageTracker.mergeEventIntoJson(
            existingJson = first,
            appName = "BrickPuzzler",
            incrementSession = true,
            type = "screen_view",
            screen = "MainActivity"
        )
        assertTrue(second.contains("\"sessions\": 2"))
        assertTrue(second.contains("\"count\":2"))
    }
}
