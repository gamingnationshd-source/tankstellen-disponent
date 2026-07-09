package de.jozo.tankdisponent.engine

import de.jozo.tankdisponent.data.Fahrer
import de.jozo.tankdisponent.data.FahrerStatus
import de.jozo.tankdisponent.data.GameEvent
import de.jozo.tankdisponent.data.GameState
import de.jozo.tankdisponent.data.Gesellschaft
import de.jozo.tankdisponent.data.Station
import de.jozo.tankdisponent.data.Tank
import de.jozo.tankdisponent.data.Tour
import de.jozo.tankdisponent.data.TourPhase
import de.jozo.tankdisponent.data.TourStatus
import de.jozo.tankdisponent.data.World
import java.util.Locale
import kotlin.math.sqrt
import kotlin.random.Random

object Engine {

    val TAGE = listOf("Montag", "Dienstag", "Mittwoch", "Donnerstag", "Freitag", "Samstag", "Sonntag")

    fun zeitText(min: Long): String {
        val tag = TAGE[((min / 1440) % 7).toInt()]
        val woche = min / 10080 + 1
        val h = (min % 1440) / 60
        val m = min % 60
        return String.format(Locale.GERMANY, "%s, %02d:%02d Uhr · Woche %d", tag, h, m, woche)
    }

    fun kurzZeit(min: Long): String {
        val tag = TAGE[((min / 1440) % 7).toInt()].take(2)
        val h = (min % 1440) / 60
        val m = min % 60
        return String.format(Locale.GERMANY, "%s %02d:%02d", tag, h, m)
    }

    fun tagesFaktor(min: Long): Double {
        return when (((min / 1440) % 7).toInt()) {
            4 -> 1.2   // Freitag
            5 -> 1.1   // Samstag
            6 -> 0.65  // Sonntag
            else -> 1.0
        }
    }

    private fun nachtFaktor(min: Long): Double {
        val h = (min % 1440) / 60
        return if (h < 5 || h >= 23) 0.15 else 1.0
    }

    fun effektiverTagesverkauf(st: Station, tank: Tank, min: Long): Double =
        tank.verkaufProTag * tagesFaktor(min) * st.effFaktor(min)

    fun reichweiteStunden(st: Station, tank: Tank, min: Long): Double {
        val proTag = effektiverTagesverkauf(st, tank, min)
        if (proTag <= 0.0) return 999.0
        return (tank.fuellstand / proTag * 24.0).coerceAtMost(999.0)
    }

    fun distanzKm(x1: Double, y1: Double, x2: Double, y2: Double): Double {
        val dx = x1 - x2
        val dy = y1 - y2
        return sqrt(dx * dx + dy * dy) * World.KM_SKALA
    }

    fun station(g: GameState, id: Int): Station = g.stationen.first { it.id == id }

    fun restware(f: Fahrer): Gesellschaft? =
        f.kammern.firstOrNull { it.geladen && it.menge > 0.5 }?.gesellschaft

    // ---------------- Haupt-Tick (1 Spielminute) ----------------

    fun minuteTick(g: GameState) {
        g.minuten++
        verbrauch(g)
        tourFortschritt(g)
        zufallsEreignis(g)
        while (g.touren.count { it.status == TourStatus.FERTIG } > 15) {
            val alt = g.touren.first { it.status == TourStatus.FERTIG }
            g.touren.remove(alt)
        }
    }

    private fun verbrauch(g: GameState) {
        for (st in g.stationen) {
            for (tank in st.tanks) {
                val rate = effektiverTagesverkauf(st, tank, g.minuten) *
                        nachtFaktor(g.minuten) / 1440.0 *
                        Random.nextDouble(0.7, 1.3)
                if (tank.fuellstand > 0.0) {
                    tank.fuellstand = (tank.fuellstand - rate).coerceAtLeast(0.0)
                    if (tank.fuellstand <= 0.0 && !tank.leerGemeldet) {
                        tank.leerGemeldet = true
                        ereignis(g, "LEERSTAND: ${st.name} – ${tank.produkt.anzeige} ist leer!", true)
                    }
                } else if (nachtFaktor(g.minuten) > 0.2) {
                    st.leerstandMinuten++
                    g.statistik.leerstandMinuten++
                }
            }
        }
    }

