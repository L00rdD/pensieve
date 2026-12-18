package com.l0rdd.pensieve.data.datasources

import android.content.Context
import android.provider.Settings

/**
 * [GlobalSettingsDataSource] on Settings.Global. Writing needs WRITE_SECURE_SETTINGS, which only adb
 * grants to an app of ours: `pm grant com.l0rdd.pensieve android.permission.WRITE_SECURE_SETTINGS`, once.
 */
class AndroidGlobalSettingsDataSource(private val context: Context) : GlobalSettingsDataSource {

    override fun read(key: String): String? = Settings.Global.getString(context.contentResolver, key)

    override fun write(key: String, value: String): Boolean =
        runCatching { Settings.Global.putString(context.contentResolver, key, value) }.getOrDefault(false)
}
