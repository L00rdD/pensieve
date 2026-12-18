package com.l0rdd.pensieve.data.models

import org.json.JSONArray
import org.json.JSONObject

/** One order of the hub's stream, as JSON: `{"key": "DPAD_UP"}`, `{"app": "home"}` or `{"tap": [0.5, 0.25]}`. */
data class OrderModel(val key: String? = null, val app: String? = null, val tap: Pair<Float, Float>? = null) {

    companion object {
        /** The order in [text], null when it is no order. */
        fun parse(text: String): OrderModel? {
            val json = runCatching { JSONObject(text) }.getOrNull() ?: return null
            val tap = json.optJSONArray("tap")?.takeIf { it.length() == 2 }?.let(::point)
            val model = OrderModel(json.optString("key").ifEmpty { null }, json.optString("app").ifEmpty { null }, tap)
            return model.takeIf { listOfNotNull(it.key, it.app, it.tap).size == 1 }
        }

        private fun point(array: JSONArray): Pair<Float, Float>? =
            runCatching { array.getDouble(0).toFloat() to array.getDouble(1).toFloat() }.getOrNull()
    }
}
