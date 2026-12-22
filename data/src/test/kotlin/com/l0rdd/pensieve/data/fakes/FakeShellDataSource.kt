package com.l0rdd.pensieve.data.fakes

import com.l0rdd.pensieve.data.datasources.ShellDataSource

/** Remembers the commands it ran. */
class FakeShellDataSource : ShellDataSource {
    val commands = mutableListOf<String>()
    override fun run(command: String): String { commands += command; return "" }
}
