package com.l0rdd.pensieve.data.repositories.projector

import com.l0rdd.pensieve.data.fakes.FakeShellDataSource
import com.l0rdd.pensieve.domain.entities.apps.AppId
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class AdbProcessRepositoryTest {
    private val shell = FakeShellDataSource()

    @Test
    fun `stops the apps in one command`() = runTest {
        AdbProcessRepository(shell).stop(listOf(AppId("com.netflix.ninja"), AppId("org.jellyfin.androidtv")))
        assertEquals(listOf("am force-stop com.netflix.ninja; am force-stop org.jellyfin.androidtv"), shell.commands)
    }

    @Test
    fun `nothing to stop, or nothing that is a package, runs nothing`() = runTest {
        AdbProcessRepository(shell).stop(emptyList())
        AdbProcessRepository(shell).stop(listOf(AppId("x; reboot"), AppId("noDot")))
        assertEquals(emptyList<String>(), shell.commands)
    }
}
