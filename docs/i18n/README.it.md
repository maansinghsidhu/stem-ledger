# StemLedger — Documentazione in Italiano (it-IT)

**StemLedger** (`com.northfield.stemledger`) è un'applicazione Android offline-first progettata per fioristi di matrimoni ed eventi. Gestisci ricette di composizioni, arrotonda ai mazzi all'ingrosso (10/12/25/50), traccia scarti e surplus e verifica la lista prelievo della cella frigorifera con un widget Jetpack Glance.

## Funzionalità Principali
- **Banco Ricette a Fisarmonica:** Bouquet da sposa e centrotavola interattivi sopra una barra di riepilogo fluttuante.
- **Motore Ingrosso e Ricarico:** Arrotondamento automatico dei mazzi, buffer di scarto e calcolo del margine lordo.
- **Anello Surplus:** Analisi visiva di steli netti e mazzi interi in eccesso.
- **Lista Cella &amp; Widget:** Controllo rapido per palette di colori in celle frigorifere.
- **Studio Pro:** Parser fatture Gemini 2.5 Flash, PDF brandizzati e backup Google Cloud Firestore.

## Compilazione e Test
```bash
./gradlew assembleDebug
./gradlew lintDebug testDebugUnitTest
```
