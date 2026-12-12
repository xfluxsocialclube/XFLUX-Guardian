package com.xflux.guardian

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.DateFormat
import java.util.Date
import java.util.Locale

object EventStore {
    private const val PREF = "guardian_store"
    private const val EVENTS = "events"
    private const val ENABLED = "enabled"
    private const val SIM = "sim_state"

    fun enabled(c: Context) = c.getSharedPreferences(PREF, 0).getBoolean(ENABLED, false)
    fun setEnabled(c: Context, value: Boolean) { c.getSharedPreferences(PREF, 0).edit().putBoolean(ENABLED, value).apply() }
    fun sim(c: Context) = c.getSharedPreferences(PREF, 0).getString(SIM, null)
    fun setSim(c: Context, value: String) { c.getSharedPreferences(PREF, 0).edit().putString(SIM, value).apply() }

    fun add(
        c: Context,
        type: String,
        detail: String,
        lat: Double? = null,
        lon: Double? = null,
        accuracyMeters: Float? = null,
        fixTime: Long? = null,
        provider: String? = null
    ) {
        val p = c.getSharedPreferences(PREF, 0)
        val a = try { JSONArray(p.getString(EVENTS, "[]")) } catch (_: Exception) { JSONArray() }
        val o = JSONObject().put("type", type).put("detail", detail).put("time", System.currentTimeMillis())
        if (lat != null && lon != null) {
            o.put("lat", lat).put("lon", lon)
            if (accuracyMeters != null) o.put("accuracy", accuracyMeters.toDouble())
            if (fixTime != null) o.put("fixTime", fixTime)
            if (!provider.isNullOrBlank()) o.put("provider", provider)
        }
        a.put(o)
        while (a.length() > 100) a.remove(0)
        p.edit().putString(EVENTS, a.toString()).apply()
    }

    fun recent(c: Context): List<String> {
        val a = try { JSONArray(c.getSharedPreferences(PREF, 0).getString(EVENTS, "[]")) } catch (_: Exception) { JSONArray() }
        return (0 until a.length()).toList().reversed().take(15).map { i ->
            val o = a.getJSONObject(i)
            val eventTime = DateFormat.getDateTimeInstance().format(Date(o.optLong("time")))
            val base = "$eventTime • ${o.optString("type")}: ${o.optString("detail")}"
            if (!o.has("lat") || !o.has("lon")) base
            else {
                val coords = String.format(Locale.US, "%.6f, %.6f", o.getDouble("lat"), o.getDouble("lon"))
                val accuracy = if (o.has("accuracy")) " • precisão estimada ±${o.getDouble("accuracy").toInt()} m" else ""
                val fix = if (o.has("fixTime")) {
                    val fixTime = o.optLong("fixTime")
                    val ageMinutes = ((System.currentTimeMillis() - fixTime).coerceAtLeast(0L) / 60_000L)
                    val age = when {
                        ageMinutes < 1 -> "menos de 1 min"
                        ageMinutes < 60 -> "$ageMinutes min"
                        else -> "${ageMinutes / 60} h ${ageMinutes % 60} min"
                    }
                    " • posição obtida: ${DateFormat.getDateTimeInstance().format(Date(fixTime))} (há $age)"
                } else ""
                val provider = o.optString("provider").takeIf { it.isNotBlank() }?.let { " • fonte: $it" } ?: ""
                "$base\nGPS: $coords$accuracy$fix$provider"
            }
        }
    }
}
