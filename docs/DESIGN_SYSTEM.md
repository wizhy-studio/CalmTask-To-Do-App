# CalmTask — Design System Specification

CalmTask's design system embodies **Calm Productivity**: soft pastel lavender harmony, restrained elevation, generous breathing room, crisp legibility, and zero visual noise in both Light and Dark themes.

---

## 1. Color System & Semantic Tokens

**Rule**: Never hardcode hex values in feature screens. All UI code must consume `CalmTaskTheme.colors.*` (backed by `CompositionLocalProvider`) and synced `MaterialTheme.colorScheme.*`.

Note on Dynamic Color: Because CalmTask has a signature soft-lavender brand identity across Light and Dark modes, CalmTask uses its bespoke lavender/pastel `ColorScheme` by default rather than overriding brand colors with device wallpaper dynamic colors.

### 1.1 Light Mode Palette (Default)

| Semantic Token | Hex | Usage |
|----------------|-----|-------|
| `background` | `#F0EEF6` | App canvas / scaffold background (soft lavender mist) |
| `surface` | `#FFFFFF` | Primary cards, task rows, bottom navigation bar |
| `surfaceElevated` | `#FAF9FD` | Elevated sheets, popovers, modal dialogs, subtle card headers |
| `surfaceSubtle` | `#E6E2F0` | Input fills, unselected pill containers, progress bar tracks |
| `textPrimary` | `#342F40` | Titles, task titles, primary body text (11.5:1 on `#FFFFFF`) |
| `textSecondary` | `#6E698F` | Subtitles, descriptions, dates, secondary labels (4.9:1 on `#FFFFFF`) |
| `textMuted` | `#84809B` | Placeholders, completed strikethrough text, metadata *(adjusted slightly from `#9898AD` for stronger readability; `#9898AD` reserved for decorative/icon muted tones)* |
| `textMutedDecorative` | `#9898AD` | Subtle icons, inactive nav icons, secondary dividers |
| `primary` | `#6E698F` | Accessible primary action fill (FAB, Primary Button, active indicators) — crisp contrast with `#FFFFFF` text (`5.1:1`) |
| `onPrimary` | `#FFFFFF` | Text & icons on `primary` buttons/FAB |
| `accent` | `#B4B1CB` | Signature CalmTask lavender pastel accent (selected pills, soft highlights, active borders) |
| `onAccent` | `#342F40` | Text & icons on pastel `accent` containers |
| `success` | `#BBE3E3` | Positive / completed badge & progress fill container |
| `successForeground` | `#265D5D` | Accessible text/icon ink on `success` or white surfaces (`7.4:1` on `#FFFFFF`) |
| `highlight` | `#E3BBBD` | Important / medium-high highlight pastel container |
| `highlightForeground` | `#6E383C` | Accessible text/icon ink on `highlight` containers |
| `warning` | `#AF7670` | Destructive actions, overdue states, high-priority ink |
| `danger` | `#AF7670` | Destructive button/icon & error border |
| `dangerContainer` | `#F4E5E4` | Soft error/destructive container background |
| `border` | `#E2DFEC` | Subtle `1.dp` hairline borders around cards and inputs |
| `divider` | `#EAE7F2` | Horizontal section & row separators |

### 1.2 Dark Mode Palette (Intentional Twilight Lavender)

Dark Mode is NOT a color inversion — it preserves CalmTask's lavender serenity in deep, low-glare twilight tones with layered surface depth (`background` -> `surface` -> `surfaceElevated`).

| Semantic Token | Hex | Usage |
|----------------|-----|-------|
| `background` | `#181722` | Deep twilight indigo-charcoal canvas |
| `surface` | `#242230` | Primary cards, task rows, bottom bar |
| `surfaceElevated` | `#2C2939` | Bottom sheets, modals, dialogs, active cards |
| `surfaceSubtle` | `#322F42` | Input fills, unselected chips, progress bar tracks |
| `textPrimary` | `#F2F0F6` | Titles, task titles, primary body (`14.3:1` on `#181722`) |
| `textSecondary` | `#B9B5C9` | Subtitles, descriptions, dates (`7.8:1` on `#242230`) |
| `textMuted` | `#9691A9` | Placeholders, metadata, completed strikethrough (`4.7:1` on `#242230`) |
| `textMutedDecorative` | `#89849B` | Subtle inactive icons & secondary chrome |
| `primary` | `#8F8BAA` | Calm luminous lavender for primary buttons & FAB |
| `onPrimary` | `#181722` | High-contrast dark ink on `primary` fills (`5.8:1`) |
| `accent` | `#3D3952` | Soft muted lavender container for selected pills/nav indicator |
| `onAccent` | `#F2F0F6` | Crisp light ink on `accent` containers |
| `success` | `#7FB9B9` | Positive / completed accent & checkbox fill |
| `successForeground` | `#142A2A` | Dark ink on `success` fills (or `#9BD0D0` when used as text on dark surface) |
| `highlight` | `#B98287` | Important / warm rose-lavender highlight |
| `highlightForeground` | `#2B181A` | Ink on `highlight` containers |
| `warning` | `#C18A83` | Overdue / caution indicator |
| `danger` | `#D4958E` | Destructive ink & error borders (enhanced contrast on `#242230`) |
| `dangerContainer` | `#3A2628` | Soft dark rose container for error banners |
| `border` | `#353245` | Subtle `1.dp` edge definition for dark cards |
| `divider` | `#2E2B3D` | Soft hairline dividers |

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

