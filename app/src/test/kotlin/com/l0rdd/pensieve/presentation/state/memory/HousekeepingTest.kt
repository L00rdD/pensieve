package com.l0rdd.pensieve.presentation.state.memory

import com.l0rdd.pensieve.domain.entities.apps.App
import com.l0rdd.pensieve.domain.entities.apps.AppId
import com.l0rdd.pensieve.domain.entities.projector.Wakefulness
import com.l0rdd.pensieve.domain.repositories.AppRepository
import com.l0rdd.pensieve.domain.repositories.ProcessRepository
import com.l0rdd.pensieve.domain.repositories.WakefulnessRepository
import com.l0rdd.pensieve.domain.usecases.apps.CloseAppsBehind
import com.l0rdd.pensieve.domain.usecases.projector.ObserveWakefulness
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HousekeepingTest {
    private val home = "com.l0rdd.pensieve"
    private val netflix = AppId("com.netflix.ninja")
    private val jellyfin = AppId("org.jellyfin.androidtv")

    private class FakeWakefulness : WakefulnessRepository {
        val state = MutableStateFlow(Wakefulness.AWAKE)
        override fun observe(): Flow<Wakefulness> = state
    }

    private class FakeApps(private val installed: List<AppId>) : AppRepository {
        override fun observeApps(): Flow<List<App>> = emptyFlow()
        override suspend fun launch(id: AppId) = Unit
        override suspend fun installed(): List<AppId> = installed
    }

    private class FakeProcesses : ProcessRepository {
        val stopped = mutableListOf<List<AppId>>()
        var failing = false
        override suspend fun stop(apps: List<AppId>) { if (failing) error("adb refused"); stopped += apps }
    }

    private val wakefulness = FakeWakefulness()
    private val processes = FakeProcesses()

    private fun TestScope.housekeeping() = Housekeeping(
        backgroundScope, ObserveWakefulness(wakefulness),
        CloseAppsBehind(FakeApps(listOf(netflix, jellyfin, AppId("com.android.tv.settings"))), processes, listOf("com.android.")),
        home, idleMs = 600_000,
    ).also { it.start(); runCurrent() }

    @Test
    fun `an app coming in front closes the others, a panel or the same app again closes nothing`() = runTest {
        val housekeeping = housekeeping()
        housekeeping.windowOf("com.netflix.ninja")
        housekeeping.windowOf("com.netflix.ninja")
        housekeeping.windowOf("com.android.systemui")
        housekeeping.windowOf(null)
        housekeeping.windowOf("com.android.tv.settings")
        runCurrent()
        assertEquals(listOf(listOf(jellyfin)), processes.stopped)
    }

    @Test
    fun `waking up closes all but the app in front, starting awake is no waking up`() = runTest {
        val housekeeping = housekeeping()
        housekeeping.windowOf("org.jellyfin.androidtv")
        runCurrent()
        processes.stopped.clear()
        wakefulness.state.value = Wakefulness.ASLEEP
        runCurrent()
        assertEquals(emptyList<List<AppId>>(), processes.stopped)
        wakefulness.state.value = Wakefulness.AWAKE
        runCurrent()
        assertEquals(listOf(listOf(netflix)), processes.stopped)
    }

    @Test
    fun `waking up on the home screen closes them all`() = runTest {
        val housekeeping = housekeeping()
        housekeeping.windowOf(home)
        wakefulness.state.value = Wakefulness.ASLEEP
        runCurrent()
        wakefulness.state.value = Wakefulness.DREAMING
        runCurrent()
        assertEquals(listOf(listOf(netflix, jellyfin)), processes.stopped)
    }

    @Test
    fun `ten minutes on the home screen or the screensaver close them all, once`() = runTest {
        val housekeeping = housekeeping()
        housekeeping.windowOf(home)
        advanceTimeBy(300_000)
        wakefulness.state.value = Wakefulness.DREAMING  // still nobody watching: the count goes on
        advanceTimeBy(299_999)
        runCurrent()
        assertEquals(emptyList<List<AppId>>(), processes.stopped)
        advanceTimeBy(1)
        runCurrent()
        assertEquals(listOf(listOf(netflix, jellyfin)), processes.stopped)
        advanceTimeBy(3_600_000)
        assertEquals(1, processes.stopped.size)
    }

    @Test
    fun `an app in front stops the count, asleep too`() = runTest {
        val housekeeping = housekeeping()
        housekeeping.windowOf(home)
        advanceTimeBy(500_000)
        housekeeping.windowOf("com.netflix.ninja")
        advanceTimeBy(500_000)
        wakefulness.state.value = Wakefulness.ASLEEP
        advanceTimeBy(3_600_000)
        assertEquals(listOf(listOf(jellyfin)), processes.stopped)  // the app coming in front, nothing for idleness
    }

    @Test
    fun `a closing that fails is forgotten, the next one goes`() = runTest {
        val housekeeping = housekeeping()
        processes.failing = true
        housekeeping.windowOf("com.netflix.ninja")
        runCurrent()
        processes.failing = false
        housekeeping.windowOf("org.jellyfin.androidtv")
        runCurrent()
        assertEquals(listOf(listOf(netflix)), processes.stopped)
    }
}
