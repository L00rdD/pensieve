package com.l0rdd.pensieve.data.datasources

/** A shell on the projector with adb's rights, more than an app's: it may stop other apps. */
interface ShellDataSource {
    /** Runs [command] and returns what it printed; throws when the shell cannot be reached. */
    fun run(command: String): String
}
