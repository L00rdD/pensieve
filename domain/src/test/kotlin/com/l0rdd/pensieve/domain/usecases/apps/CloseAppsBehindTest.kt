package com.l0rdd.pensieve.domain.usecases.apps

import com.l0rdd.pensieve.domain.entities.apps.AppId
import com.l0rdd.pensieve.domain.fakes.FakeAppRepository
import com.l0rdd.pensieve.domain.fakes.FakeProcessRepository
import com.l0rdd.pensieve.domain.fakes.app
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CloseAppsBehindTest {
    private val processes = FakeProcessRepository()
    private val apps = FakeAppRepository(listOf(
        app("com.netflix.ninja"), app("org.jellyfin.androidtv"), app("com.jmgo.gallery"), app("com.android.tv.settings"),
    ))
    private val closeAppsBehind = CloseAppsBehind(apps, processes, listOf("com.jmgo.", "com.android."))

    @Test
    fun `nothing spared, every app of the home screen stops but the projector's own`() = runTest {
        closeAppsBehind(null)
        assertEquals(listOf(listOf(AppId("com.netflix.ninja"), AppId("org.jellyfin.androidtv"))), processes.stopped)
    }

    @Test
    fun `the app in front is spared`() = runTest {
        closeAppsBehind(AppId("org.jellyfin.androidtv"))
        assertEquals(listOf(listOf(AppId("com.netflix.ninja"))), processes.stopped)
    }

    @Test
    fun `settings or a panel of the projector over a film close nothing`() = runTest {
        closeAppsBehind(AppId("com.android.tv.settings"))
        closeAppsBehind(AppId("com.google.android.gms"))
        assertEquals(emptyList<List<AppId>>(), processes.stopped)
    }
}
