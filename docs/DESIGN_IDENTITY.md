# StemLedger (`com.northfield.stemledger`) — Design Identity

## 1. Brand Archetype & Mood
- **Archetype:** *Botanical Studio Workbench* — tactile alabaster vellum paper, pressed-rose terracotta editorial ink, and cool eucalyptus status accents inspired by a wedding florist's studio worktable and wholesale cooler clipboard.
- **Anti-Slop Guarantee:** Built from scratch around a **Recipe-Card Accordion Workbench** pinned above a **Floating Wholesale-Bunch & Cooler-Pull Summary Bar** — zero generic purple Material templates, zero cramped bottom tab bars, zero forced login walls.

## 2. Color System (WCAG AA `>= 4.5:1` Verified Light & Dark)
| Token | Light Mode | Dark Mode | Role |
|---|---|---|---|
| `background` / `surface` | `#FBF9F5` (Alabaster Vellum) | `#141915` (Cooler Slate Night) | Primary workbench canvas |
| `surfaceContainer` | `#F2EDE3` | `#1C231D` | Recipe cards & accordion headers |
| `surfaceContainerHigh` | `#E8E1D3` | `#252E27` | Floating summary bar & modal sheets |
| `onSurface` | `#1D211E` | `#F2EFE9` | Primary headings & stem counts |
| `onSurfaceVariant` | `#4A524C` | `#BFC7C0` | Secondary labels & wholesaler notes |
| `primary` | `#8C3B4A` (Pressed-Rose Terracotta) | `#E8A3AE` | Primary CTAs, active recipe accent, used stems ring arc |
| `onPrimary` | `#FFFFFF` | `#4B1320` | Text/icons on primary |
| `primaryContainer` | `#F6DCE0` | `#6D2937` | Active recipe chip & pro highlight |
| `onPrimaryContainer` | `#4E1622` | `#FDE8EB` | Text on primaryContainer |
| `secondary` | `#3E6B48` (Cool Eucalyptus) | `#9FD1A8` | Cooler-pull packed badges, surplus bunch ring arc |
| `onSecondary` | `#FFFFFF` | `#11351B` | Text/icons on secondary |
| `secondaryContainer` | `#DCEADC` | `#275031` | Packed status pills & eucalyptus tags |
| `onSecondaryContainer` | `#193821` | `#DFF2E2` | Text on secondaryContainer |
| `tertiary` | `#7A5424` (Floral Wire Brass) | `#E4BD8A` | Shrinkage/waste buffer ring arc & hardgoods accent |
| `onTertiary` | `#FFFFFF` | `#422A0B` | Text/icons on tertiary |
| `tertiaryContainer` | `#F4E3CC` | `#5F4019` | Waste allowance & bunch-rounding callouts |
| `onTertiaryContainer` | `#3F280A` | `#FCEFD9` | Text on tertiaryContainer |
| `error` | `#B3261E` | `#F2B8B5` | Validation & destructive alerts |

- **Material You Dynamic Color:** Supported as an opt-in toggle in Settings (default `false` so the Botanical Studio palette stays unmistakable on launch and store screenshots).

## 3. Typography Pairing (`res/font/` + `tnum`)
- **Display / Editorial Titles:** `Cormorant Garamond` (`cormorant_garamond.ttf`, Bold/SemiBold) for event names, arrangement headers, and grand retail quote figures.
- **UI Body & Tabular Pricing:** `DM Sans` (`dm_sans.ttf`, Regular/Medium/Bold) with `fontFeatureSettings = "tnum"` on every stem count, wholesale bunch multiplier, waste buffer percentage, and dollar amount so columns align cleanly across `1.0x–1.5x` system font scaling.

## 4. Signature Interactive Control (`BunchSurplusCanvas`)
- **Bunch-Surplus Ring:** Custom Compose `Canvas` radial gauge showing exact proportions of **Net Recipe Stems** (`#8C3B4A`), **Shrinkage Buffer Stems** (`#7A5424`), and **Wholesale Bunch Surplus Stems** (`#3E6B48`) with animated spring sweeps.
- **Stem Allocation Bar:** Stacked horizontal proportional bar beneath the ring mapping each stem variety's recipe usage against whole-bunch capacity (`ceil((net + waste) / bunchSize) * bunchSize`). Tapping any variety arc or bar triggers `HapticFeedbackType.TextHandleMove` and inspects surplus stems available for tuck-ins/boutonnieres.

## 5. Native Android Superpowers
1. **Glance Cooler-Pull Progress Widget** (`CoolerPullGlanceWidget`): Home-screen widget showing event name, packed vs. total stems, remaining whole bunches to pull, and one-tap deep link directly into the Cooler Pull checklist.
2. **App Shortcuts (`shortcuts.xml`)**: Long-press launcher shortcuts to jump straight to *New Arrangement Recipe* or *Cooler Pull Checklist*.
3. **Zero-Permission Android Photo Picker**: Import wholesaler invoices or client inspiration moodboards for Gemini 2.5 Flash parsing without requesting `READ_MEDIA_IMAGES`.
