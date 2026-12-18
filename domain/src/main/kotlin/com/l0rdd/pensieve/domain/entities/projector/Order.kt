package com.l0rdd.pensieve.domain.entities.projector

import com.l0rdd.pensieve.domain.entities.apps.AppId

/** An order from the hub for the projector, which the launcher does itself when it can, with no adb. */
sealed interface Order {
    /** A key of the remote, by its Android name without `KEYCODE_` (`DPAD_UP`, `BACK`, `VOLUME_UP`...). */
    data class Key(val name: String) : Order

    /** Open [app], or the home screen when null. */
    data class Open(val app: AppId?) : Order

    /** A tap on the screen, [x] and [y] from 0 to 1 across it, from the top left. */
    data class Tap(val x: Float, val y: Float) : Order
}
