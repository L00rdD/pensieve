package com.l0rdd.pensieve.data.repositories.projector

import com.l0rdd.pensieve.data.fakes.FakeHttpDataSource
import com.l0rdd.pensieve.domain.entities.apps.AppId
import com.l0rdd.pensieve.domain.entities.projector.Heartbeat
import com.l0rdd.pensieve.domain.entities.projector.Wakefulness
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class HubProjectorRepositoryTest {
    private val hub = "http://hub"
    private val heartbeat = "$hub/api/projectors/projector/heartbeat"

    private fun repository(http: FakeHttpDataSource) = HubProjectorRepository(http, hub, "projector", "com.l0rdd.pensieve")

    @Test
    fun `the apps to close go to the hub in one order`() = runTest {
        val http = FakeHttpDataSource()
        repository(http).close(listOf(AppId("com.netflix.ninja"), AppId("org.videolan.vlc")))
        assertEquals(listOf("$hub/api/projectors/projector" to """{"close": ["com.netflix.ninja", "org.videolan.vlc"]}"""), http.posted)
    }

    @Test
    fun `no app, no order`() = runTest {
        val http = FakeHttpDataSource()
        repository(http).close(emptyList())
        assertEquals(emptyList<Pair<String, String>>(), http.posted)
    }

    @Test
    fun `a heartbeat says on and the app in front, in the hub's words`() = runTest {
        val http = FakeHttpDataSource()
        val repository = repository(http)
        repository.beat(Heartbeat(Wakefulness.AWAKE, AppId("com.netflix.ninja")))
        repository.beat(Heartbeat(Wakefulness.AWAKE, AppId("com.l0rdd.pensieve")))
        repository.beat(Heartbeat(Wakefulness.DREAMING, AppId("com.netflix.ninja")))
        repository.beat(Heartbeat(Wakefulness.AWAKE, null))
        repository.beat(Heartbeat(Wakefulness.ASLEEP, AppId("com.netflix.ninja")))
        assertEquals(
            listOf(
                heartbeat to """{"on": true, "app": "com.netflix.ninja"}""",
                heartbeat to """{"on": true, "app": "home"}""",
                heartbeat to """{"on": true, "app": "screensaver"}""",
                heartbeat to """{"on": true, "app": null}""",
                heartbeat to """{"on": false, "app": null}""",
            ),
            http.posted,
        )
    }
}
