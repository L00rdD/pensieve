package com.l0rdd.pensieve.data.datasources

import android.content.Context
import android.media.AudioManager

/** [AudioDataSource] on the AudioManager: the stream in use, with the system's volume bar shown, as the keys do. */
class AndroidAudioDataSource(private val context: Context) : AudioDataSource {
    private val audio: AudioManager? get() = context.getSystemService(AudioManager::class.java)

    override fun louder() { audio?.adjustVolume(AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI) }

    override fun quieter() { audio?.adjustVolume(AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI) }

    override fun toggleMute() { audio?.adjustVolume(AudioManager.ADJUST_TOGGLE_MUTE, AudioManager.FLAG_SHOW_UI) }
}
