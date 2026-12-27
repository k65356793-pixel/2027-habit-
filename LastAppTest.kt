package com.mission2027.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LastAppTest {
    private val own = "com.mission2027.app"

    @Test
    fun picksNewestOtherApp() {
        val events = listOf(AppEvent("b", 20), AppEvent("a", 10), AppEvent(own, 30))
        assertEquals("b", lastOtherApp(events, own))
    }

    @Test
    fun returnsNullWhenOnlyOwnAppOrBlank() {
        assertNull(lastOtherApp(listOf(AppEvent(own, 1), AppEvent("", 2)), own))
        assertNull(lastOtherApp(emptyList(), own))
    }
}
