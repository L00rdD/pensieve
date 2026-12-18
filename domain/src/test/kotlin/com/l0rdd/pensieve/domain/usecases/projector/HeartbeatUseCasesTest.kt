package com.l0rdd.pensieve.domain.usecases.projector

import com.l0rdd.pensieve.domain.entities.apps.AppId
import com.l0rdd.pensieve.domain.entities.projector.Heartbeat
import com.l0rdd.pensieve.domain.entities.projector.Wakefulness
import com.l0rdd.pensieve.domain.fakes.FakeProjectorRepository
import com.l0rdd.pensieve.domain.fakes.FakeWakefulnessRepository
import com.l0rdd.pensieve.domain.usecases.NoParam
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class HeartbeatUseCasesTest {

    @Test
    fun `a heartbeat goes to the projector's hub`() = runTest {
        val projector = FakeProjectorRepository()
        val beat = Heartbeat(Wakefulness.DREAMING, AppId("com.netflix.ninja"))
        SendHeartbeat(projector)(beat)
        assertEquals(listOf(beat), projector.beats)
    }

    @Test
    fun `wakefulness is followed as the repository tells it`() = runTest {
        val wakefulness = FakeWakefulnessRepository(Wakefulness.ASLEEP)
        assertEquals(Wakefulness.ASLEEP, ObserveWakefulness(wakefulness)(NoParam).first())
    }
}
