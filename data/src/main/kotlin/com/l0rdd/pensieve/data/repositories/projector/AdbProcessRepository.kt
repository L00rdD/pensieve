package com.l0rdd.pensieve.data.repositories.projector

import com.l0rdd.pensieve.data.datasources.ShellDataSource
import com.l0rdd.pensieve.domain.entities.apps.AppId
import com.l0rdd.pensieve.domain.repositories.ProcessRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** [ProcessRepository] on the projector's shell: one `am force-stop` per app, in one command. */
class AdbProcessRepository(private val shell: ShellDataSource) : ProcessRepository {

    override suspend fun stop(apps: List<AppId>) {
        val packages = apps.map { it.value }.filter { PACKAGE.matches(it) }  // nothing else reaches the shell
        if (packages.isEmpty()) return
        withContext(Dispatchers.IO) { shell.run(packages.joinToString("; ") { "am force-stop $it" }) }
    }

    private companion object {
        val PACKAGE = Regex("""[A-Za-z0-9_]+(\.[A-Za-z0-9_]+)+""")
    }
}
