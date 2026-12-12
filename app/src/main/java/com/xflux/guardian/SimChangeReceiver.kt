package com.xflux.guardian

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class SimChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (!EventStore.enabled(context)) return
        // Android's SIM_STATE_CHANGED broadcast exposes the state as the "ss" extra.
        // Avoid TelephonyManager.EXTRA_SIM_STATE, which is not available in the SDK.
        val state = intent.getStringExtra("ss") ?: "UNKNOWN"
        val previous = EventStore.sim(context)
        EventStore.setSim(context, state)
        if (previous != null && previous != state) {
            EventStore.add(context, "SIM", "Mudança de estado: $previous → $state")
            try {
                context.startForegroundService(
                    Intent(context, GuardianService::class.java).setAction(GuardianService.ACTION_EVENT)
                )
            } catch (_: Exception) { }
        } else if (previous == null) {
            EventStore.add(context, "SIM", "Estado inicial observado: $state")
        }
    }
}
