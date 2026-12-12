package com.xflux.guardian

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

private val Background = Color(0xFF071426)
private val Panel = Color(0xFF10243B)
private val Accent = Color(0xFF2684FF)
private val TextMain = Color(0xFFF4F8FF)

class MainActivity : ComponentActivity() {
    private var revision by mutableIntStateOf(0)
    private val permissionRequest = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { revision++ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Background, surface = Panel, onBackground = TextMain, onSurface = TextMain)) {
                val active = EventStore.enabled(this)
                val events = remember(revision) { EventStore.recent(this) }
                Surface(Modifier.fillMaxSize(), color = Background) {
                    LazyColumn(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        item {
                            Text("XFLUX", color = Accent, fontWeight = FontWeight.Black)
                            Text("GUARDIAN", style = MaterialTheme.typography.headlineLarge, color = TextMain, fontWeight = FontWeight.ExtraBold)
                            Text("Proteção inteligente do dispositivo", color = Color(0xFF9FB2C9))
                        }
                        item {
                            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                                Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(if (active) "PROTEÇÃO ATIVA" else "PROTEÇÃO DESATIVADA", color = if (active) Color(0xFF38D996) else Color(0xFFFF7777), fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(8.dp))
                                    Text(if (active) "Monitoramento em execução" else "Ative para começar a registrar eventos", color = TextMain)
                                    Spacer(Modifier.height(16.dp))
                                    Button(onClick = { toggle(!active) }, modifier = Modifier.fillMaxWidth()) { Text(if (active) "DESATIVAR PROTEÇÃO" else "ATIVAR PROTEÇÃO") }
                                    TextButton(onClick = { requestPermissions() }) { Text("Conferir permissões") }
                                }
                            }
                        }
                        item {
                            Text("RECURSOS INICIAIS", color = Accent, fontWeight = FontWeight.Bold)
                            Text("• Registro de alterações no estado do SIM\n• Registro de reinicialização\n• Serviço de proteção com notificação\n• Captura da última localização disponível\n• Histórico local de eventos", color = TextMain)
                        }
                        item { Text("HISTÓRICO DE EVENTOS", color = Accent, fontWeight = FontWeight.Bold) }
                        if (events.isEmpty()) item { Text("Nenhum evento registrado.", color = Color(0xFF9FB2C9)) }
                        else items(events) { event -> Card(colors = CardDefaults.cardColors(containerColor = Panel)) { Text(event, Modifier.fillMaxWidth().padding(12.dp), color = TextMain) } }
                        item { Text("A localização depende das permissões e disponibilidade do aparelho. O Android pode limitar serviços em segundo plano.", color = Color(0xFF8298B2), style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
        }
    }

    private fun requestPermissions() {
        val list = mutableListOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.READ_PHONE_STATE)
        if (Build.VERSION.SDK_INT >= 33) list.add(Manifest.permission.POST_NOTIFICATIONS)
        permissionRequest.launch(list.toTypedArray())
    }

    private fun toggle(enable: Boolean) {
        val locationGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (enable && !locationGranted) { requestPermissions(); return }
        EventStore.setEnabled(this, enable)
        if (enable) {
            EventStore.add(this, "PROTEÇÃO", "Proteção ativada pelo usuário")
            try { ContextCompat.startForegroundService(this, Intent(this, GuardianService::class.java)) } catch (_: Exception) { }
        } else {
            stopService(Intent(this, GuardianService::class.java))
            EventStore.add(this, "PROTEÇÃO", "Proteção desativada pelo usuário")
        }
        revision++
    }
}