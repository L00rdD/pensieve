package com.l0rdd.pensieve.data.models

/**
 * One of Android's TV inputs: its id, its label (the user's own first, [renamed] when it is), and what Android
 * says of it. An HDMI-CEC device (a console) is an input of its own, its [parent] the port it is plugged into.
 */
data class TvInputModel(
    val id: String,
    val label: String,
    val hdmi: Boolean,
    val hidden: Boolean,
    val state: Int,
    val parent: String? = null,
    val renamed: Boolean = false,
) {
    companion object {
        /** TvInputManager.INPUT_STATE_CONNECTED: something is plugged in and sends a picture. */
        const val CONNECTED = 0
    }
}
