package com.l0rdd.pensieve.data.datasources

import kotlinx.coroutines.flow.Flow

/** The projector's screen as the system tells it: on or off now, and each event about it as it comes. */
interface ScreenEventsDataSource {
    /** Whether the screen is on right now: awake or dreaming, both project. */
    fun interactive(): Boolean

    /** Android's screen events, by their action name, until the collector leaves. */
    fun events(): Flow<String>
}
