package com.xflux.guardian

import android.app.*
import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat

class GuardianService : Service() {
    companion object {
        const val ACTION_EVENT = "com.xflux.guardian.EVENT"
        private const val CHANNEL = "guardian"
        private const val ID = 701
    }

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL, "Proteção Guardian", NotificationManager.IMPORTANCE_LOW)
            )
        }
        startForeground(ID, notice("Proteção ativa"))
        snapshot("Proteção iniciada ou retomada")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_EVENT) {
            snapshot("Evento suspeito: alteração do SIM")
            getSystemService(NotificationManager::class.java).notify(ID, notice("Alteração no SIM registrada"))
        }
        return START_STICKY
    }

    private fun notice(message: String) = NotificationCompat.Builder(this, CHANNEL)
        .setSmallIcon(android.R.drawable.ic_lock_lock)
        .setContentTitle("XFLUX Guardian")
        .setContentText(message)
        .setOngoing(true)
        .build()

    private fun snapshot(reason: String) {
        try {
            val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val loc: Location? = lm.getProviders(true)
                .mapNotNull { provider ->
                    try { lm.getLastKnownLocation(provider) } catch (_: SecurityException) { null }
                }
                .maxByOrNull { it.time }

            if (loc == null) {
                EventStore.add(this, "LOCALIZAÇÃO", "$reason • posição indisponível")
            } else {
                // Keep the fix timestamp separate from the event timestamp.
                EventStore.add(
                    this,
                    "LOCALIZAÇÃO",
                    "$reason • última posição conhecida",
                    loc.latitude,
                    loc.longitude,
                    if (loc.hasAccuracy()) loc.accuracy else null,
                    loc.time,
                    loc.provider
                )
            }
        } catch (_: Exception) {
            EventStore.add(this, "LOCALIZAÇÃO", "$reason • sem permissão ou posição")
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
