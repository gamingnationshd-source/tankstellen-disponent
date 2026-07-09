package de.jozo.tankdisponent.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import de.jozo.tankdisponent.data.Gesellschaft
import java.util.Locale

fun fmt(x: Double): String = String.format(Locale.GERMANY, "%,.0f", x)

fun fmtEuro(x: Double): String = String.format(Locale.GERMANY, "%,.2f €", x)

fun reichText(h: Double): String = when {
    h >= 999.0 -> "∞"
    h >= 48.0 -> String.format(Locale.GERMANY, "%.1f Tage", h / 24.0)
    else -> String.format(Locale.GERMANY, "%.0f h", h)
}

fun prioFarbe(stunden: Double): Color = when {
    stunden < 24.0 -> Color(0xFFEF4444)   // Rot: kritisch
    stunden < 48.0 -> Color(0xFFF97316)   // Orange: bald liefern
    stunden < 96.0 -> Color(0xFFEAB308)   // Gelb: beobachten
    else -> Color(0xFF22C55E)             // Grün: ausreichend
}

fun prioText(stunden: Double): String = when {
    stunden < 24.0 -> "KRITISCH"
    stunden < 48.0 -> "BALD LIEFERN"
    stunden < 96.0 -> "BEOBACHTEN"
    else -> "AUSREICHEND"
}

@Composable
fun Kopf(titel: String, nav: NavController?) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (nav != null) {
            TextButton(onClick = { nav.popBackStack() }) {
                Text("‹ Zurück", color = MaterialTheme.colorScheme.primary)
            }
        }
        Text(
            titel,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun Balken(anteil: Float, farbe: Color, modifier: Modifier = Modifier) {
    Box(
        modifier
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFF2A2F37))
    ) {
        Box(
            Modifier
                .fillMaxWidth(anteil.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(farbe)
        )
    }
}

@Composable
fun GesChip(g: Gesellschaft) {
    Box(
        Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(g.farbe).copy(alpha = 0.18f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            g.anzeige,
            color = Color(g.farbe),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun AuswahlChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    val bg = when {
        !enabled -> Color(0xFF1D2026)
        selected -> MaterialTheme.colorScheme.primary
        else -> Color(0xFF2A2F37)
    }
    val fg = when {
        !enabled -> Color(0xFF555C66)
        selected -> Color(0xFF1A1205)
        else -> MaterialTheme.colorScheme.onSurface
    }
    Box(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(text, color = fg, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
