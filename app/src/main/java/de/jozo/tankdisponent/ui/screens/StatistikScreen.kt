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
import de.jozo.tankdisponent.engine.Engine
import de.jozo.tankdisponent.ui.GameViewModel
import de.jozo.tankdisponent.ui.Kopf
import de.jozo.tankdisponent.ui.fmt
import de.jozo.tankdisponent.ui.fmtEuro

@Composable
fun StatistikScreen(vm: GameViewModel, nav: NavController) {
    vm.tick.collectAsState().value
    val g = vm.game ?: return
    val s = g.statistik
    val bilanz = s.erloes - s.kosten

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Kopf("Statistiken", nav)
        Text(
            Engine.zeitText(g.minuten),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(12.dp))

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text("Lieferleistung", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                StatRow("Geliefert gesamt", "${fmt(s.geliefertLiter)} l")
                StatRow("Abgeschlossene Touren", "${s.tourenFertig}")
                StatRow("Gefahrene Kilometer", "${fmt(s.kilometer)} km")
            }
        }
        Spacer(Modifier.height(10.dp))

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text("Wirtschaftlichkeit", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                StatRow("Erlöse (25 €/1000 l)", fmtEuro(s.erloes))
                StatRow("Kosten (1,35 €/km + 40 €/Stop)", fmtEuro(s.kosten))
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                    Text(
                        "Bilanz",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        fmtEuro(bilanz),
                        color = if (bilanz >= 0.0) Color(0xFF22C55E) else Color(0xFFEF4444),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text("Versorgungsqualität", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                StatRow("Leerstand (Tank leer, Kundschaft da)", "${fmt(s.leerstandMinuten.toDouble())} Min.")
                Text(
                    "Ziel: Leerstand vermeiden – Maro im Blick behalten und rechtzeitig disponieren!",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun StatRow(label: String, wert: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(
            label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f)
        )
        Text(wert, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
