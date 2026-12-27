# StemLedger — Dokumentation auf Deutsch (de-DE)

**StemLedger** (`com.northfield.stemledger`) ist ein Offline-First-Android-Werkbank-Tool für unabhängige Event- und Hochzeitsfloristen. Erstellen Sie Blumenrezepte, runden Sie Mengen auf Großhandelsbunde (10/12/25/50) auf, steuern Sie Schwund und Überschüsse und verwalten Sie Kühlraum-Kommissionierlisten direkt mit einem Jetpack Glance-Widget.

## Kernfunktionen
- **Rezept-Karten-Akkordeon:** Interaktive Brautsträuße und Centerpieces über einer Live-Zusammenfassungsleiste.
- **Großhandels- &amp; Markup-Engine:** Automatische Bunde-Rundung, Abfallpuffer und detaillierte Marge-Berechnung.
- **Bunch-Surplus Ring:** Visuelle Analyse von Nettostielen und Restbunden.
- **Kühlraum-Checkliste &amp; Widget:** Schnelle Kontrolle in kalten Lagerräumen nach Farbpalette.
- **Studio Pro:** Gemini 2.5 Flash Rechnungs-Parser, gebrandete PDFs und Google Cloud Firestore-Backup.

## Build &amp; Test
```bash
./gradlew assembleDebug
./gradlew lintDebug testDebugUnitTest
```
