# Tankstellen Disponent Schleswig-Holstein

Disponenten-Simulator einer Nahverkehrsspedition mit Sitz in **Hemmingstedt**. Keine klassischen Aufträge: Du überwachst per **Maro** die Füllstände aller Tankstellen und entscheidest selbst, welche Station wann mit welchen Produkten beliefert wird.

## APK bauen (GitHub Actions, ohne eigenen PC-Build)

1. Neues Repository unter deinem GitHub-Account (JoZo-1996) erstellen, z. B. `tankstellen-disponent`.
2. Alle Dateien dieses Projekts hochladen (Ordnerstruktur beibehalten, inkl. `.github/workflows/build.yml`).
3. Auf den Tab **Actions** gehen – der Workflow „Android APK Build" startet automatisch (oder per „Run workflow" manuell).
4. Nach ca. 5–10 Minuten unten beim fertigen Lauf das Artifact **TankstellenDisponent-APK** herunterladen.
5. ZIP entpacken, `app-debug.apk` aufs Tablet/Handy kopieren.
6. Beim Installieren „Unbekannte Quellen" / „Installation aus dieser Quelle erlauben" bestätigen.

## Spielprinzip

- **Maro Dashboard:** Alle Tanks mit Füllstand, effektivem Tagesverkauf und Reichweite. Prioritäten: 🔴 < 24 h kritisch · 🟠 < 48 h bald liefern · 🟡 < 96 h beobachten · 🟢 ausreichend.
- **Tourplanung:** Fahrer wählen (Schichtzeiten beachten!), Gesellschaft wählen, Stationen in Reihenfolge antippen.
- **Beladeplanung:** Tankzug mit 5 festen Kammern – K1 9.500 l, K2 13.200 l, K3 4.000 l, K4 7.000 l, K5 7.000 l (gesamt 40.700 l). Jede Kammer bekommt Produkt, Menge und Abladestelle.
- **Wichtige Regeln:**
  - Niemals ein Produkt anliefern, das die Station nicht führt (z. B. Super Plus ohne Anlage) – das Spiel blockt das.
  - Tanks werden bei Abgabe maximal zu **95 %** gefüllt. Zu viel geplant → **Restmenge bleibt in der Kammer!**
  - **Restware-Regel:** Solange Ware einer Gesellschaft im Zug ist, dürfen nur noch Tankstellen dieser Gesellschaft angefahren werden.
- **Simulation:** Wochentags-/Wochenend-Faktoren, Nachtflaute, Zufallsereignisse (Stau, Mehrverkauf, Tanklager-Wartezeit), Lenkzeit-Pausen nach 4,5 h Fahrt.
- **Statistik:** Geliefert, Kilometer, Kosten (1,35 €/km + 40 €/Stop), Erlöse (25 €/1.000 l), Leerstand.

Spielgeschwindigkeit im Hauptmenü: Pause / 1× / 10× / 60× Spielminuten pro Sekunde. Der Spielstand wird automatisch gespeichert (Room-DB) – offline spielbar.

## Technik

- Kotlin, Jetpack Compose, Material 3, MVVM
- Room (Spielstand als JSON via kotlinx.serialization)
- Navigation Compose, 8 Screens
- minSdk 26 (Android 8.0), targetSdk 34

## Struktur

```
app/src/main/java/de/jozo/tankdisponent/
├── MainActivity.kt
├── data/        Models.kt, World.kt (16 Stationen, 4 Fahrer), GameDb.kt
├── engine/      Engine.kt (Verbrauch, Touren, Ereignisse, Regeln)
└── ui/          GameViewModel.kt, Nav.kt, Ui.kt, theme/, screens/ (8 Screens)
```
