package com.l0rdd.pensieve.presentation.state.heartbeat

import com.l0rdd.pensieve.domain.entities.apps.AppId
import com.l0rdd.pensieve.domain.entities.projector.Heartbeat
import com.l0rdd.pensieve.domain.entities.projector.Wakefulness
import com.l0rdd.pensieve.domain.repositories.DebuggingRepository
import com.l0rdd.pensieve.domain.repositories.ProjectorRepository
import com.l0rdd.pensieve.domain.repositories.WakefulnessRepository
import com.l0rdd.pensieve.domain.usecases.projector.KeepDebuggingOn
import com.l0rdd.pensieve.domain.usecases.projector.ObserveWakefulness
import com.l0rdd.pensieve.domain.usecases.projector.SendHeartbeat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HeartbeatsTest {
    private val netflix = AppId("com.netflix.ninja")

    private class FakeWakefulness : WakefulnessRepository {
        val state = MutableStateFlow(Wakefulness.AWAKE)
        override fun observe(): Flow<Wakefulness> = state
    }

    private class FakeDebugging : DebuggingRepository {
        var asked = 0
        override suspend fun keepOn(): Boolean { asked++; if (asked == 1) error("no permission"); return true }
    }

    private class FakeProjector : ProjectorRepository {
        val beats = mutableListOf<Heartbeat>()
        var failing = false
        override suspend fun close(apps: List<AppId>) = Unit
        override suspend fun beat(heartbeat: Heartbeat) { if (failing) error("hub away"); beats += heartbeat }
    }

    @Test
    fun `beats at the start, at each change, and every ten seconds meanwhile`() = runTest {
        val wakefulness = FakeWakefulness()
        val projector = FakeProjector()
        val debugging = FakeDebugging()
        val heartbeats = Heartbeats(backgroundScope, ObserveWakefulness(wakefulness), SendHeartbeat(projector), KeepDebuggingOn(debugging), everyMs = 10_000)
        heartbeats.start()
        runCurrent()
        assertEquals(listOf(Heartbeat(Wakefulness.AWAKE, null)), projector.beats)  // debugging refused: the beat goes all the same
        assertEquals(1, debugging.asked)

        heartbeats.windowOf("com.android.systemui")
        heartbeats.windowOf(null)
        runCurrent()
        assertEquals(1, projector.beats.size)

        heartbeats.windowOf("com.netflix.ninja")
        heartbeats.windowOf("com.netflix.ninja")
        runCurrent()
        assertEquals(Heartbeat(Wakefulness.AWAKE, netflix), projector.beats.last())
        assertEquals(2, projector.beats.size)

        wakefulness.state.value = Wakefulness.DREAMING
        runCurrent()
        assertEquals(Heartbeat(Wakefulness.DREAMING, netflix), projector.beats.last())

        advanceTimeBy(9_999)
        runCurrent()
        assertEquals(3, projector.beats.size)
        advanceTimeBy(1)
        runCurrent()
        assertEquals(4, projector.beats.size)
        assertEquals(Heartbeat(Wakefulness.DREAMING, netflix), projector.beats.last())
        assertEquals(4, debugging.asked)  // once per beat
    }

    @Test
    fun `a beat the hub does not take is forgotten, the next one says it all`() = runTest {
        val wakefulness = FakeWakefulness()
        val projector = FakeProjector().apply { failing = true }
        val heartbeats = Heartbeats(backgroundScope, ObserveWakefulness(wakefulness), SendHeartbeat(projector), KeepDebuggingOn(FakeDebugging()), everyMs = 10_000)
        heartbeats.start()
        heartbeats.windowOf("com.netflix.ninja")
        runCurrent()
        assertEquals(emptyList<Heartbeat>(), projector.beats)

        projector.failing = false
        wakefulness.state.value = Wakefulness.ASLEEP
        runCurrent()
        assertEquals(listOf(Heartbeat(Wakefulness.ASLEEP, netflix)), projector.beats)
    }
}
