package com.l0rdd.pensieve.data.repositories.projector

import com.l0rdd.pensieve.data.datasources.AccessibilityActionsDataSource
import com.l0rdd.pensieve.data.datasources.AccessibilityActionsDataSource.Action
import com.l0rdd.pensieve.data.datasources.AppsDataSource
import com.l0rdd.pensieve.data.datasources.AudioDataSource
import com.l0rdd.pensieve.domain.entities.projector.Order
import com.l0rdd.pensieve.domain.repositories.RemoteRepository

/**
 * [RemoteRepository] through the accessibility service ([actions]), the sound ([audio]) and the
 * apps ([apps]). A key it does not know is refused: the hub sends it over adb instead.
 */
class AccessibilityRemoteRepository(
    private val actions: AccessibilityActionsDataSource,
    private val audio: AudioDataSource,
    private val apps: AppsDataSource,
) : RemoteRepository {
    private val keys: Map<String, () -> Boolean> = mapOf(
        "HOME" to { actions.perform(Action.HOME) },
        "BACK" to { actions.perform(Action.BACK) },
        "DPAD_UP" to { actions.perform(Action.DPAD_UP) },
        "DPAD_DOWN" to { actions.perform(Action.DPAD_DOWN) },
        "DPAD_LEFT" to { actions.perform(Action.DPAD_LEFT) },
        "DPAD_RIGHT" to { actions.perform(Action.DPAD_RIGHT) },
        "DPAD_CENTER" to { actions.perform(Action.DPAD_CENTER) },
        "MEDIA_PLAY_PAUSE" to { actions.perform(Action.PLAY_PAUSE) },
        "VOLUME_UP" to { audio.louder(); true },
        "VOLUME_DOWN" to { audio.quieter(); true },
        "VOLUME_MUTE" to { audio.toggleMute(); true },
    )

    override suspend fun perform(order: Order): Boolean = when (order) {
        is Order.Key -> keys[order.name]?.invoke() ?: false
        is Order.Open -> order.app?.let { apps.launch(it.value); true } ?: actions.perform(Action.HOME)
        is Order.Tap -> actions.tap(order.x, order.y)
    }
}
