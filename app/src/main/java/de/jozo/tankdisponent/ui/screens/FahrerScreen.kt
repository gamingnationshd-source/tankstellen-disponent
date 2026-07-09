package de.jozo.tankdisponent.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import de.jozo.tankdisponent.data.FahrerStatus
import de.jozo.tankdisponent.data.TourStatus
import de.jozo.tankdisponent.engine.Engine
import de.jozo.tankdisponent.ui.GameViewModel
import de.jozo.tankdisponent.ui.Kopf
import de.jozo.tankdisponent.ui.fmt

@Composable
fun FahrerScreen(vm: GameViewModel, nav: NavController) {
    vm.tick.collectAsState().value
    val g = vm.game ?: return

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Kopf("Fahrerübersicht", nav)
        for (f in g.fahrer) {
            Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                Column(Modifier.padding(12.dp)) {
                    Row {
                        Text(
                            f.name,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            statusText(f.status),
                            color = statusFarbe(f.status),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Text(
                        "Ort: ${f.ort}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                    Text(
                        "Schicht ${f.schichtVon}:00–${f.schichtBis}:00 Uhr · Erfahrung ${f.erfahrung}/6",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )

                    val tour = g.touren.firstOrNull { it.id == f.aktiveTourId && it.status == TourStatus.AKTIV }
                    if (tour != null) {
                        Text(
                            "Tour ${tour.id}: ${phaseText(tour.phase.name)} · noch ~${tour.phaseRest.toInt()} Min.",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Tankzug (K1–K5):",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    for (k in f.kammern) {
                        val inhalt = if (k.menge > 0.5 && k.produkt != null) {
                            "${fmt(k.menge)} l ${k.produkt!!.kurz} (${k.gesellschaft?.anzeige ?: "?"})"
                        } else "leer"
                        Text(
                            "K${k.nr} (${fmt(k.kapazitaet.toDouble())} l): $inhalt",
                            color = if (k.menge > 0.5) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }

                    val rest = Engine.restware(f)
                    if (rest != null && f.status == FahrerStatus.FREI) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "⚠ Restware ${rest.anzeige} an Bord – nur ${rest.anzeige}-Stationen anfahrbar!",
                            color = Color(0xFFF97316),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

private fun statusText(s: FahrerStatus): String = when (s) {
    FahrerStatus.FREI -> "FREI"
    FahrerStatus.BELADUNG -> "BELÄDT"
    FahrerStatus.UNTERWEGS -> "UNTERWEGS"
    FahrerStatus.ENTLADUNG -> "ENTLÄDT"
    FahrerStatus.PAUSE -> "PAUSE"
    FahrerStatus.RUECKFAHRT -> "RÜCKFAHRT"
}

private fun statusFarbe(s: FahrerStatus): Color = when (s) {
    FahrerStatus.FREI -> Color(0xFF22C55E)
    FahrerStatus.PAUSE -> Color(0xFFEAB308)
    else -> Color(0xFFF59E0B)
}

private fun phaseText(p: String): String = when (p) {
    "BELADUNG" -> "Beladung"
    "FAHRT" -> "Fahrt"
    "ENTLADUNG" -> "Entladung"
    "PAUSE" -> "Pause"
    "RUECKFAHRT" -> "Rückfahrt"
    else -> p
}
