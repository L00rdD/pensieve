package com.l0rdd.pensieve.data.datasources

/** What an accessibility service may do to the projector in anyone's place: a few global actions, and taps. */
interface AccessibilityActionsDataSource {
    /** The global actions the service can perform, those of the remote's keys. */
    enum class Action { HOME, BACK, DPAD_UP, DPAD_DOWN, DPAD_LEFT, DPAD_RIGHT, DPAD_CENTER, PLAY_PAUSE }

    /** Performs [action]; false when this Android does not have it, or the system refused. */
    fun perform(action: Action): Boolean

    /** Taps the screen at [x], [y], from 0 to 1 across it, from the top left. */
    fun tap(x: Float, y: Float): Boolean
}
