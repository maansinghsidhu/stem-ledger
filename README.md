# StemLedger — Florist Stem Count, Wholesale Bunch & Cooler Pull Workbench

**StemLedger** (`com.northfield.stemledger`) is an offline-first Android workbench built for independent wedding and event florists. Build arrangement recipes inside walk-in coolers, round stem totals up to real wholesale bunch sizes (10/12/25/50), track exact shrinkage and surplus stems, separate floral vs. hardgoods markups, and check off cooler pull lists from your home screen with a Jetpack Glance widget.

## Core Capabilities
- **Recipe-Card Accordion Workbench:** Expandable bridal bouquets, centerpieces, and ceremony installations pinned above a floating wholesale-bunch & cooler-pull summary bar.
- **Wholesale Bunch & Markup Engine:** Aggregates stem quantities across every arrangement, adds configurable waste/shrinkage buffers, rounds up to whole wholesale bunches to surface exact surplus stems, and computes client retail quotes (`floral markup + hardgoods markup + labor + strike fee`).
- **Bunch-Surplus Ring & Allocation Canvas:** Interactive Jetpack Compose `Canvas` visualizing net stems, shrinkage buffer, and leftover wholesale bunch stems across varieties.
- **Cooler Pull Checklist & Glance Widget:** Grouped by color palette (`IVORY`, `BLUSH`, `TERRACOTTA`, `EUCALYPTUS`, etc.) with live home-screen widget progress.
- **Studio Pro (Google Play Billing v8):** Gemini 2.5 Flash wholesaler invoice & inspiration moodboard parsing via zero-permission Photo Picker, branded Client Proposal & Cooler Pull PDFs, unlimited event archives, and optional Google Cloud Firestore sync.

## Privacy & Local-First Guarantee
Core recipe math, Room SQLite storage, CSV/JSON exports, and the Cooler Pull widget work 100% offline with zero ads and zero forced sign-in.

## Build From Source
```bash
./gradlew assembleDebug
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```
