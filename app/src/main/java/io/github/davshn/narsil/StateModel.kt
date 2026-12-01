package io.github.davshn.narsil

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

// What the band keeps of the states the mod sends to <topic>-estado, as the band's lib/state.js receive does:
// the newest state, opened first when sealed, or a mark that the key could not open it. Anyone who knows the topic
// can publish on it, so a state is refused when it lacks the seal the key asks for or says it is from later than now,
// and only what the band can draw safely is kept of it.
object StateModel {
    private const val CLOCK_SKEW_SECONDS = 300.0
    private val COLOR = Regex("^#[0-9A-Fa-f]{3,8}$")

    fun empty(): JSONObject = JSONObject().put("state", JSONObject.NULL).put("isSealed", false)

    fun receive(model: JSONObject, raw: JSONObject, key: String?, now: Double = System.currentTimeMillis() / 1000.0): JSONObject {
        if (raw.optString("event") != "message") return model
        if (Seal.lacksSeal(key, raw)) return model
        val m = Seal.unseal(key, raw)
        if (m.optBoolean("sealed")) return JSONObject(model.toString()).put("isSealed", true)
        val state = try {
            JSONObject(m.optString("message"))
        } catch (_: JSONException) {
            return model
        }
        val latest = now + CLOCK_SKEW_SECONDS
        val at = state.optDouble("at", 0.0)
        if (at > latest) return model
        val kept = model.optJSONObject("state")?.optDouble("at", 0.0)?.takeIf { it <= latest } ?: 0.0
        if (kept > at) return model
        return JSONObject().put("state", drawable(state)).put("isSealed", false)
    }

    // The band puts a row's color in a style and loads the art as a picture: neither takes what the topic sends as it
    // comes, and a row that is not one is left out.
    private fun drawable(state: JSONObject): JSONObject {
        if (state.has("art") && !Links.isArt(state.optString("art"))) state.remove("art")
        for (name in listOf("usage", "sessions")) {
            val rows = state.optJSONArray(name) ?: continue
            state.put(name, JSONArray((0 until rows.length()).mapNotNull { rows.optJSONObject(it) }))
        }
        val usage = state.optJSONArray("usage") ?: return state
        for (i in 0 until usage.length()) {
            val row = usage.getJSONObject(i)
            if (row.has("color") && !COLOR.matches(row.optString("color"))) row.remove("color")
        }
        return state
    }
}
