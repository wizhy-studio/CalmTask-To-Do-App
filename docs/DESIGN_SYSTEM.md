# CalmTask — Design System Specification

CalmTask's design system embodies **Calm Productivity**: soft pastel lavender harmony, restrained elevation, generous breathing room, crisp legibility, and zero visual noise in both Light and Dark themes.

---

## 1. Color System & Semantic Tokens

**Rule**: Never hardcode hex values in feature screens. All UI code must consume `CalmTaskTheme.colors.*` (backed by `CompositionLocalProvider`) and synced `MaterialTheme.colorScheme.*`.

Note on Dynamic Color: Because CalmTask has a signature soft-lavender brand identity across Light and Dark modes, CalmTask uses its bespoke lavender/pastel `ColorScheme` by default rather than overriding brand colors with device wallpaper dynamic colors.

### 1.1 Light Mode Palette (Default — Verified WCAG AA `>= 4.5:1`)

| Semantic Token | Hex | Usage |
|----------------|-----|-------|
| `background` | `#F0EEF6` | App canvas / scaffold background (soft lavender mist) |
| `surface` | `#FFFFFF` | Primary cards, task rows, bottom navigation bar |
| `surfaceElevated` | `#FAF9FD` | Elevated sheets, popovers, modal dialogs, subtle card headers |
| `surfaceSubtle` | `#E6E2F0` | Input fills, unselected pill containers, progress bar tracks |
| `textPrimary` | `#342F40` | Titles, task titles, primary body text |
| `textSecondary` | `#5B567A` | Subtitles, descriptions, dates, secondary labels (refined in Phase 9 for WCAG AA across all surfaces) |
| `textMuted` | `#666180` | Placeholders, completed strikethrough text, metadata (WCAG AA compliant on `#FFFFFF` and `#F0EEF6`) |
| `textMutedDecorative` | `#9898AD` | Subtle decorative icons, inactive nav icons, secondary dividers |
| `primary` | `#655F88` | Accessible primary action fill (FAB, Primary Button, active indicators) — crisp contrast with `#FFFFFF` text |
| `onPrimary` | `#FFFFFF` | Text & icons on `primary` buttons/FAB |
| `accent` | `#B4B1CB` | Signature CalmTask lavender pastel accent (selected pills, soft highlights, active borders) |
| `onAccent` | `#342F40` | Text & icons on pastel `accent` containers |
| `success` | `#BBE3E3` | Positive / completed badge & progress fill container |
| `successForeground` | `#235959` | Accessible text/icon ink on `success` or white surfaces |
| `highlight` | `#E3BBBD` | Important / medium-high highlight pastel container |
| `highlightForeground` | `#693539` | Accessible text/icon ink on `highlight` containers |
| `warning` | `#934F49` | Destructive actions, overdue states, high-priority ink |
| `danger` | `#934F49` | Destructive button/icon & error border |
| `dangerContainer` | `#F5E6E5` | Soft error/destructive container background |
| `border` | `#E2DFEC` | Subtle `1.dp` hairline borders around cards and inputs |
| `divider` | `#EAE7F2` | Horizontal section & row separators |

### 1.2 Dark Mode Palette (Intentional Twilight Lavender — Verified WCAG AA `>= 4.5:1`)

Dark Mode is NOT a color inversion — it preserves CalmTask's lavender serenity in deep, low-glare twilight tones with layered surface stepping (`background` -> `surface` -> `surfaceElevated`) and crisp hairline borders rather than heavy drop shadows.

