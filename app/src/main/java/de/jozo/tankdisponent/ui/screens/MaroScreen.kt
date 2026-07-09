package de.jozo.tankdisponent.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import de.jozo.tankdisponent.data.Station
import de.jozo.tankdisponent.data.Tank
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
fun MaroScreen(vm: GameViewModel, nav: NavController) {
    vm.tick.collectAsState().value
    val g = vm.game ?: return

    val sortiert: List<Pair<Station, Double>> = g.stationen
        .map { st ->
            val minH = st.tanks.minOf { Engine.reichweiteStunden(st, it, g.minuten) }
            st to minH
        }
        .sortedBy { it.second }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Kopf("Maro – Tanküberwachung", nav)
        Text(
            Engine.zeitText(g.minuten),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(sortiert) { (st, minH) ->
                Card(Modifier.fillMaxWidth().clickable { nav.navigate("station/${st.id}") }) {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(prioFarbe(minH))
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                st.name,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            GesChip(st.gesellschaft)
                        }
                        Text(
                            "${st.region} · ${prioText(minH)}",
                            color = prioFarbe(minH),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(6.dp))
                        for (t in st.tanks) {
                            TankZeile(st, t, g.minuten)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TankZeile(st: Station, t: Tank, minuten: Long) {
    val h = Engine.reichweiteStunden(st, t, minuten)
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            t.produkt.kurz,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(36.dp)
        )
        Balken(
            anteil = (t.fuellstand / t.kapazitaet).toFloat(),
            farbe = prioFarbe(h),
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            "${fmt(t.fuellstand)} l",
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 12.sp,
            modifier = Modifier.width(70.dp)
        )
        Text(
            reichText(h),
            color = prioFarbe(h),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(64.dp)
        )
    }
}
