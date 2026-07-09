package de.jozo.tankdisponent.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import de.jozo.tankdisponent.data.FahrerStatus
import de.jozo.tankdisponent.data.Gesellschaft
import de.jozo.tankdisponent.engine.Engine
import de.jozo.tankdisponent.ui.AuswahlChip
import de.jozo.tankdisponent.ui.GameViewModel
import de.jozo.tankdisponent.ui.GesChip
import de.jozo.tankdisponent.ui.Kopf
import de.jozo.tankdisponent.ui.prioFarbe
import de.jozo.tankdisponent.ui.reichText

@Composable
fun TourPlanungScreen(vm: GameViewModel, nav: NavController) {
    vm.tick.collectAsState().value
    val g = vm.game ?: return

    var fahrerId by remember { mutableIntStateOf(-1) }
    var ges by remember { mutableStateOf<Gesellschaft?>(null) }
    val stops = remember { mutableStateListOf<Int>() }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Kopf("Tourplanung", nav)

        // Schritt 1: Fahrer
        Text("1. Fahrer wählen", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        for (f in g.fahrer) {
            val frei = f.status == FahrerStatus.FREI
            Card(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clickable(enabled = frei) {
                        fahrerId = f.id
                        val rest = Engine.restware(f)
                        if (rest != null) {
                            ges = rest
                            stops.clear()
                        }
                    }
            ) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = fahrerId == f.id,
                        onClick = {
                            if (frei) {
                                fahrerId = f.id
                                val rest = Engine.restware(f)
                                if (rest != null) {
                                    ges = rest
                                    stops.clear()
                                }
                            }
                        },
                        enabled = frei
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            f.name,
                            color = if (frei) MaterialTheme.colorScheme.onSurface else Color(0xFF555C66),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Schicht ${f.schichtVon}–${f.schichtBis} Uhr · ${if (frei) "frei" else f.status.anzeige}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                        val rest = Engine.restware(f)
                        if (rest != null) {
                            Text(
                                "Restware ${rest.anzeige} → Gesellschaft ist festgelegt!",
                                color = Color(0xFFF97316),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Schritt 2: Gesellschaft
        Text("2. Gesellschaft wählen", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        val gewaehlterFahrer = g.fahrer.firstOrNull { it.id == fahrerId }
        val restGes = gewaehlterFahrer?.let { Engine.restware(it) }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (gs in listOf(Gesellschaft.OIL, Gesellschaft.CLASSIC, Gesellschaft.NORDOEL)) {
                AuswahlChip(
                    gs.anzeige,
                    ges == gs,
                    { ges = gs; stops.clear() },
                    enabled = restGes == null || restGes == gs
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (gs in listOf(Gesellschaft.BOIE, Gesellschaft.WILLER, Gesellschaft.SHELL)) {
                AuswahlChip(
                    gs.anzeige,
                    ges == gs,
                    { ges = gs; stops.clear() },
                    enabled = restGes == null || restGes == gs
                )
            }
        }
        if (restGes != null) {
            Text(
                "Hinweis: Restware ${restGes.anzeige} im Zug – andere Gesellschaften gesperrt.",
                color = Color(0xFFF97316),
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(Modifier.height(14.dp))

        // Schritt 3: Stationen in Reihenfolge
        Text(
            "3. Tankstellen wählen (Antipp-Reihenfolge = Tour-Reihenfolge)",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        val gewaehlt = ges
        if (gewaehlt == null) {
            Text("Erst Gesellschaft wählen.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        } else {
            val stationen = g.stationen.filter { it.gesellschaft == gewaehlt }
            for (s in stationen) {
                val minH = s.tanks.minOf { Engine.reichweiteStunden(s, it, g.minuten) }
                val pos = stops.indexOf(s.id)
                Card(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                    Row(Modifier.padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = pos >= 0,
                            onCheckedChange = { an ->
                                if (an) stops.add(s.id) else stops.remove(s.id)
                            }
                        )
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    s.name,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                GesChip(s.gesellschaft)
                            }
                            Text(
                                "${s.region} · Reichweite min. ${reichText(minH)}",
                                color = prioFarbe(minH),
                                fontSize = 12.sp
                            )
                        }
                        if (pos >= 0) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "${pos + 1}.",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                val gs = ges
                if (fahrerId >= 0 && gs != null && stops.isNotEmpty()) {
                    val id = vm.planeTour(fahrerId, gs, stops.toList())
                    if (id != null) nav.navigate("beladung/$id")
                }
            },
            enabled = fahrerId >= 0 && ges != null && stops.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Weiter zur Beladeplanung →")
        }
    }
}