| Semantic Token | Hex | Usage |
|----------------|-----|-------|
| `background` | `#181722` | Deep twilight indigo-charcoal canvas |
| `surface` | `#242230` | Primary cards, task rows, bottom bar |
| `surfaceElevated` | `#2C2939` | Bottom sheets, modals, dialogs, active cards (no M3 tonal wash) |
| `surfaceSubtle` | `#322F42` | Input fills, unselected chips, progress bar tracks |
| `textPrimary` | `#F2F0F6` | Titles, task titles, primary body |
| `textSecondary` | `#B9B5C9` | Subtitles, descriptions, dates |
| `textMuted` | `#A49FB8` | Placeholders, metadata, completed strikethrough (refined in Phase 9 for WCAG AA on `#242230` & `#322F42`) |
| `textMutedDecorative` | `#89849B` | Subtle inactive icons & secondary chrome |
| `primary` | `#9F9BBC` | Calm luminous lavender for primary buttons & FAB |
| `onPrimary` | `#181722` | High-contrast dark ink on `primary` fills |
| `accent` | `#3D3952` | Soft muted lavender container for selected pills/nav indicator |
| `onAccent` | `#F2F0F6` | Crisp light ink on `accent` containers |
| `success` | `#7FB9B9` | Positive / completed accent & checkbox fill |
| `successForeground` | `#132929` | High-contrast ink on `success` fills |
| `highlight` | `#D8A5AA` | Important / warm rose-lavender highlight |
| `highlightForeground` | `#271517` | High-contrast ink on `highlight` containers |
| `warning` | `#C18A83` | Overdue / caution indicator |
| `danger` | `#D4958E` | Destructive ink & error borders |
| `dangerContainer` | `#3A2628` | Soft dark rose container for error banners |
| `border` | `#353245` | Subtle `1.dp` edge definition for dark cards |
| `divider` | `#2E2B3D` | Soft hairline dividers |

### 1.2.1 Curated List Accent Pairs (`CalmPalette` / `CalmListStyle.kt`)

| Accent Key | Light Container | Dark Container |
|------------|-----------------|----------------|
| `lavender` | `#DDD9EE` | `#3C3854` |
| `mint` | `#CDECEC` | `#264042` |
| `blush` | `#F0D5D7` | `#472F34` |
| `sky` | `#D5E3F2` | `#28394A` |
| `peach` | `#F2DFD3` | `#47362D` |
| `sage` | `#D8E8DC` | `#2B3F31` |

### 1.3 System Theme Behavior
- **Default**: `ThemeMode.LIGHT` on first launch (explicitly per CalmTask product spec).
- **Modes**: `LIGHT`, `DARK`, `SYSTEM` (follows `isSystemInDarkTheme()`).
- **Status/Navigation Bars**: Edge-to-edge transparent system bars with dynamic light/dark icon polarity synced to resolved theme.

### 1.4 Priority Visual Coding (Never Color-Only)
Every priority displays **both** a tinted pill/dot AND an explicit text label + semantic icon:
- **High**: `danger` tint + `"High"` label + `Flag` icon.
- **Medium**: `highlight` tint + `"Medium"` label + `Schedule` / `HorizontalRule` accent icon.
- **Low**: `accent`/`surfaceSubtle` tint + `"Low"` label + subtle `ArrowDownward` / dot indicator.

---

## 2. Typography System

**Font Families** *(bundled locally in `app/src/main/res/font/outfit.ttf` and `plus_jakarta_sans.ttf`)*:
- **Display / Headings**: `Outfit` — calm, contemporary geometric sans with gentle curves.
- **UI / Body / Labels**: `Plus Jakarta Sans` — crisp, warm, ultra-legible at small and medium sizes.

All sizes use `sp` so Android font-scaling accessibility works seamlessly. Minimum readable text is `12.sp`.

| Semantic Role | M3 Mapping | Font Family | Size | Weight | Line Height | Letter Spacing |
|---------------|------------|-------------|------|--------|-------------|----------------|
| **Hero Display** | `displaySmall` | `Outfit` | `30.sp` | SemiBold (`600`) | `38.sp` | `-0.4.sp` |
| **Screen Title** | `headlineMedium` | `Outfit` | `26.sp` | SemiBold (`600`) | `32.sp` | `-0.3.sp` |
| **Hero Greeting** | `headlineSmall` | `Outfit` | `22.sp` | SemiBold (`600`) | `28.sp` | `-0.2.sp` |
| **Card / Detail Title** | `titleLarge` | `Outfit` | `20.sp` | SemiBold (`600`) | `26.sp` | `-0.1.sp` |
| **Section Title** | `titleMedium` | `Outfit` | `17.sp` | SemiBold (`600`) | `24.sp` | `0.sp` |
| **Subsection Header** | `titleSmall` | `Plus Jakarta Sans` | `15.sp` | SemiBold (`600`) | `20.sp` | `0.sp` |
| **Task Title** | `bodyLarge` | `Plus Jakarta Sans` | `15.sp` | Medium (`500`) | `22.sp` | `0.sp` |
| **Body Copy** | `bodyMedium` | `Plus Jakarta Sans` | `14.sp` | Regular (`400`) | `21.sp` | `0.1.sp` |
| **Secondary Info** | `bodySmall` | `Plus Jakarta Sans` | `13.sp` | Regular (`400`) | `18.sp` | `0.15.sp` |
| **Button Label** | `labelLarge` | `Plus Jakarta Sans` | `14.sp` | SemiBold (`600`) | `20.sp` | `0.1.sp` |
| **Metadata / Chips / Dates** | `labelMedium` | `Plus Jakarta Sans` | `12.sp` | Medium (`500`) | `16.sp` | `0.2.sp` |
| **Navigation Label** | `labelSmall` | `Plus Jakarta Sans` | `12.sp` | Medium (`500`) | `16.sp` | `0.15.sp` |