    private fun tourFortschritt(g: GameState) {
        for (tour in g.touren) {
            if (tour.status != TourStatus.AKTIV) continue
            val f = g.fahrer.first { it.id == tour.fahrerId }
            tour.phaseRest -= 1.0
            if (tour.phase == TourPhase.FAHRT || tour.phase == TourPhase.RUECKFAHRT) {
                f.fahrMinutenOhnePause += 1.0
                val stauChance = 0.0007 * (7 - f.erfahrung)
                if (Random.nextDouble() < stauChance) {
                    val verz = Random.nextInt(10, 41)
                    tour.phaseRest += verz
                    ereignis(g, "Stau: ${f.name} meldet +$verz Min. Verzögerung.", true)
                }
            }
            if (tour.phaseRest <= 0.0) {
                naechstePhase(g, tour, f)
            }
        }
    }

    private fun naechstePhase(g: GameState, tour: Tour, f: Fahrer) {
        when (tour.phase) {
            TourPhase.BELADUNG -> {
                for (k in f.kammern) {
                    if (k.menge > 0.5) k.geladen = true
                }
                fahreZuStop(g, tour, f, World.DEPOT_X, World.DEPOT_Y)
            }
            TourPhase.FAHRT -> {
                val st = station(g, tour.stopIds[tour.stopIndex])
                tour.phase = TourPhase.ENTLADUNG
                tour.phaseRest = 30.0
                f.status = FahrerStatus.ENTLADUNG
                f.ort = st.name
            }
            TourPhase.ENTLADUNG -> {
                entladen(g, tour, f)
                if (f.fahrMinutenOhnePause >= 270.0) {
                    tour.phase = TourPhase.PAUSE
                    tour.phaseRest = 45.0
                    f.status = FahrerStatus.PAUSE
                    ereignis(g, "${f.name} macht 45 Min. Pause (Lenkzeit erreicht).")
                } else {
                    weiter(g, tour, f)
                }
            }
            TourPhase.PAUSE -> {
                f.fahrMinutenOhnePause = 0.0
                weiter(g, tour, f)
            }
            TourPhase.RUECKFAHRT -> tourEnde(g, tour, f)
            TourPhase.ENDE -> { }
        }
    }

    private fun weiter(g: GameState, tour: Tour, f: Fahrer) {
        val aktuelle = station(g, tour.stopIds[tour.stopIndex])
        tour.stopIndex++
        if (tour.stopIndex < tour.stopIds.size) {
            fahreZuStop(g, tour, f, aktuelle.x, aktuelle.y)
        } else {
            val km = distanzKm(aktuelle.x, aktuelle.y, World.DEPOT_X, World.DEPOT_Y)
            tour.kilometer += km
            tour.phase = TourPhase.RUECKFAHRT
            tour.phaseRest = fahrzeit(km, f.erfahrung)
            f.status = FahrerStatus.RUECKFAHRT
            f.ort = "Rückfahrt nach Hemmingstedt"
        }
    }

    private fun fahreZuStop(g: GameState, tour: Tour, f: Fahrer, vonX: Double, vonY: Double) {
        val ziel = station(g, tour.stopIds[tour.stopIndex])
        val km = distanzKm(vonX, vonY, ziel.x, ziel.y)
        tour.kilometer += km
        tour.phase = TourPhase.FAHRT
        tour.phaseRest = fahrzeit(km, f.erfahrung)
        f.status = FahrerStatus.UNTERWEGS
        f.ort = "Fahrt nach ${ziel.name}"
    }

    private fun fahrzeit(km: Double, erfahrung: Int): Double =
        (km / 62.0 * 60.0 * (1.14 - erfahrung * 0.02)).coerceAtLeast(8.0)

    private fun entladen(g: GameState, tour: Tour, f: Fahrer) {
        val st = station(g, tour.stopIds[tour.stopIndex])
        var geliefert = 0.0
        for (k in f.kammern) {
            if (k.zielStopIndex != tour.stopIndex || k.menge <= 0.5 || k.produkt == null) continue
            val tank = st.tanks.firstOrNull { it.produkt == k.produkt } ?: continue
            // 95%-Regel: Tank darf maximal zu 95 % befüllt werden
            val frei = (tank.kapazitaet * 0.95 - tank.fuellstand).coerceAtLeast(0.0)
            val abgabe = minOf(k.menge, frei)
            tank.fuellstand += abgabe
            k.menge -= abgabe
            geliefert += abgabe
            if (tank.fuellstand > 500.0) tank.leerGemeldet = false
            if (k.menge <= 0.5) {
                k.produkt = null
                k.menge = 0.0
                k.gesellschaft = null
                k.zielStopIndex = -1
                k.geladen = false
            } else {
                k.zielStopIndex = -1
                ereignis(
                    g,
                    "Restmenge in K${k.nr} bei ${f.name}: ${fmt0(k.menge)} l ${k.produkt!!.anzeige} (${k.gesellschaft!!.anzeige}) – Tank war zu voll!",
                    true
                )
            }
        }
        g.statistik.geliefertLiter += geliefert
        g.statistik.erloes += geliefert / 1000.0 * 25.0
        ereignis(g, "${f.name}: ${fmt0(geliefert)} l an ${st.name} abgeladen.")
    }

