package com.l0rdd.pensieve.data.repositories.projector

import com.l0rdd.pensieve.data.datasources.HttpDataSource
import com.l0rdd.pensieve.domain.entities.apps.AppId
import com.l0rdd.pensieve.domain.entities.projector.Heartbeat
import com.l0rdd.pensieve.domain.entities.projector.Wakefulness
import com.l0rdd.pensieve.domain.repositories.ProjectorRepository

/**
 * The projector through the bifrost hub ([hubUrl]), which drives it over adb: it force-stops the
 * apps, and refuses to stop the projector's own ones (the vital process, its maker's services).
 * A heartbeat tells the hub what its own look over adb would: on or off, and the app in front in
 * the hub's words, `home` for this launcher ([homePackage]) and `screensaver` while dreaming.
 */
class HubProjectorRepository(
    private val http: HttpDataSource,
    private val hubUrl: String,
    private val projectorId: String,
    private val homePackage: String,
) : ProjectorRepository {

    override suspend fun close(apps: List<AppId>) {
        if (apps.isEmpty()) return
        http.postJson("$hubUrl/api/projectors/$projectorId", """{"close": [${apps.joinToString { "\"${it.value}\"" }}]}""")
    }

    override suspend fun beat(heartbeat: Heartbeat) {
        val on = heartbeat.wakefulness != Wakefulness.ASLEEP
        http.postJson("$hubUrl/api/projectors/$projectorId/heartbeat", """{"on": $on, "app": ${appOf(heartbeat)}}""")
    }

    private fun appOf(heartbeat: Heartbeat): String {
        val inFront = heartbeat.inFront ?: return "null"
        return when {
            heartbeat.wakefulness == Wakefulness.ASLEEP -> "null"
            heartbeat.wakefulness == Wakefulness.DREAMING -> "\"screensaver\""
            inFront.value == homePackage -> "\"home\""
            else -> "\"${inFront.value}\""
        }
    }
}
