package de.jozo.tankdisponent.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import de.jozo.tankdisponent.engine.Engine
import de.jozo.tankdisponent.ui.AuswahlChip
import de.jozo.tankdisponent.ui.GameViewModel

@Composable
fun MenuScreen(vm: GameViewModel, nav: NavController) {
    vm.tick.collectAsState().value
    val g = vm.game ?: return
    var neuDialog by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            "TANKSTELLEN DISPONENT",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Schleswig-Holstein · Depot Hemmingstedt",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(16.dp))

        // Zeit & Geschwindigkeit
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text(
                    Engine.zeitText(g.minuten),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AuswahlChip("Pause", vm.speed == 0, { vm.speed = 0 })
                    AuswahlChip("1×", vm.speed == 1, { vm.speed = 1 })
                    AuswahlChip("10×", vm.speed == 10, { vm.speed = 10 })
                    AuswahlChip("60×", vm.speed == 60, { vm.speed = 60 })
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        // Warnungen aus Maro
        var kritisch = 0
        var bald = 0
        for (st in g.stationen) {
            for (t in st.tanks) {
                val h = Engine.reichweiteStunden(st, t, g.minuten)
                if (h < 24.0) kritisch++ else if (h < 48.0) bald++
            }
        }
        if (kritisch > 0 || bald > 0) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    if (kritisch > 0) {
                        Text(
                            "⛔ $kritisch Tank(s) KRITISCH (< 24 h)",
                            color = Color(0xFFEF4444),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (bald > 0) {
                        Text(
                            "⚠ $bald Tank(s) bald liefern (< 48 h)",
                            color = Color(0xFFF97316)
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        MenuButton("📊  Maro Dashboard") { nav.navigate("maro") }
        MenuButton("🗺  Tankstellenkarte") { nav.navigate("karte") }
        MenuButton("🚚  Fahrerübersicht") { nav.navigate("fahrer") }
        MenuButton("🗓  Tourplanung") { nav.navigate("tourplanung") }
        MenuButton("📈  Statistiken") { nav.navigate("statistik") }

        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = { neuDialog = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Neues Spiel starten")
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "Letzte Ereignisse",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        val letzte = g.ereignisse.takeLast(6).reversed()
        if (letzte.isEmpty()) {
            Text("Keine Ereignisse.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        } else {
            for (e in letzte) {
                Text(
                    "${Engine.kurzZeit(e.zeit)} – ${e.text}",
                    color = if (e.warnung) Color(0xFFF97316) else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }

    if (neuDialog) {
        AlertDialog(
            onDismissRequest = { neuDialog = false },
            title = { Text("Neues Spiel?") },
            text = { Text("Der aktuelle Spielstand wird überschrieben.") },
            confirmButton = {
                TextButton(onClick = {
                    neuDialog = false
                    vm.neuesSpiel()
                }) { Text("Ja, neu starten") }
            },
            dismissButton = {
                TextButton(onClick = { neuDialog = false }) { Text("Abbrechen") }
            }
        )
    }
}

@Composable
private fun MenuButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(text, fontSize = 15.sp)
    }
}
