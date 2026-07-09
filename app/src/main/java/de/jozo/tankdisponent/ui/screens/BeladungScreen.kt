package de.jozo.tankdisponent.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import de.jozo.tankdisponent.data.Kammer
import de.jozo.tankdisponent.data.Produkt
import de.jozo.tankdisponent.data.Tour
import de.jozo.tankdisponent.engine.Engine
import de.jozo.tankdisponent.ui.AuswahlChip
import de.jozo.tankdisponent.ui.GameViewModel
import de.jozo.tankdisponent.ui.Kopf
import de.jozo.tankdisponent.ui.fmt

@Composable
fun BeladungScreen(vm: GameViewModel, tourId: Int, nav: NavController) {
    vm.tick.collectAsState().value
    val g = vm.game ?: return
    val tour = g.touren.firstOrNull { it.id == tourId }
    if (tour == null) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Kopf("Beladeplanung", nav)
            Text("Tour nicht gefunden.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }
    val f = g.fahrer.first { it.id == tour.fahrerId }
    var fehler by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Kopf("Beladeplanung – Tour ${tour.id}", nav)
        Text(
            "${f.name} · ${tour.gesellschaft.anzeige}",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(8.dp))

        // Stops mit freien Kapazitäten
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text("Geplante Stops:", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                for ((i, sid) in tour.stopIds.withIndex()) {
                    val st = Engine.station(g, sid)
                    Text(
                        "${i + 1}. ${st.name}",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    for (t in st.tanks) {
                        val frei = (t.kapazitaet * 0.95 - t.fuellstand).coerceAtLeast(0.0)
                        Text(
                            "   ${t.produkt.kurz}: ${fmt(t.fuellstand)} l · nimmt max. ${fmt(frei)} l auf",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        for (k in f.kammern) {
            KammerCard(vm, tour, k) { fehler = it }
            Spacer(Modifier.height(8.dp))
        }

        if (fehler != null) {
            Text(
                "⛔ $fehler",
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        Spacer(Modifier.height(8.dp))
        val gesamt = f.kammern.sumOf { it.menge }
        Text(
            "Gesamt beladen: ${fmt(gesamt)} l von 40.700 l",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))

        Button(
            onClick = {
                val e = vm.starteTour(tour.id)
                fehler = e
                if (e == null) {
                    nav.popBackStack("menu", false)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("🚚 Tour starten")
        }
        OutlinedButton(
            onClick = {
                vm.verwerfeTour(tour.id)
                nav.popBackStack()
            },
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
        ) {
            Text("Tour verwerfen")
        }
    }
}

@Composable
private fun KammerCard(vm: GameViewModel, tour: Tour, k: Kammer, onFehler: (String?) -> Unit) {
    val g = vm.game ?: return
    val istRest = k.geladen && k.menge > 0.5

    var prod by remember(k.nr, tour.id) { mutableStateOf(k.produkt) }
    var mengeText by remember(k.nr, tour.id) {
        mutableStateOf(if (k.menge > 0.5) k.menge.toInt().toString() else "")
    }
    var ziel by remember(k.nr, tour.id) { mutableIntStateOf(k.zielStopIndex) }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row {
                Text(
                    "Kammer K${k.nr}",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "max. ${fmt(k.kapazitaet.toDouble())} l",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            }

            if (istRest) {
                Text(
                    "Restware: ${fmt(k.menge)} l ${k.produkt?.anzeige} (${k.gesellschaft?.anzeige}) – nur Abladestelle wählbar",
                    color = Color(0xFFF97316),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Spacer(Modifier.height(6.dp))
                Text("Produkt:", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                    for (p in Produkt.entries) {
                        AuswahlChip(p.kurz, prod == p, { prod = p })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = mengeText,
                        onValueChange = { neu -> mengeText = neu.filter { it.isDigit() }.take(5) },
                        label = { Text("Liter") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = { mengeText = k.kapazitaet.toString() }) {
                        Text("Voll")
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text("Abladen bei:", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            Column(Modifier.padding(top = 4.dp)) {
                for ((i, sid) in tour.stopIds.withIndex()) {
                    val st = Engine.station(g, sid)
                    Row(Modifier.padding(vertical = 2.dp)) {
                        AuswahlChip(
                            "${i + 1}. ${st.name.take(22)}",
                            ziel == i,
                            { ziel = if (ziel == i) -1 else i }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val menge = mengeText.toIntOrNull() ?: 0
                    val e = if (istRest) {
                        vm.setzeKammer(tour.id, k.nr, k.produkt, k.menge.toInt(), ziel)
                    } else {
                        vm.setzeKammer(tour.id, k.nr, prod, menge, ziel)
                    }
                    onFehler(e)
                }) {
                    Text("Speichern", fontSize = 13.sp)
                }
                if (!istRest) {
                    OutlinedButton(onClick = {
                        prod = null
                        mengeText = ""
                        ziel = -1
                        vm.setzeKammer(tour.id, k.nr, null, 0, -1)
                        onFehler(null)
                    }) {
                        Text("Leeren", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
