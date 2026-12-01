package io.github.davshn.narsil

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// As the band's lib/state.js receive: what the band keeps of the states the mod sends to <topic>-estado.
class StateModelTest {
    private fun message(text: String) = JSONObject().put("event", "message").put("id", "x").put("message", text)

    @Test
    fun keepsTheState() {
        val model = StateModel.receive(StateModel.empty(), message("{\"at\":10,\"xp\":\"⭐ Nivel 2 · 5/10 XP\"}"), null)
        assertEquals(10, model.getJSONObject("state").getInt("at"))
        assertFalse(model.getBoolean("isSealed"))
    }

    @Test
    fun keepsTheNewerOfTwo() {
        val newer = StateModel.receive(StateModel.empty(), message("{\"at\":20}"), null)
        assertEquals(20, StateModel.receive(newer, message("{\"at\":10}"), null).getJSONObject("state").getInt("at"))
        assertEquals(30, StateModel.receive(newer, message("{\"at\":30}"), null).getJSONObject("state").getInt("at"))
    }

    @Test
    fun ignoresWhatIsNotAState() {
        val model = StateModel.empty()
        assertEquals(model.toString(), StateModel.receive(model, JSONObject().put("event", "keepalive"), null).toString())
        assertEquals(model.toString(), StateModel.receive(model, message("not json"), null).toString())
        assertEquals(model.toString(), StateModel.receive(model, message("7"), null).toString())
    }

    @Test
    fun marksASealedStateItCannotOpen() {
        val sealed = message("narsil1:AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA")
        val model = StateModel.receive(StateModel.empty(), sealed, "AAAA")
        assertTrue(model.getBoolean("isSealed"))
        assertTrue(model.isNull("state"))
    }

    @Test
    fun refusesAPlainStateOnceThereIsAKey() {
        val model = StateModel.empty()
        assertEquals(model.toString(), StateModel.receive(model, message("{\"at\":10}"), "AAAA").toString())
    }

    @Test
    fun refusesAStateFromTheFuture() {
        val model = StateModel.empty()
        assertEquals(model.toString(), StateModel.receive(model, message("{\"at\":5000}"), null, 1000.0).toString())
        assertEquals(1200, StateModel.receive(model, message("{\"at\":1200}"), null, 1000.0).getJSONObject("state").getInt("at"))
    }

    @Test
    fun aKeptStateFromTheFutureGivesWay() {
        val kept = JSONObject().put("state", JSONObject().put("at", 9e15)).put("isSealed", false)
        assertEquals(900, StateModel.receive(kept, message("{\"at\":900}"), null, 1000.0).getJSONObject("state").getInt("at"))
    }

    @Test
    fun keepsOnlyWhatTheBandCanDrawSafely() {
        val assets = "https://raw.githubusercontent.com/davshn/narsil-pet/main/assets/"
        val sent = JSONObject()
            .put("at", 10)
            .put("art", assets + "../../../../other/repo/main/a.png")
            .put(
                "usage",
                JSONArray()
                    .put(JSONObject.NULL)
                    .put(JSONObject().put("key", "ntfy").put("color", "url(https://example.com/x)"))
                    .put(JSONObject().put("key", "other").put("color", "#22B573")),
            )
            .put("sessions", JSONArray().put(7).put(JSONObject().put("cacheMinutes", 60)))
        val state = StateModel.receive(StateModel.empty(), message(sent.toString()), null).getJSONObject("state")
        assertFalse(state.has("art"))
        val usage = state.getJSONArray("usage")
        assertEquals(2, usage.length())
        assertFalse(usage.getJSONObject(0).has("color"))
        assertEquals("#22B573", usage.getJSONObject(1).getString("color"))
        assertEquals(1, state.getJSONArray("sessions").length())
    }

    @Test
    fun keepsNarsilsOwnArt() {
        val art = "https://raw.githubusercontent.com/davshn/narsil-pet/main/assets/etapa2/parada-oscuro.png"
        val sent = JSONObject().put("at", 10).put("art", art)
        val state = StateModel.receive(StateModel.empty(), message(sent.toString()), null).getJSONObject("state")
        assertEquals(art, state.getString("art"))
    }
}
