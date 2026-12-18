package com.l0rdd.pensieve.data.repositories.projector

import com.l0rdd.pensieve.data.fakes.FakeGlobalSettingsDataSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsDebuggingRepositoryTest {

    @Test
    fun `debugging off after a restart goes back on, on it is left alone`() = runTest {
        val settings = FakeGlobalSettingsDataSource(mutableMapOf("adb_enabled" to "1", "adb_wifi_enabled" to "0"))
        assertTrue(SettingsDebuggingRepository(settings).keepOn())
        assertEquals(mapOf("adb_enabled" to "1", "adb_wifi_enabled" to "1"), settings.values)
        settings.writable = false
        assertTrue(SettingsDebuggingRepository(settings).keepOn())  // nothing to write
    }

    @Test
    fun `without the permission it says it could not`() = runTest {
        val settings = FakeGlobalSettingsDataSource(mutableMapOf(), writable = false)
        assertFalse(SettingsDebuggingRepository(settings).keepOn())
    }
}
