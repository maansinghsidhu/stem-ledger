# StemLedger (`stem-ledger`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #39 of 150 (Wave 2 · Position #9/30)
- **Package ID:** `com.northfield.stemledger`
- **Google Play Title (`<= 30` chars):** `StemLedger: Florist Stem Calc`
- **Cluster & Pillar:** `A5` — Independent Logistics, Events, Hospitality, Rental & Service Solopreneurs (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **90/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `stem-ledger-w0x66`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `stem-ledger`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#stem-ledger`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Stem recipes, wholesale bunch math, and cooler pull-lists offline.
- **Competitor Gap Verified:** Independent wedding florists report extreme frustration with bloated $30-$50/mo desktop-centric floral CRMs that require constant internet inside walk-in coolers, lack wholesale bunch-size rounding, and fail to separate hardgoods markup from perishable stem waste allowance.
- **Primary ASO Keyword:** `florist stem count calculator`
- **Secondary ASO Keywords:** `wedding flower recipe pricing`, `floral wholesale markup app`, `florist cooler pull list`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Recipe-Card Accordion Workbench (expandable arrangement recipe cards pinned above a floating wholesale-bunch & cooler-pull summary bar)**
- **Design Archetype:** Botanical Studio Workbench — alabaster vellum canvas, pressed-rose terracotta accent, and cool eucalyptus status pills
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#FBF9F5` · Dark Surface: `#141915`
  - Primary Accent: `#8C3B4A` · Secondary Accent: `#3E6B48`
- **Typography Pairing:** Cormorant Garamond Bold (editorial titles) + DM Sans Regular (tabular pricing) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Compose Canvas Bunch-Surplus Ring & Stem Allocation Bar visually showing used stems vs. leftover wholesale bunch stems across arrangements
- **Native Android Superpower:** Glance Cooler-Pull Progress Widget pinned to home screen for cold-storage packing days without unlocking the full editor
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Wholesale Bunch & Markup Engine: aggregates stem_qty across all event recipes (bridal bouquet, centerpieces, arch installations); applies waste_shrinkage_pct (e.g. 10%) and rounds up to whole wholesale_bunch_size (10/25/50 stems) to reveal exact surplus stems; computes retail_price = (stem_cost * floral_markup_3_5x) + (hardgoods_cost * hardgoods_markup_2x) + labor_pct + strike_fee.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline wedding stem-count recipe builder for 1 full event with zero login wall and zero ads
- Automatic wholesale bunch-size rounding (10/25-stem bundles) & shrinkage waste buffer calculator
- Interactive cooler pull-list checklist grouped by stem variety and color palette
- One-tap plain-text wholesaler order & CSV cost-breakdown share

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`stemledger_pro_monthly`): `$5.99/mo`
  - Annual Subscription (`stemledger_pro_yearly`): `$39.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`stemledger_pro_lifetime`): `$64.99`
- **Pro Features:**
- Gemini 2.5 Flash wholesaler invoice OCR & seasonal flower substitution generator from inspiration photos
- Cloud backup & freelance-designer device sync via Google Sign-In & Cloud Firestore
- Client-ready branded PDF Floral Proposal + separate Studio Cooler Pull & Recipe Sheet PDF
- Unlimited event archives, custom markup templates (3x/3.5x/4x) & wholesaler price-trend history
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Wholesaler Invoice & Inspiration Moodboard Parser (gemini-2.5-flash): extracts stem prices and bunch sizes from wholesaler invoice PDFs/photos or suggests seasonal stem substitution lists from a client inspiration photo via Photo Picker.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`wedding_events`, `arrangement_recipes`, `stem_catalog`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-build-bridal-bouquet-recipe.yaml`
- `.maestro/02-verify-wholesale-bunch-rounding.yaml`
- `.maestro/03-check-off-cooler-pull-list.yaml`
