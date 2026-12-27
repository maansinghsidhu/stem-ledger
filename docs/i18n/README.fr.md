# StemLedger — Établi de Tiges, Bottes et Chambre Froide

**StemLedger** (`com.northfield.stemledger`) est un établi Android conçu pour les fleuristes indépendants de mariages et d'événements, fonctionnant 100 % hors ligne. Il permet de créer des recettes de compositions florales en chambre froide, d'arrondir les totaux de tiges à des tailles de bottes de grossiste réelles (10/12/25/50), de suivre précisément les pertes et excédents, de séparer les marges florales et matériel, et de vérifier les listes de préparation depuis l'écran d'accueil avec un widget Jetpack Glance.

## Fonctionnalités Principales
- **Établi de Recettes en Accordéon :** Bouquets de mariée, centres de table et arches cérémonielles extensibles avec barre de résumé flottante.
- **Moteur de Bottes et Marges en Gros :** Agrège les quantités de tiges par variété, ajoute des marges de perte configurables, arrondit aux bottes entières de grossiste et calcule les devis clients (`marge florale + marge matériel + main-d'œuvre + frais de livraison`).
- **Anneau d'Excédents et Écran d'Allocation :** Composant interactif Jetpack Compose `Canvas` pour visualiser les tiges nettes, la marge de perte et les surplus de bottes entières.
- **Liste de Chambre et Widget Glance :** Organisées par palette de couleurs (`IVORY`, `BLUSH`, `TERRACOTTA`, `EUCALYPTUS`, etc.) avec progression en temps réel sur l'écran d'accueil.
- **Studio Pro (Google Play Billing v8) :** Analyse de factures de grossistes et moodboards via Gemini 2.5 Flash avec sélecteur de photos sans permissions, PDF professionnels de propositions et chambres, archives illimitées et synchronisation optionnelle avec Google Cloud Firestore.

## Garantie de Confidentialité Local-First
Les calculs de recettes, le stockage local Room/SQLite, les exportations CSV/JSON et le widget de chambre fonctionnent 100 % hors ligne, sans publicité ni inscription obligatoire.

## Compilation à partir du Code Source
```bash
./gradlew assembleDebug
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```