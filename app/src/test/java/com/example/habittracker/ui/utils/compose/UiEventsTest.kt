package com.example.habittracker.ui.utils.compose

import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test

class UiEventsTest {
    // An event is never ignored for being equal to the last one, nor lost while nothing is collecting
    @Test
    fun equalEventsSentBeforeAnyoneCollectsAreAllReceived() =
        runBlocking {
            val events = UiEvents<String>()
            events.send("leave")
            events.send("leave")

            val received = withTimeout(1000) { events.flow.take(2).toList() }

            assertEquals(listOf("leave", "leave"), received)
        }

    @Test
    fun anEventIsReceivedOnlyOnce() =
        runBlocking {
            val events = UiEvents<String>()
            events.send("first")
            withTimeout(1000) { events.flow.take(1).toList() }
            events.send("second")

            val received = withTimeout(1000) { events.flow.take(1).toList() }

            assertEquals(listOf("second"), received)
        }
}