**Font Families** *(bundled locally in `app/src/main/res/font/` via `font-util` in Phase 1)*:
- **Display / Headings**: `Outfit` — calm, contemporary geometric sans with gentle curves.
- **UI / Body / Labels**: `Plus Jakarta Sans` — crisp, warm, ultra-legible at small and medium sizes.

All sizes use `sp` so Android font-scaling accessibility works seamlessly. Minimum readable text is `12.sp`.

| Semantic Role | M3 Mapping | Font Family | Size | Weight | Line Height | Letter Spacing |
|---------------|------------|-------------|------|--------|-------------|----------------|
| **Screen Title** | `headlineMedium` | `Outfit` | `26.sp` | SemiBold (`600`) | `32.sp` | `-0.3.sp` |
| **Hero Greeting** | `headlineSmall` | `Outfit` | `22.sp` | SemiBold (`600`) | `28.sp` | `-0.2.sp` |
| **Section Title** | `titleMedium` | `Outfit` | `17.sp` | SemiBold (`600`) | `24.sp` | `0.sp` |
| **Task Title** | `bodyLarge` | `Plus Jakarta Sans` | `15.sp` | Medium (`500`) | `22.sp` | `0.sp` |
| **Body Copy** | `bodyMedium` | `Plus Jakarta Sans` | `14.sp` | Regular (`400`) | `21.sp` | `0.1.sp` |
| **Secondary Info** | `bodySmall` | `Plus Jakarta Sans` | `13.sp` | Regular (`400`) | `18.sp` | `0.15.sp` |
| **Metadata / Date** | `labelMedium` | `Plus Jakarta Sans` | `12.sp` | Medium (`500`) | `16.sp` | `0.2.sp` |
| **Button Label** | `labelLarge` | `Plus Jakarta Sans` | `14.sp` | SemiBold (`600`) | `20.sp` | `0.1.sp` |
| **Chip / Tag Label** | `labelMedium` | `Plus Jakarta Sans` | `12.sp` | Medium (`500`) | `16.sp` | `0.2.sp` |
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

## 7. Component Library Inventory (Implemented in Phase 1)

1. **Buttons**: `CalmPrimaryButton`, `CalmSecondaryButton` (outlined), `CalmTonalButton`, `CalmTextButton`, `CalmDestructiveButton`, `CalmFab` — all `48.dp+` height, ripple feedback, loading & disabled states.
2. **Cards**: `CalmCard` (standard surface + hairline border), `CalmElevatedCard` (summary/progress hero), `CalmInteractiveCard` (clickable with ripple).
3. **Inputs**: `CalmTextField` (single-line, label, supporting/error text, clear action), `CalmMultilineField` (description), `CalmSearchField` (pill-shaped, leading search icon, trailing clear button).
4. **Checkboxes**: `CalmTaskCheckbox` — `48.dp` touch target wrapping a `24.dp` animated circular ring that morphs into `success` mint fill with a spring-animated checkmark.
5. **Chips**: `CalmFilterChip`, `CalmPriorityBadge`, `CalmMetadataChip` (date/time/list pill).
6. **Task Row**: `CalmTaskRow` — canonical list item combining `CalmTaskCheckbox`, title (strikethrough + muted when completed), optional description preview, metadata pills (due date/time, list pill, priority badge), and subtle press state.
7. **Top App Bar**: `CalmTopBar` — clean transparent/surface-blended header respecting `statusBars` insets, optional back button (`Icons.AutoMirrored.Rounded.ArrowBack`), title, subtitle, and trailing actions.
8. **Navigation**: `CalmBottomNavBar` (Compact width `< 600.dp`, respects `navigationBars` insets) + `CalmNavigationRail` (Medium/Expanded width `>= 600.dp`).
9. **Modals & Bottom Sheets**: `CalmConfirmDialog` (standard & destructive confirmation) + `CalmBottomSheet` (`ModalBottomSheet` with `28.dp` top corners, subtle drag handle, `imePadding()`).
10. **Feedback & State Foundations**:
    - `CalmSnackbarHost` (success, neutral, error, and Undo action variants).
    - `CalmLoadingState` (calm subtle indicator + optional label).
    - `CalmEmptyState` (soft tinted circular emblem, clear title, concise explanation, optional primary CTA button).
    - `CalmErrorState` (human-readable message, gentle icon, Retry CTA).
    - `CalmSuccessBanner` / inline feedback for completed milestones.
