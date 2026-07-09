package de.jozo.tankdisponent.data

object World {

    const val DEPOT_X = 0.29
    const val DEPOT_Y = 0.52
    const val KM_SKALA = 160.0

    fun neueKammern(): MutableList<Kammer> = mutableListOf(
        Kammer(1, 9500),
        Kammer(2, 13200),
        Kammer(3, 4000),
        Kammer(4, 7000),
        Kammer(5, 7000)
    )

    private fun t(p: Produkt, kap: Int, prozent: Double, verkauf: Int): Tank =
        Tank(p, kap, kap * prozent, verkauf)

    fun neuesSpiel(): GameState {
        val stationen = mutableListOf(
            Station(1, "OIL! Heide", "Heide", Gesellschaft.OIL, 0.32, 0.46, mutableListOf(
                t(Produkt.DIESEL, 20000, 0.18, 9000),
                t(Produkt.SUPER_E10, 15000, 0.55, 5000),
                t(Produkt.SUPER_E5, 10000, 0.62, 2500)
            )),
            Station(2, "Classic Husum", "Husum", Gesellschaft.CLASSIC, 0.28, 0.28, mutableListOf(
                t(Produkt.DIESEL, 16000, 0.48, 6000),
                t(Produkt.SUPER_E10, 12000, 0.40, 4000),
                t(Produkt.SUPER_E5, 8000, 0.70, 1800),
                t(Produkt.SUPER_PLUS, 5000, 0.60, 600)
            )),
            Station(3, "Nordoel Flensburg", "Flensburg", Gesellschaft.NORDOEL, 0.42, 0.07, mutableListOf(
                t(Produkt.DIESEL, 20000, 0.35, 11000),
                t(Produkt.SUPER_E10, 15000, 0.50, 5500),
                t(Produkt.SUPER_E5, 10000, 0.65, 2200),
                t(Produkt.SUPER_PLUS, 6000, 0.55, 800)
            )),
            Station(4, "Shell Kiel-Wik", "Kiel", Gesellschaft.SHELL, 0.67, 0.31, mutableListOf(
                t(Produkt.DIESEL, 20000, 0.42, 12000),
                t(Produkt.SUPER_E10, 15000, 0.22, 6000),
                t(Produkt.SUPER_E5, 15000, 0.58, 3000),
                t(Produkt.SUPER_PLUS, 10000, 0.66, 1200)
            )),
            Station(5, "Willer Schleswig", "Schleswig", Gesellschaft.WILLER, 0.48, 0.19, mutableListOf(
                t(Produkt.DIESEL, 12000, 0.55, 4500),
                t(Produkt.SUPER_E10, 10000, 0.62, 3200),
                t(Produkt.SUPER_E5, 8000, 0.48, 1500)
            )),
            Station(6, "Boie Rendsburg", "Rendsburg", Gesellschaft.BOIE, 0.52, 0.33, mutableListOf(
                t(Produkt.DIESEL, 14000, 0.44, 5000),
                t(Produkt.SUPER_E10, 10000, 0.58, 3500),
                t(Produkt.SUPER_E5, 6000, 0.66, 1200),
                t(Produkt.SUPER_PLUS, 4000, 0.72, 400)
            )),
            Station(7, "OIL! Neumünster", "Neumünster", Gesellschaft.OIL, 0.59, 0.48, mutableListOf(
                t(Produkt.DIESEL, 18000, 0.52, 8500),
                t(Produkt.SUPER_E10, 12000, 0.30, 4200),
                t(Produkt.SUPER_E5, 8000, 0.60, 1600)
            )),
            Station(8, "Classic Itzehoe", "Itzehoe", Gesellschaft.CLASSIC, 0.44, 0.63, mutableListOf(
                t(Produkt.DIESEL, 12000, 0.68, 3800),
                t(Produkt.SUPER_E10, 10000, 0.55, 2800),
                t(Produkt.SUPER_E5, 6000, 0.62, 1000)
            )),
            Station(9, "Shell Lübeck-Mitte", "Lübeck", Gesellschaft.SHELL, 0.80, 0.71, mutableListOf(
                t(Produkt.DIESEL, 20000, 0.38, 11500),
                t(Produkt.SUPER_E10, 15000, 0.48, 5800),
                t(Produkt.SUPER_E5, 12000, 0.60, 2600),
                t(Produkt.SUPER_PLUS, 8000, 0.55, 1000)
            )),
            Station(10, "Nordoel Eckernförde", "Eckernförde", Gesellschaft.NORDOEL, 0.60, 0.23, mutableListOf(
                t(Produkt.DIESEL, 10000, 0.62, 3200),
                t(Produkt.SUPER_E10, 8000, 0.55, 2400),
                t(Produkt.SUPER_E5, 6000, 0.70, 900)
            )),
            Station(11, "Willer Kiel-Gaarden", "Kiel", Gesellschaft.WILLER, 0.71, 0.35, mutableListOf(
                t(Produkt.DIESEL, 16000, 0.28, 7000),
                t(Produkt.SUPER_E10, 12000, 0.52, 4500),
                t(Produkt.SUPER_E5, 8000, 0.58, 1800),
                t(Produkt.SUPER_PLUS, 5000, 0.65, 500)
            )),
            Station(12, "Boie Heide-Süd", "Heide", Gesellschaft.BOIE, 0.30, 0.50, mutableListOf(
                t(Produkt.DIESEL, 10000, 0.70, 3000),
                t(Produkt.SUPER_E10, 8000, 0.60, 2200),
                t(Produkt.SUPER_E5, 5000, 0.55, 800)
            )),
            Station(13, "OIL! Flensburg-Weiche", "Flensburg", Gesellschaft.OIL, 0.40, 0.10, mutableListOf(
                t(Produkt.DIESEL, 14000, 0.46, 6500),
                t(Produkt.SUPER_E10, 10000, 0.52, 3600),
                t(Produkt.SUPER_E5, 6000, 0.66, 1200),
                t(Produkt.SUPER_PLUS, 4000, 0.58, 350)
            )),
            Station(14, "Classic Neumünster-Nord", "Neumünster", Gesellschaft.CLASSIC, 0.61, 0.45, mutableListOf(
                t(Produkt.DIESEL, 12000, 0.58, 4200),
                t(Produkt.SUPER_E10, 10000, 0.44, 3000),
                t(Produkt.SUPER_E5, 6000, 0.60, 1100)
            )),
            Station(15, "Nordoel Husum-Ost", "Husum", Gesellschaft.NORDOEL, 0.31, 0.30, mutableListOf(
                t(Produkt.DIESEL, 12000, 0.50, 4000),
                t(Produkt.SUPER_E10, 8000, 0.62, 2600),
                t(Produkt.SUPER_E5, 6000, 0.55, 900)
            )),
            Station(16, "Shell Itzehoe-West", "Itzehoe", Gesellschaft.SHELL, 0.41, 0.65, mutableListOf(
                t(Produkt.DIESEL, 16000, 0.34, 7500),
                t(Produkt.SUPER_E10, 12000, 0.58, 4300),
                t(Produkt.SUPER_E5, 8000, 0.62, 1700),
                t(Produkt.SUPER_PLUS, 5000, 0.60, 550)
            ))
        )

        val fahrer = mutableListOf(
            Fahrer(1, "Joshua P.", 5, 5, 15, kammern = neueKammern()),
            Fahrer(2, "Hauke T.", 4, 4, 14, kammern = neueKammern()),
            Fahrer(3, "Kevin M.", 3, 6, 16, kammern = neueKammern()),
            Fahrer(4, "Miriam S.", 2, 10, 20, kammern = neueKammern())
        )

        val g = GameState(stationen = stationen, fahrer = fahrer)
        g.ereignisse.add(GameEvent(g.minuten, "Willkommen, Disponent! Prüfe zuerst das Maro-Dashboard – OIL! Heide läuft beim Diesel trocken."))
        return g
    }
}
