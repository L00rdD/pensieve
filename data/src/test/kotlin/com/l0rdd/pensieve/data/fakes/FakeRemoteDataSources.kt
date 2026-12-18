package com.l0rdd.pensieve.data.fakes

import com.l0rdd.pensieve.data.datasources.AccessibilityActionsDataSource
import com.l0rdd.pensieve.data.datasources.AccessibilityActionsDataSource.Action
import com.l0rdd.pensieve.data.datasources.AudioDataSource
import com.l0rdd.pensieve.data.datasources.GlobalSettingsDataSource

/** Remembers the actions and taps; has none of [missing], as an older Android. */
class FakeAccessibilityActionsDataSource(private val missing: Set<Action> = emptySet()) : AccessibilityActionsDataSource {
    val performed = mutableListOf<Action>()
    val taps = mutableListOf<Pair<Float, Float>>()
    override fun perform(action: Action): Boolean { performed += action; return action !in missing }
    override fun tap(x: Float, y: Float): Boolean { taps += x to y; return true }
}

/** Remembers the volume moves. */
class FakeAudioDataSource : AudioDataSource {
    val moves = mutableListOf<String>()
    override fun louder() { moves += "louder" }
    override fun quieter() { moves += "quieter" }
    override fun toggleMute() { moves += "mute" }
}

/** A settings table in a map; writes refused when [writable] is false, as without the permission. */
class FakeGlobalSettingsDataSource(val values: MutableMap<String, String> = mutableMapOf(), var writable: Boolean = true) : GlobalSettingsDataSource {
    override fun read(key: String): String? = values[key]
    override fun write(key: String, value: String): Boolean { if (writable) values[key] = value; return writable }
}
