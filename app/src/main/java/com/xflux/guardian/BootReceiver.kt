package com.xflux.guardian

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED && EventStore.enabled(context)) {
            EventStore.add(context, "SISTEMA", "Aparelho reiniciado")
            try { context.startForegroundService(Intent(context, GuardianService::class.java)) } catch (_: Exception) { }
        }
    }
}