package com.l0rdd.pensieve.data.repositories.projector

import com.l0rdd.pensieve.data.datasources.ScreenEventsDataSource
import com.l0rdd.pensieve.domain.entities.projector.Wakefulness
import com.l0rdd.pensieve.domain.repositories.WakefulnessRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.mapNotNull

/**
 * [WakefulnessRepository] on the system's screen events. The screen on at the start counts as
 * awake: nothing says whether it dreams until the dream ends or another starts, and a dream
 * projects all the same. Dreams end just before sleep: an awake then asleep, both told.
 */
class ScreenEventsWakefulnessRepository(private val screen: ScreenEventsDataSource) : WakefulnessRepository {

    override fun observe(): Flow<Wakefulness> = flow {
        emit(if (screen.interactive()) Wakefulness.AWAKE else Wakefulness.ASLEEP)
        emitAll(screen.events().mapNotNull(::wakefulnessOf))
    }.distinctUntilChanged()

    private fun wakefulnessOf(action: String): Wakefulness? = when (action) {
        SCREEN_ON, DREAMING_STOPPED -> Wakefulness.AWAKE
        DREAMING_STARTED -> Wakefulness.DREAMING
        SCREEN_OFF -> Wakefulness.ASLEEP
        else -> null
    }

    private companion object {
        // Intent.ACTION_*: spelled out, the data layer's tests run without Android
        const val SCREEN_ON = "android.intent.action.SCREEN_ON"
        const val SCREEN_OFF = "android.intent.action.SCREEN_OFF"
        const val DREAMING_STARTED = "android.intent.action.DREAMING_STARTED"
        const val DREAMING_STOPPED = "android.intent.action.DREAMING_STOPPED"
    }
}
