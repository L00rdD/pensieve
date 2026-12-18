package com.l0rdd.pensieve.data.datasources

/** Android's global settings table (Settings.Global), read and written by key. */
interface GlobalSettingsDataSource {
    fun read(key: String): String?

    /** Writes [value] under [key]; false when the system refuses (WRITE_SECURE_SETTINGS not granted). */
    fun write(key: String, value: String): Boolean
}