---

## 3. Spacing Scale (8.dp Base Grid)

Centralized in `CalmSpacing`:

| Token | Value | Primary Usage |
|-------|-------|---------------|
| `xxs` | `4.dp` | Tight icon-to-label micro gaps, chip inner vertical padding |
| `xs` | `8.dp` | Gap between sibling chips, compact metadata spacing |
| `sm` | `12.dp` | Gap between task cards in list, internal row spacing |
| `md` | `16.dp` | Standard card padding, horizontal screen margin on compact phones |
| `lg` | `20.dp` | Screen horizontal padding (preferred generous calm margin), dialog padding |
| `xl` | `24.dp` | Section spacing, bottom sheet content padding |
| `xxl` | `32.dp` | Major vertical rhythm breaks, empty-state illustration spacing |
| `xxxl` | `48.dp` | Hero breathing room, bottom scroll clearance above FAB |

---

## 4. Corner-Radius Scale

Centralized in `CalmRadius` — rounded and refined, intentionally differentiated by component scale:

| Token | Value | Components |
|-------|-------|------------|
| `xs` | `8.dp` | Priority badges, small status tags |
| `sm` | `12.dp` | Text inputs, secondary/outlined buttons, nav indicator pill |
| `md` | `16.dp` | Task cards, summary cards, primary buttons, FAB |
| `lg` | `20.dp` | Feature cards (Today Progress card, List overview cards) |
| `xl` | `24.dp` | Modal dialogs (`AlertDialog`) |
| `sheetTop` | `28.dp` | Top corners of `ModalBottomSheet` |
| `pill` | `999.dp` | Filter chips, progress bar track/fill, circular checkboxes |

---

## 5. Borders & Elevation Rules

CalmTask prioritizes **surface contrast + subtle `1.dp` borders** over heavy drop shadows:

- **Borders (`CalmBorder`)**:
  - Default card/input border: `1.dp` in `colors.border`.
  - Focused input / selected card border: `1.5.dp` in `colors.primary`.
  - Error input border: `1.5.dp` in `colors.danger`.
  - Hairline divider: `1.dp` in `colors.divider`.
- **Elevation (`CalmElevation`)**:
  - `none = 0.dp`: Flat sections, background containers, inputs.
  - `subtle = 1.dp`: Task rows and standard cards (paired with `1.dp` border in Dark Mode where shadows are less visible).
  - `card = 2.dp`: Today Progress summary card, active elevated cards.
  - `floating = 4.dp`: Floating Action Button, Snackbars.
  - `overlay = 6.dp`: Modal bottom sheets & dialogs.

---

## 6. Iconography & Touch Targets

- **Single Consistent Family**: **Material Icons Rounded** (`Icons.Rounded.*` and `Icons.AutoMirrored.Rounded.*` for directional back/forward arrows).
  - Active navigation / primary filled states: `Icons.Rounded.*` (solid/filled).
  - Inactive navigation / secondary chrome: `Icons.Outlined.*` (where paired) or muted-tint `Icons.Rounded.*` consistently across the entire navigation bar.
- **Icon Size Scale (`CalmIconSize`)**:
  - `xs = 16.dp`: Inline metadata icons (calendar, clock, list dot).
  - `sm = 20.dp`: Chip leading icons, inline row actions.
  - `md = 24.dp`: Navigation icons, top bar actions, FAB icon, checkbox glyph.
  - `lg = 32.dp`: List card category icon.
  - `hero = 56.dp`: Empty-state & error-state focal emblems.
