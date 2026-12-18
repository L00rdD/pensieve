package com.l0rdd.pensieve.data.repositories.projector

import com.l0rdd.pensieve.data.datasources.AccessibilityActionsDataSource.Action
import com.l0rdd.pensieve.data.fakes.FakeAccessibilityActionsDataSource
import com.l0rdd.pensieve.data.fakes.FakeAppsDataSource
import com.l0rdd.pensieve.data.fakes.FakeAudioDataSource
import com.l0rdd.pensieve.domain.entities.apps.AppId
import com.l0rdd.pensieve.domain.entities.projector.Order
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccessibilityRemoteRepositoryTest {
    private val actions = FakeAccessibilityActionsDataSource(missing = setOf(Action.DPAD_UP))
    private val audio = FakeAudioDataSource()
    private val apps = FakeAppsDataSource(listOf("com.netflix.ninja"))
    private val remote = AccessibilityRemoteRepository(actions, audio, apps)

    @Test
    fun `keys become actions or volume moves, an unknown or missing one is refused`() = runTest {
        assertTrue(remote.perform(Order.Key("BACK")))
        assertTrue(remote.perform(Order.Key("DPAD_CENTER")))
        assertTrue(remote.perform(Order.Key("MEDIA_PLAY_PAUSE")))
        assertFalse(remote.perform(Order.Key("DPAD_UP")))  // this Android has none
        assertFalse(remote.perform(Order.Key("MENU")))
        assertTrue(remote.perform(Order.Key("VOLUME_UP")))
        assertTrue(remote.perform(Order.Key("VOLUME_DOWN")))
        assertTrue(remote.perform(Order.Key("VOLUME_MUTE")))
        assertEquals(listOf(Action.BACK, Action.DPAD_CENTER, Action.PLAY_PAUSE, Action.DPAD_UP), actions.performed)
        assertEquals(listOf("louder", "quieter", "mute"), audio.moves)
    }

    @Test
    fun `an app opens, home is the home action, a tap lands where told`() = runTest {
        assertTrue(remote.perform(Order.Open(AppId("com.netflix.ninja"))))
        assertTrue(remote.perform(Order.Open(null)))
        assertTrue(remote.perform(Order.Tap(0.5f, 0.25f)))
        assertEquals(listOf("com.netflix.ninja"), apps.launched)
        assertEquals(listOf(Action.HOME), actions.performed)
        assertEquals(listOf(0.5f to 0.25f), actions.taps)
    }
}
