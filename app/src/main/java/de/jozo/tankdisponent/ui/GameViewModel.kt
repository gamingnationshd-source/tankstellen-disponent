package de.jozo.tankdisponent.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import de.jozo.tankdisponent.data.GameDb
import de.jozo.tankdisponent.data.GameState
import de.jozo.tankdisponent.data.Gesellschaft
import de.jozo.tankdisponent.data.Produkt
import de.jozo.tankdisponent.data.SaveGameEntity
import de.jozo.tankdisponent.data.Tour
import de.jozo.tankdisponent.data.TourStatus
import de.jozo.tankdisponent.data.World
import de.jozo.tankdisponent.engine.Engine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class GameViewModel(app: Application) : AndroidViewModel(app) {

    private val db = Room.databaseBuilder(app, GameDb::class.java, "tankdisponent.db").build()
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    var game: GameState? = null
        private set

    private val _tick = MutableStateFlow(0L)
    val tick: StateFlow<Long> = _tick

    /** Spielminuten pro realer Sekunde: 0 = Pause */
    var speed by mutableIntStateOf(1)

    init {
        viewModelScope.launch {
            val gespeichert = db.dao().laden()
            game = gespeichert
                ?.let { runCatching { json.decodeFromString<GameState>(it.json) }.getOrNull() }
                ?: World.neuesSpiel()
            _tick.value++
            ticker()
        }
    }

    private fun ticker() {
        viewModelScope.launch {
            var saveZaehler = 0
            while (isActive) {
                delay(1000)
                val g = game ?: continue
                if (speed > 0) {
                    repeat(speed) { Engine.minuteTick(g) }
                    _tick.value++
                }
                if (++saveZaehler >= 20) {
                    saveZaehler = 0
                    speichern()
                }
            }
        }
    }

    fun speichern() {
        val g = game ?: return
        val text = json.encodeToString(g)
        viewModelScope.launch {
            runCatching { db.dao().speichern(SaveGameEntity(1, text)) }
        }
    }

    fun neuesSpiel() {
        game = World.neuesSpiel()
        _tick.value++
        speichern()
    }

    // ---------------- Tourplanung ----------------

    fun planeTour(fahrerId: Int, ges: Gesellschaft, stops: List<Int>): Int? {
        val g = game ?: return null
        g.touren.filter { it.fahrerId == fahrerId && it.status == TourStatus.GEPLANT }
            .forEach { alteZuruecksetzen(g, it) }
        g.touren.removeAll { it.fahrerId == fahrerId && it.status == TourStatus.GEPLANT }
        val id = g.naechsteTourId++
        g.touren.add(Tour(id = id, fahrerId = fahrerId, gesellschaft = ges, stopIds = stops.toMutableList()))
        _tick.value++
        speichern()
        return id
    }

    private fun alteZuruecksetzen(g: GameState, tour: Tour) {
        val f = g.fahrer.first { it.id == tour.fahrerId }
        for (k in f.kammern) {
            if (!k.geladen) {
                k.produkt = null
                k.menge = 0.0
                k.gesellschaft = null
                k.zielStopIndex = -1
            } else {
                k.zielStopIndex = -1
            }
        }
    }

    fun verwerfeTour(tourId: Int) {
        val g = game ?: return
        val tour = g.touren.firstOrNull { it.id == tourId && it.status == TourStatus.GEPLANT } ?: return
        alteZuruecksetzen(g, tour)
        g.touren.remove(tour)
        _tick.value++
        speichern()
    }

    /**
     * Beladung einer Kammer festlegen.
     * Restware-Kammern (physisch geladen): nur die Abladestelle wählbar.
     * Liefert null bei Erfolg, sonst eine Fehlermeldung.
     */
    fun setzeKammer(tourId: Int, kammerNr: Int, produkt: Produkt?, menge: Int, zielStop: Int): String? {
        val g = game ?: return "Kein Spielstand."
        val tour = g.touren.firstOrNull { it.id == tourId } ?: return "Tour nicht gefunden."
        if (tour.status != TourStatus.GEPLANT) return "Tour läuft bereits."
        val f = g.fahrer.first { it.id == tour.fahrerId }
        val k = f.kammern.first { it.nr == kammerNr }
        val istRest = k.geladen && k.menge > 0.5

        if (istRest) {
            if (k.gesellschaft != tour.gesellschaft) {
                return "Restware der Gesellschaft ${k.gesellschaft?.anzeige} – Tour ist ${tour.gesellschaft.anzeige}!"
            }
            if (zielStop >= 0) {
                val st = Engine.station(g, tour.stopIds[zielStop])
                if (st.tanks.none { it.produkt == k.produkt }) {
                    return "${st.name} führt kein ${k.produkt?.anzeige}."
                }
            }
            k.zielStopIndex = zielStop
        } else {
            if (produkt == null || menge <= 0 || zielStop < 0) {
                k.produkt = null
                k.menge = 0.0
                k.gesellschaft = null
                k.zielStopIndex = -1
            } else {
                if (menge > k.kapazitaet) return "Kammer K${k.nr} fasst maximal ${k.kapazitaet} l."
                val st = Engine.station(g, tour.stopIds[zielStop])
                if (st.tanks.none { it.produkt == produkt }) {
                    return "${st.name} führt kein ${produkt.anzeige} – Beladung nicht erlaubt!"
                }
                k.produkt = produkt
                k.menge = menge.toDouble()
                k.gesellschaft = tour.gesellschaft
                k.zielStopIndex = zielStop
            }
        }
        _tick.value++
        speichern()
        return null
    }

    fun starteTour(tourId: Int): String? {
        val g = game ?: return "Kein Spielstand."
        val fehler = Engine.starteTour(g, tourId)
        _tick.value++
        if (fehler == null) speichern()
        return fehler
    }
}
