package com.l0rdd.pensieve.data.datasources

import android.content.Context
import dadb.AdbKeyPair
import dadb.Dadb
import java.io.File

/**
 * [ShellDataSource] on the projector's own adb, reached from inside at [host]:[port]: network
 * debugging, which the heartbeat keeps on. Pensieve is an adb client as the hub is, with its own
 * key in its files: the first connection asks on the projector's screen, allow it for good once.
 * One connection, kept; dropped on a failure, a new one at the next command.
 */
class AdbShellDataSource(
    context: Context,
    private val host: String = "127.0.0.1",
    private val port: Int = 5555,
) : ShellDataSource {
    private val privateKey = File(context.filesDir, "adbkey")
    private val publicKey = File(context.filesDir, "adbkey.pub")
    private var connection: Dadb? = null

    @Synchronized
    override fun run(command: String): String = try {
        val response = (connection ?: connect().also { connection = it }).shell(command)
        response.output + response.errorOutput
    } catch (e: Exception) {
        runCatching { connection?.close() }
        connection = null
        throw e
    }

    private fun connect(): Dadb {
        if (!privateKey.exists() || !publicKey.exists()) AdbKeyPair.generate(privateKey, publicKey)
        return Dadb.create(host, port, AdbKeyPair.read(privateKey, publicKey), CONNECT_TIMEOUT_MS, ANSWER_TIMEOUT_MS)
    }

    private companion object {
        const val CONNECT_TIMEOUT_MS = 5_000
        const val ANSWER_TIMEOUT_MS = 60_000  // the first time, the projector waits for someone to allow the key
    }
}
