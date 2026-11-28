package com.l0rdd.pensieve.data.repositories.sources

import com.l0rdd.pensieve.data.datasources.TvInputsDataSource
import com.l0rdd.pensieve.data.models.TvInputModel
import com.l0rdd.pensieve.domain.entities.sources.Source
import com.l0rdd.pensieve.domain.repositories.SourceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

/**
 * The projector's HDMI ports, as Android's TV inputs tell them; the hidden ones left out. A console speaking
 * HDMI-CEC is an input of its own under its port: it lends the port its name, unless the user renamed the port.
 */
class TvInputSourceRepository(private val inputs: TvInputsDataSource) : SourceRepository {

    override fun observeSources(): Flow<List<Source>> = inputs.changes().map { sources(inputs.query()) }.flowOn(Dispatchers.IO)

    override suspend fun open(id: String) { inputs.play(id) }

    private fun sources(all: List<TvInputModel>): List<Source> {
        val hdmi = all.filter { it.hdmi }
        val ids = hdmi.map { it.id }.toSet()
        val devices = hdmi.filter { it.parent in ids }.groupBy { it.parent }
        return hdmi.filter { it.parent !in ids && !it.hidden }.map { port ->
            val plugged = devices[port.id].orEmpty()
            val name = plugged.firstOrNull()?.label?.takeUnless { port.renamed } ?: port.label
            Source(port.id, name, (plugged + port).any { it.state == TvInputModel.CONNECTED })
        }
    }
}
