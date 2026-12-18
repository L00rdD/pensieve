package com.l0rdd.pensieve.data.repositories.projector

import com.l0rdd.pensieve.data.fakes.FakeScreenEventsDataSource
import com.l0rdd.pensieve.domain.entities.projector.Wakefulness.ASLEEP
import com.l0rdd.pensieve.domain.entities.projector.Wakefulness.AWAKE
import com.l0rdd.pensieve.domain.entities.projector.Wakefulness.DREAMING
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ScreenEventsWakefulnessRepositoryTest {
    private val on = "android.intent.action.SCREEN_ON"
    private val off = "android.intent.action.SCREEN_OFF"
    private val dreams = "android.intent.action.DREAMING_STARTED"
    private val wakes = "android.intent.action.DREAMING_STOPPED"

    @Test
    fun `the screen on counts as awake, then each event tells`() = runTest {
        val screen = FakeScreenEventsDataSource(true, listOf(dreams, wakes, off, on))
        assertEquals(listOf(AWAKE, DREAMING, AWAKE, ASLEEP, AWAKE), ScreenEventsWakefulnessRepository(screen).observe().toList())
    }

    @Test
    fun `the screen off at the start is asleep, and an event that says nothing new is not repeated`() = runTest {
        val screen = FakeScreenEventsDataSource(false, listOf(off, on, "android.intent.action.USER_PRESENT", wakes))
        assertEquals(listOf(ASLEEP, AWAKE), ScreenEventsWakefulnessRepository(screen).observe().toList())
    }
}
