package de.jozo.tankdisponent.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import de.jozo.tankdisponent.engine.Engine
import de.jozo.tankdisponent.ui.Balken
import de.jozo.tankdisponent.ui.GameViewModel
import de.jozo.tankdisponent.ui.GesChip
import de.jozo.tankdisponent.ui.Kopf
import de.jozo.tankdisponent.ui.fmt
import de.jozo.tankdisponent.ui.prioFarbe
import de.jozo.tankdisponent.ui.prioText
import de.jozo.tankdisponent.ui.reichText

@Composable
fun StationScreen(vm: GameViewModel, id: Int, nav: NavController) {
    vm.tick.collectAsState().value
    val g = vm.game ?: return
    val st = g.stationen.firstOrNull { it.id == id }
    if (st == null) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Kopf("Tankstelle", nav)
            Text("Nicht gefunden.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    val km = Engine.distanzKm(
        de.jozo.tankdisponent.data.World.DEPOT_X,
        de.jozo.tankdisponent.data.World.DEPOT_Y,
        st.x, st.y
    )

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Kopf(st.name, nav)
        Row(verticalAlignment = Alignment.CenterVertically) {
            GesChip(st.gesellschaft)
            Spacer(Modifier.width(8.dp))
            Text(
                "${st.region} · ca. ${fmt(km)} km ab Depot",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp
            )
        }
        Spacer(Modifier.height(14.dp))

        for (t in st.tanks) {
            val h = Engine.reichweiteStunden(st, t, g.minuten)
            val verkauf = Engine.effektiverTagesverkauf(st, t, g.minuten)
            Card(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                Column(Modifier.padding(12.dp)) {
                    Row {
                        Text(
                            t.produkt.anzeige,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            prioText(h),
                            color = prioFarbe(h),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Balken(
                        anteil = (t.fuellstand / t.kapazitaet).toFloat(),
                        farbe = prioFarbe(h),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    InfoZeile("Füllstand", "${fmt(t.fuellstand)} / ${fmt(t.kapazitaet)} l")
                    InfoZeile("Reichweite", reichText(h))
                    InfoZeile("Verkauf heute (eff.)", "~${fmt(verkauf)} l/Tag")
                    val frei = (t.kapazitaet * 0.95 - t.fuellstand).coerceAtLeast(0.0)
                    InfoZeile("Aufnahmefähig (95 %)", "${fmt(frei)} l")
                }
            }
        }

        val fehlend = de.jozo.tankdisponent.data.Produkt.entries
            .filter { p -> st.tanks.none { it.produkt == p } }
        if (fehlend.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                "⚠ Keine Anlage für: ${fehlend.joinToString { it.anzeige }} – niemals anliefern!",
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun InfoZeile(label: String, wert: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(
            label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f)
        )
        Text(wert, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp)
    }
}
