# CalmTask — Project Rules & Engineering Standards

This document governs every phase of CalmTask development. All code, design decisions, and modifications must adhere to these rules.

---

## 1. Phased Execution Governance

1. **One Phase at a Time**: Execute only the currently authorized phase (Phase 0 through Phase 11). Never begin the next phase until the user explicitly sends `PROCEED` or `NEXT`.
2. **No Early Feature Creep**: Do not implement features belonging to future phases or V2 prematurely.
3. **Runnable Baseline After Every Phase**: The application must compile cleanly (`compile_applet`) and pass unit/Robolectric verification (`gradle :app:testDebugUnitTest`) before a phase is declared complete.
4. **Phase Handoff Protocol**: At the end of every phase, report completed work, modified/created files, architectural decisions, risks/issues, verification performed, and the exact next phase — then stop and wait.

---

## 2. Core Engineering Rules

| # | Rule | Enforcement |
|---|------|-------------|
| 1 | **Inspect before modifying** | Always inspect existing code and docs before changing files. |
| 2 | **Surgical updates** | Do not rewrite unrelated modules for small changes. |
| 3 | **Respect file boundaries** | Never modify unrelated files, signing configs, keystores, or build output paths. |
| 4 | **Reuse components** | Use centralized CalmTask components (`ui/components/`) instead of duplicating UI. |
| 5 | **No duplicate components** | One canonical implementation per UI role (button, card, task row, sheet, dialog). |
| 6 | **No duplicate tokens** | All colors, typography, spacing, radius, borders, and elevation live in `ui/theme/`. |
| 7 | **Zero hardcoded styling** | Never scatter hex colors or magic `dp` constants inside feature screens. |
| 8 | **Preserve functionality** | Never remove working functionality without explicit user approval. |
| 9 | **Keep files modular** | Keep source files focused and ideally under 500 lines; split cleanly by responsibility. |
| 10 | **Fix before closing** | Resolve all build, lint, or runtime issues before completing a phase. |
| 11 | **Document technical choices** | When a non-blocking technical decision is needed, choose the cleanest maintainable option and document it in `/docs/`. |
| 12 | **Escalate product changes** | Stop and ask before making any assumption that alters core product requirements. |
| 13 | **Function over ornament** | Never sacrifice usability, contrast, or functionality for visual decoration. |

---

## 3. Android & Jetpack Compose Standards

- **Language & UI**: 100% Kotlin + Jetpack Compose + Material Design 3. No XML screen layouts.
- **State Management**: MVVM with `ViewModel`, unidirectional data flow, `StateFlow`, and `collectAsStateWithLifecycle()`. Business logic stays in `domain/` and `data/`, never inside Composables.
- **Dependency Injection**: Simple manual constructor injection via an `AppContainer` (`CalmTaskAppContainer`) initialized cleanly in `CalmTaskApplication` / `MainActivity`. No heavy DI framework (Hilt/Dagger) in V1.
- **Persistence**: Local-only for V1 — Room SQLite (`tasks`, `task_lists`) via KSP + DataStore Preferences (`themeMode`, user settings). Always return `Flow<T>` from DAOs and mark mutations `suspend`. Never call DAOs from Composables.
- **Typography**: Custom Google Fonts bundled locally in `app/src/main/res/font/` via `font-util` CLI (`Outfit` + `Plus Jakarta Sans`). Never use `ui-text-google-fonts`.
- **Edge-to-Edge & Safe Areas**: Mandatory `enableEdgeToEdge()` and proper `WindowInsets` (`safeDrawing`, `navigationBars`, `ime`) so nothing clips behind notches or gesture bars.
- **Responsive Design**: Mobile-first (`Compact`), gracefully adapting to `Medium` and `Expanded` (tablets/foldables) via `BoxWithConstraints` / Window Size Classes (`NavigationBar` -> `NavigationRail`, centered max-width reading columns `<= 600.dp`–`840.dp`).
- **Accessibility**: Minimum `48.dp x 48.dp` touch targets (`minimumInteractiveComponentSize()`), WCAG AA contrast in both Light and Dark modes, meaningful `contentDescription`s, semantic states (never color-only indicators), and reduced-motion awareness.
- **UI Identification & Resources**:
  - Every interactive Compose control gets a `snake_case` `Modifier.testTag(...)`.
  - Every user-facing string lives in `res/values/strings.xml` with descriptive IDs.
  - Drawables use `ic_` / descriptive prefixes.
- **API Compatibility (`minSdk = 24`)**: Do not call API 26+ `java.time.*` APIs without desugaring. Store calendar dates as ISO-8601 `"YYYY-MM-DD"` strings and times as `"HH:mm"` strings; perform date math in a dedicated, unit-tested `CalmDateUtils` helper using `java.util.Calendar`.
- **Permissions & Privacy**: Zero dangerous permissions required in V1. Strictly local storage; zero network traffic, analytics, or credentials.

---

## 4. V1 Scope Boundaries (Strictly Excluded Until V2)

The following are intentionally out of scope for V1 (Phases 0–11):
- Login, authentication, user accounts
- Cloud database, cloud backup, multi-device sync
- Subtasks, recurring tasks, reminders, push notifications
- Tags, notes, file attachments
- Calendar / Google Calendar integration
- Home-screen widgets
- AI task entry, AI task breakdown, productivity insights
- Sharing & multi-user collaboration

---

## 5. Safety & Backup Discipline

- Never create backup file copies inside the source tree.
- Never modify `debug.keystore`, `debug.keystore.base64`, `signingConfigs`, or `buildTypes` signing assignments.
- Never create or modify `local.properties`.
- Never run `gradle clean` unless explicitly required as a last resort.
