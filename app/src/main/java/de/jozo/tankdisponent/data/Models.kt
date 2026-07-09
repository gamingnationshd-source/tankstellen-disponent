package de.jozo.tankdisponent.data

import kotlinx.serialization.Serializable

@Serializable
enum class Gesellschaft(val anzeige: String, val farbe: Long) {
    OIL("OIL!", 0xFFE4032E),
    CLASSIC("Classic", 0xFFF9B000),
    NORDOEL("Nordoel", 0xFF3B82F6),
    BOIE("Boie", 0xFF22C55E),
    WILLER("Willer", 0xFFA855F7),
    SHELL("Shell", 0xFFFFD400)
}

@Serializable
enum class Produkt(val anzeige: String, val kurz: String) {
    DIESEL("Diesel", "DK"),
    SUPER_E5("Super E5", "E5"),
    SUPER_E10("Super E10", "E10"),
    SUPER_PLUS("Super Plus", "SP+")
}

@Serializable
class Tank(
    val produkt: Produkt,
    val kapazitaet: Int,
    var fuellstand: Double,
    val verkaufProTag: Int,
    var leerGemeldet: Boolean = false
)

@Serializable
class Station(
    val id: Int,
    val name: String,
    val region: String,
    val gesellschaft: Gesellschaft,
    val x: Double,
    val y: Double,
    val tanks: MutableList<Tank>,
    var verkaufsFaktor: Double = 1.0,
    var faktorBis: Long = 0,
    var leerstandMinuten: Long = 0
) {
    fun effFaktor(minuten: Long): Double = if (minuten < faktorBis) verkaufsFaktor else 1.0
}

@Serializable
class Kammer(
    val nr: Int,
    val kapazitaet: Int,
    var produkt: Produkt? = null,
    var menge: Double = 0.0,
    var gesellschaft: Gesellschaft? = null,
    var zielStopIndex: Int = -1,
    var geladen: Boolean = false
)

@Serializable
enum class FahrerStatus(val anzeige: String) {
    FREI("Frei am Depot"),
    BELADUNG("Beladung Tanklager"),
    UNTERWEGS("Unterwegs"),
    ENTLADUNG("Entladung"),
    PAUSE("Pause (Lenkzeit)"),
    RUECKFAHRT("Rückfahrt")
}

@Serializable
class Fahrer(
    val id: Int,
    val name: String,
    val erfahrung: Int,
    val schichtVon: Int,
    val schichtBis: Int,
    var status: FahrerStatus = FahrerStatus.FREI,
    var ort: String = "Hemmingstedt (Depot)",
    val kammern: MutableList<Kammer>,
    var aktiveTourId: Int = -1,
    var fahrMinutenOhnePause: Double = 0.0
)

@Serializable
enum class TourStatus { GEPLANT, AKTIV, FERTIG }

@Serializable
enum class TourPhase { BELADUNG, FAHRT, ENTLADUNG, PAUSE, RUECKFAHRT, ENDE }

@Serializable
class Tour(
    val id: Int,
    val fahrerId: Int,
    val gesellschaft: Gesellschaft,
    val stopIds: MutableList<Int>,
    var status: TourStatus = TourStatus.GEPLANT,
    var phase: TourPhase = TourPhase.BELADUNG,
    var phaseRest: Double = 0.0,
    var stopIndex: Int = 0,
    var kilometer: Double = 0.0
)

@Serializable
class GameEvent(
    val zeit: Long,
    val text: String,
    val warnung: Boolean = false
)

@Serializable
class Statistik(
    var geliefertLiter: Double = 0.0,
    var kilometer: Double = 0.0,
    var kosten: Double = 0.0,
    var erloes: Double = 0.0,
    var tourenFertig: Int = 0,
    var leerstandMinuten: Long = 0
)

@Serializable
class GameState(
    var minuten: Long = 330,
    var naechsteTourId: Int = 1,
    val stationen: MutableList<Station>,
    val fahrer: MutableList<Fahrer>,
    val touren: MutableList<Tour> = mutableListOf(),
    val ereignisse: MutableList<GameEvent> = mutableListOf(),
    val statistik: Statistik = Statistik(),
    var tanklagerBis: Long = 0
)