- **Touch Target Minimum**: Every interactive element (`Button`, `IconButton`, `Checkbox`, `Chip`, `TaskRow`, `NavigationBarItem`) enforces at least `48.dp x 48.dp` via `minimumInteractiveComponentSize()`.

---

## 7. Component Library Inventory (Implemented)

1. **Buttons (`CalmButtons.kt`)**: `CalmPrimaryButton`, `CalmSecondaryButton` (outlined), `CalmTonalButton`, `CalmTextButton`, `CalmDestructiveButton`, `CalmFab` — unified `CalmRadius.md` (`16.dp`) rectangular geometry, `CalmDimensions.buttonHeight` (`50.dp`), ripple feedback, loading & disabled states.
2. **Cards (`CalmCards.kt`)**: `CalmCard`, `CalmElevatedCard`, `CalmInteractiveCard` — clean surface stepping + hairline borders in Dark Mode, full disabled state support.
3. **Inputs (`CalmInputs.kt`)**: `CalmTextField`, `CalmMultilineField`, `CalmSearchField` (pill-shaped, `ImeAction.Search` with focus clear, `48.dp` clear button).
4. **Checkboxes (`CalmCheckbox.kt`)**: `CalmTaskCheckbox` — `48.dp` touch target with `Modifier.toggleable(role = Role.Checkbox)` wrapping a `24.dp` animated circular ring that morphs into `success` mint fill with a checkmark.
5. **Chips (`CalmChips.kt`)**: `CalmFilterChip` (`1.5.dp` selected border), `CalmPriorityBadge`, `CalmMetadataChip` (date/time/list pill).
6. **Task Row (`CalmTaskRow.kt`)**: `CalmTaskRow` + `CalmTaskItemWithActions` — canonical list item combining `CalmTaskCheckbox`, title, optional description preview, metadata pills, overflow menu (`Edit`, `Move to list`, `Restore`, `Delete`), and reduced-motion-aware completion transitions.
7. **Top App Bar (`CalmTopBar.kt`)**: Edge-to-edge header respecting `statusBars` insets, `heading()` semantics on titles, optional `48.dp` back button (`Icons.AutoMirrored.Rounded.ArrowBack`), subtitle, and trailing actions.
8. **Navigation (`CalmNavigation.kt`)**: `CalmBottomNavBar` (`< 600.dp`, respects `navigationBars` insets) + vertically scrollable `CalmNavigationRail` (`>= 600.dp`).
9. **Modals & Bottom Sheets (`CalmDialogsAndSheets.kt`)**: `CalmConfirmDialog` + `CalmBottomSheet` (`28.dp` top corners, `heading()` title semantics, `imePadding()`, zero unintended M3 tonal wash in Dark Mode).
10. **Feedback & State Foundations (`CalmStateFeedback.kt`)**: `CalmSnackbarHost`, `CalmLoadingState`, `CalmEmptyState`, `CalmErrorState`, `CalmSuccessBanner`, and `CalmThemeModeSelector` (`selectableGroup()` + `selectable()`).

---

## 8. Accessibility & Responsive Standards (Verified in Phase 9)

- **WCAG AA Contrast**: All semantic foreground/background pairs across Light & Dark modes pass `>= 4.5:1` (enforced via W3C relative luminance unit tests in `AccessibilityResponsiveRobolectricTest`).
- **Touch Targets**: `CalmDimensions.minTouchTarget = 48.dp` enforced explicitly on all interactive controls and `IconButton`s.
- **Screen Reader Semantics**: `heading()` on screen/sheet/section headers, `Role.Checkbox` on task checkboxes, single merged `Role.Switch` on Settings delete confirmation, and `selectableGroup()` / `selectable()` on segmented & picker option groups.
- **Responsive Breakpoints (`CalmDimensions`)**: `compactBreakpoint = 600.dp` (switches `CalmBottomNavBar` to scrollable `CalmNavigationRail`), `maxReadingWidth = 720.dp` centered on wide screens; verified across `320dp`, `412dp`, `480dp`, `840dp`, `640×360dp` landscape, and `1.6x` font scale.
- **Reduced Motion**: `LocalCalmReducedMotion` reads Android `ANIMATOR_DURATION_SCALE == 0f` and collapses Compose animations to instant snaps when enabled.
