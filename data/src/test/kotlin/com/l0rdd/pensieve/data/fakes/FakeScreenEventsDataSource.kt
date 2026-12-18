package com.l0rdd.pensieve.data.fakes

import com.l0rdd.pensieve.data.datasources.ScreenEventsDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow

/** A screen on or off at the start, then the given actions. */
class FakeScreenEventsDataSource(private val interactive: Boolean, private val actions: List<String> = emptyList()) : ScreenEventsDataSource {
    override fun interactive(): Boolean = interactive
    override fun events(): Flow<String> = actions.asFlow()
}
