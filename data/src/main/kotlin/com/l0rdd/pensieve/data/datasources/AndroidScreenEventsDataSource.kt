package com.l0rdd.pensieve.data.datasources

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/** [ScreenEventsDataSource] on the PowerManager and the system's screen and dream broadcasts. */
class AndroidScreenEventsDataSource(private val context: Context) : ScreenEventsDataSource {

    override fun interactive(): Boolean = context.getSystemService(PowerManager::class.java)?.isInteractive ?: true

    override fun events(): Flow<String> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) { intent.action?.let(::trySend) }
        }
        val filter = IntentFilter().apply { ACTIONS.forEach(::addAction) }
        context.registerReceiver(receiver, filter)
        awaitClose { context.unregisterReceiver(receiver) }
    }

    private companion object {
        val ACTIONS = listOf(Intent.ACTION_SCREEN_ON, Intent.ACTION_SCREEN_OFF, Intent.ACTION_DREAMING_STARTED, Intent.ACTION_DREAMING_STOPPED)
    }
}
