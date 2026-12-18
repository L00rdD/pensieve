package com.l0rdd.pensieve.data.repositories.projector

import com.l0rdd.pensieve.data.datasources.GlobalSettingsDataSource
import com.l0rdd.pensieve.domain.repositories.DebuggingRepository

/**
 * [DebuggingRepository] on the global settings. On this projector, network debugging (adb on
 * port 5555) hangs on `adb_wifi_enabled`, which Android turns off at every start; `adb_enabled`
 * is the debugging itself. Both back to 1 when off.
 */
class SettingsDebuggingRepository(private val settings: GlobalSettingsDataSource) : DebuggingRepository {

    override suspend fun keepOn(): Boolean = KEYS.all { settings.read(it) == ON || settings.write(it, ON) }

    private companion object {
        const val ON = "1"
        val KEYS = listOf("adb_enabled", "adb_wifi_enabled")
    }
}