    private fun tourEnde(g: GameState, tour: Tour, f: Fahrer) {
        tour.phase = TourPhase.ENDE
        tour.status = TourStatus.FERTIG
        f.status = FahrerStatus.FREI
        f.ort = "Hemmingstedt (Depot)"
        f.aktiveTourId = -1
        f.fahrMinutenOhnePause = 0.0
        g.statistik.kilometer += tour.kilometer
        g.statistik.kosten += tour.kilometer * 1.35 + tour.stopIds.size * 40.0
        g.statistik.tourenFertig++
        val rest = f.kammern.filter { it.geladen && it.menge > 0.5 }
        if (rest.isNotEmpty()) {
            val ges = rest.first().gesellschaft
            ereignis(g, "${f.name} zurück im Depot MIT Restware (${ges?.anzeige}) – nur noch ${ges?.anzeige}-Stationen erlaubt!", true)
        } else {
            ereignis(g, "${f.name} zurück im Depot. Tour ${tour.id} abgeschlossen (${fmt0(tour.kilometer)} km).")
        }
    }

    private fun zufallsEreignis(g: GameState) {
        if (Random.nextDouble() >= 0.0009) return
        when (Random.nextInt(3)) {
            0 -> {
                val st = g.stationen.random()
                st.verkaufsFaktor = Random.nextDouble(1.4, 1.9)
                st.faktorBis = g.minuten + 1440
                ereignis(g, "Mehrverkauf: ${st.name} verkauft heute deutlich mehr als geplant!", true)
            }
            1 -> {
                g.tanklagerBis = g.minuten + 720
                ereignis(g, "Tanklager Hemmingstedt meldet Wartezeiten: +30 Min. Beladezeit.", true)
            }
            else -> {
                val st = g.stationen.random()
                st.verkaufsFaktor = 0.6
                st.faktorBis = g.minuten + 1440
                ereignis(g, "Flaute: ${st.name} verkauft heute weniger als üblich.")
            }
        }
    }

    fun ereignis(g: GameState, text: String, warnung: Boolean = false) {
        g.ereignisse.add(GameEvent(g.minuten, text, warnung))
        while (g.ereignisse.size > 40) g.ereignisse.removeAt(0)
    }

    // ---------------- Tourstart mit allen Prüfungen ----------------

    fun starteTour(g: GameState, tourId: Int): String? {
        val tour = g.touren.firstOrNull { it.id == tourId } ?: return "Tour nicht gefunden."
        if (tour.status != TourStatus.GEPLANT) return "Tour wurde bereits gestartet."
        val f = g.fahrer.first { it.id == tour.fahrerId }
        if (f.status != FahrerStatus.FREI) return "${f.name} ist nicht verfügbar."
        val stunde = ((g.minuten % 1440) / 60).toInt()
        if (stunde < f.schichtVon || stunde >= f.schichtBis) {
            return "Außerhalb der Arbeitszeit von ${f.name} (${f.schichtVon}:00–${f.schichtBis}:00 Uhr)."
        }
        val rest = restware(f)
        if (rest != null && rest != tour.gesellschaft) {
            return "Restware ${rest.anzeige} an Bord – es dürfen nur ${rest.anzeige}-Tankstellen beliefert werden!"
        }
        val beladen = f.kammern.filter { it.menge > 0.5 }
        if (beladen.isEmpty()) return "Keine Kammer beladen."
        if (beladen.none { it.zielStopIndex >= 0 }) return "Keiner Kammer wurde eine Abladestelle zugewiesen."
        for (k in beladen) {
            if (k.zielStopIndex >= 0 && k.produkt != null) {
                val st = station(g, tour.stopIds[k.zielStopIndex])
                if (st.tanks.none { it.produkt == k.produkt }) {
                    return "${st.name} führt kein ${k.produkt!!.anzeige} (Kammer K${k.nr})!"
                }
            }
        }
        val extra = if (g.minuten < g.tanklagerBis) 30.0 else 0.0
        tour.status = TourStatus.AKTIV
        tour.phase = TourPhase.BELADUNG
        tour.phaseRest = 45.0 + extra
        f.status = FahrerStatus.BELADUNG
        f.aktiveTourId = tour.id
        f.ort = "Tanklager Hemmingstedt"
        ereignis(g, "Tour ${tour.id} gestartet: ${f.name} belädt am Tanklager (${tour.gesellschaft.anzeige}).")
        return null
    }

    private fun fmt0(x: Double): String = String.format(Locale.GERMANY, "%,.0f", x)
}
