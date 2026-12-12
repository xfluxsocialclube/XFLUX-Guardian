package com.xflux.guardian

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager

class SimChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (!EventStore.enabled(context)) return
        val state = intent.getStringExtra("ss") ?: intent.getStringExtra(TelephonyManager.EXTRA_SIM_STATE) ?: "UNKNOWN"
        val previous = EventStore.sim(context)
        EventStore.setSim(context, state)
        if (previous != null && previous != state) {
            EventStore.add(context, "SIM", "Mudança de estado: $previous → $state")
            try { context.startForegroundService(Intent(context, GuardianService::class.java).setAction(GuardianService.ACTION_EVENT)) } catch (_: Exception) { }
        } else if (previous == null) EventStore.add(context, "SIM", "Estado inicial observado: $state")
    }
}