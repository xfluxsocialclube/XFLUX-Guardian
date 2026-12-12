package com.xflux.guardian

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.DateFormat
import java.util.Date

object EventStore {
    private const val PREF = "guardian_store"
    private const val EVENTS = "events"
    private const val ENABLED = "enabled"
    private const val SIM = "sim_state"

    fun enabled(c: Context) = c.getSharedPreferences(PREF, 0).getBoolean(ENABLED, false)
    fun setEnabled(c: Context, value: Boolean) { c.getSharedPreferences(PREF, 0).edit().putBoolean(ENABLED, value).apply() }
    fun sim(c: Context) = c.getSharedPreferences(PREF, 0).getString(SIM, null)
    fun setSim(c: Context, value: String) { c.getSharedPreferences(PREF, 0).edit().putString(SIM, value).apply() }

    fun add(c: Context, type: String, detail: String, lat: Double? = null, lon: Double? = null) {
        val p = c.getSharedPreferences(PREF, 0)
        val a = try { JSONArray(p.getString(EVENTS, "[]")) } catch (_: Exception) { JSONArray() }
        val o = JSONObject().put("type", type).put("detail", detail).put("time", System.currentTimeMillis())
        if (lat != null && lon != null) o.put("lat", lat).put("lon", lon)
        a.put(o)
        while (a.length() > 100) a.remove(0)
        p.edit().putString(EVENTS, a.toString()).apply()
    }

    fun recent(c: Context): List<String> {
        val a = try { JSONArray(c.getSharedPreferences(PREF, 0).getString(EVENTS, "[]")) } catch (_: Exception) { JSONArray() }
        return (0 until a.length()).toList().reversed().take(15).map { i ->
            val o = a.getJSONObject(i)
            DateFormat.getDateTimeInstance().format(Date(o.optLong("time"))) + " • " + o.optString("type") + ": " + o.optString("detail")
        }
    }
}