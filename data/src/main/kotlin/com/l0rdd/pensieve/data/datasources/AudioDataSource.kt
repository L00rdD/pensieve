package com.l0rdd.pensieve.data.datasources

/** The projector's sound, as its volume keys set it. */
interface AudioDataSource {
    fun louder()

    fun quieter()

    fun toggleMute()
}
