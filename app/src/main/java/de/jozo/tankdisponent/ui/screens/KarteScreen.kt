package de.jozo.tankdisponent.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import de.jozo.tankdisponent.data.World
import de.jozo.tankdisponent.engine.Engine
import de.jozo.tankdisponent.ui.GameViewModel
import de.jozo.tankdisponent.ui.Kopf
import de.jozo.tankdisponent.ui.prioFarbe

@Composable
fun KarteScreen(vm: GameViewModel, nav: NavController) {
    vm.tick.collectAsState().value
    val g = vm.game ?: return

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Kopf("Tankstellenkarte SH", nav)
        Card(Modifier.fillMaxWidth().weight(1f)) {
            BoxWithConstraints(Modifier.fillMaxSize().padding(8.dp)) {
                val w = maxWidth
                val h = maxHeight

                // Depot Hemmingstedt
                Column(
                    Modifier.offset(
                        x = w * World.DEPOT_X.toFloat() - 10.dp,
                        y = h * World.DEPOT_Y.toFloat() - 10.dp
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Text(
                        "DEPOT",
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Tankstellen
                for (st in g.stationen) {
                    val minH = st.tanks.minOf { Engine.reichweiteStunden(st, it, g.minuten) }
                    Column(
                        Modifier.offset(
                            x = w * st.x.toFloat() - 8.dp,
                            y = h * st.y.toFloat() - 8.dp
                        ),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(prioFarbe(minH))
                                .border(BorderStroke(2.dp, Color(st.gesellschaft.farbe)), CircleShape)
                                .clickable { nav.navigate("station/${st.id}") }
                        )
                        Text(
                            st.name.take(12),
                            fontSize = 8.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(10.dp)) {
                Text(
                    "Füllung = Priorität · Rand = Gesellschaft",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Legende(Color(0xFFEF4444), "Kritisch")
                    Legende(Color(0xFFF97316), "Bald")
                    Legende(Color(0xFFEAB308), "Beobachten")
                    Legende(Color(0xFF22C55E), "OK")
                }
            }
        }
    }
}

@Composable
private fun Legende(farbe: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(farbe))
        Spacer(Modifier.width(4.dp))
        Text(text, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
