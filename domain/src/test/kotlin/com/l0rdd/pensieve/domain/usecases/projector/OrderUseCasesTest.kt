package com.l0rdd.pensieve.domain.usecases.projector

import com.l0rdd.pensieve.domain.entities.apps.AppId
import com.l0rdd.pensieve.domain.entities.projector.Order
import com.l0rdd.pensieve.domain.entities.system.SystemScreen
import com.l0rdd.pensieve.domain.fakes.FakeDebuggingRepository
import com.l0rdd.pensieve.domain.fakes.FakeRemoteRepository
import com.l0rdd.pensieve.domain.fakes.FakeSystemRepository
import com.l0rdd.pensieve.domain.usecases.NoParam
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrderUseCasesTest {

    @Test
    fun `the remote's orders go to the remote, the settings key opens the quick panel`() = runTest {
        val remote = FakeRemoteRepository(refused = setOf(Order.Key("MENU")))
        val system = FakeSystemRepository()
        val perform = PerformOrder(remote, system)
        assertTrue(perform(Order.Key("DPAD_UP")))
        assertTrue(perform(Order.Open(AppId("com.netflix.ninja"))))
        assertTrue(perform(Order.Tap(0.5f, 0.25f)))
        assertFalse(perform(Order.Key("MENU")))
        assertTrue(perform(Order.Key("SETTINGS")))
        assertEquals(listOf(Order.Key("DPAD_UP"), Order.Open(AppId("com.netflix.ninja")), Order.Tap(0.5f, 0.25f), Order.Key("MENU")), remote.performed)
        assertEquals(listOf(SystemScreen.QUICK_PANEL), system.opened)
    }

    @Test
    fun `debugging is kept on through its repository`() = runTest {
        val debugging = FakeDebuggingRepository(on = false)
        assertFalse(KeepDebuggingOn(debugging)(NoParam))
        assertEquals(1, debugging.asked)
    }
}
