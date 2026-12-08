---
name: SportFlow
description: "Official Swiss Olympic Timing Ledger — a high-contrast, hairline-ruled operational workspace for sports competition administration, federation verification, and live match scoring."
colors:
  timing-vermilion: "#C83E2B"
  vermilion-deep: "#A83222"
  vermilion-tint: "#FCECE9"
  verified-emerald: "#0B6B3A"
  verified-mint: "#E6F4EC"
  pending-amber: "#92400E"
  pending-cream: "#FEF3C7"
  rejected-crimson: "#A6261B"
  rejected-blush: "#FCE8E6"
  charcoal-ink: "#111615"
  pine-slate: "#3D4742"
  ash-slate: "#4A544F"
  hairline-stone: "#D5DBD7"
  row-rule: "#E8ECE9"
  rail-hover: "#E7EBE8"
  mineral-graphite: "#ECEFED"
  slate-mist: "#F2F4F2"
  daylight-chalk: "#F7F8F7"
  ledger-white: "#FFFFFF"
typography:
  display:
    fontFamily: "Public Sans, system-ui, -apple-system, BlinkMacSystemFont, sans-serif"
    fontSize: "2rem"
    fontWeight: 700
    lineHeight: 1
    letterSpacing: "-0.02em"
    fontFeature: "tnum"
  headline:
    fontFamily: "Public Sans, system-ui, -apple-system, BlinkMacSystemFont, sans-serif"
    fontSize: "1.5rem"
    fontWeight: 700
    lineHeight: 1.5
    letterSpacing: "-0.02em"
    fontFeature: "tnum"
  title:
    fontFamily: "Public Sans, system-ui, -apple-system, BlinkMacSystemFont, sans-serif"
    fontSize: "1.25rem"
    fontWeight: 600
    lineHeight: 1.5
    letterSpacing: "-0.02em"
  athlete:
    fontFamily: "Public Sans, system-ui, -apple-system, BlinkMacSystemFont, sans-serif"
    fontSize: "1.0625rem"
    fontWeight: 600
    lineHeight: 1.5
  sheet-title:
    fontFamily: "Public Sans, system-ui, -apple-system, BlinkMacSystemFont, sans-serif"
    fontSize: "0.9375rem"
    fontWeight: 600
    lineHeight: 1.5
  body:
    fontFamily: "Public Sans, system-ui, -apple-system, BlinkMacSystemFont, sans-serif"
    fontSize: "1rem"
    fontWeight: 400
    lineHeight: 1.5
  body-compact:
    fontFamily: "Public Sans, system-ui, -apple-system, BlinkMacSystemFont, sans-serif"
    fontSize: "0.875rem"
    fontWeight: 400
    lineHeight: 1.5
  label:
    fontFamily: "Public Sans, system-ui, -apple-system, BlinkMacSystemFont, sans-serif"
    fontSize: "0.75rem"
    fontWeight: 600
    lineHeight: 1.4
  mono:
    fontFamily: "JetBrains Mono, ui-monospace, SFMono-Regular, Menlo, monospace"
    fontSize: "0.8125rem"
    fontWeight: 400
    lineHeight: 1.5
rounded:
  none: "0px"
  sm: "3px"
  md: "4px"
spacing:
  space-1: "4px"
  space-2: "8px"
  space-3: "12px"
  space-4: "16px"
  space-5: "20px"
  space-6: "24px"
  space-7: "28px"
  space-8: "32px"
components:
  button-primary:
    backgroundColor: "{colors.timing-vermilion}"
    textColor: "{colors.ledger-white}"
    typography: "{typography.body-compact}"
    rounded: "{rounded.md}"
    padding: "7px 14px"
    height: "36px"
  button-primary-hover:
    backgroundColor: "{colors.vermilion-deep}"
    textColor: "{colors.ledger-white}"
  button-secondary:
    backgroundColor: "{colors.ledger-white}"
    textColor: "{colors.charcoal-ink}"
    typography: "{typography.body-compact}"
    rounded: "{rounded.md}"
    padding: "7px 14px"
    height: "36px"
  button-secondary-hover:
    backgroundColor: "{colors.slate-mist}"
    textColor: "{colors.charcoal-ink}"
  button-ink:
    backgroundColor: "{colors.charcoal-ink}"
    textColor: "{colors.ledger-white}"
    typography: "{typography.body-compact}"
    rounded: "{rounded.md}"
    padding: "7px 14px"
    height: "36px"
  button-ink-hover:
    backgroundColor: "{colors.pine-slate}"
    textColor: "{colors.ledger-white}"
  button-danger:
    backgroundColor: "{colors.ledger-white}"
    textColor: "{colors.rejected-crimson}"
    typography: "{typography.body-compact}"
    rounded: "{rounded.md}"
    padding: "7px 14px"
    height: "36px"
  button-danger-hover:
    backgroundColor: "{colors.rejected-blush}"
    textColor: "{colors.rejected-crimson}"
  button-sm:
    typography: "{typography.label}"
    rounded: "{rounded.md}"
    padding: "4px 10px"
    height: "30px"
  input-default:
    backgroundColor: "{colors.ledger-white}"
    textColor: "{colors.charcoal-ink}"
    typography: "{typography.body-compact}"
    rounded: "{rounded.md}"
    padding: "7px 11px"
    height: "38px"
  badge-ok:
    backgroundColor: "{colors.verified-mint}"
    textColor: "{colors.verified-emerald}"
    typography: "{typography.label}"
    rounded: "{rounded.sm}"
    padding: "2px 8px"
  badge-warn:
    backgroundColor: "{colors.pending-cream}"
    textColor: "{colors.pending-amber}"
    typography: "{typography.label}"
    rounded: "{rounded.sm}"
    padding: "2px 8px"
  badge-err:
    backgroundColor: "{colors.rejected-blush}"
    textColor: "{colors.rejected-crimson}"
    typography: "{typography.label}"
    rounded: "{rounded.sm}"
    padding: "2px 8px"
  badge-neutral:
    backgroundColor: "{colors.mineral-graphite}"
    textColor: "{colors.pine-slate}"
    typography: "{typography.label}"
    rounded: "{rounded.sm}"
    padding: "2px 8px"
  badge-live:
    backgroundColor: "{colors.vermilion-tint}"
    textColor: "{colors.vermilion-deep}"
    typography: "{typography.label}"
    rounded: "{rounded.sm}"
    padding: "2px 8px"
  sheet:
    backgroundColor: "{colors.ledger-white}"
    textColor: "{colors.charcoal-ink}"
    rounded: "{rounded.none}"
  rail:
    backgroundColor: "{colors.mineral-graphite}"
    textColor: "{colors.pine-slate}"
    width: "228px"
  rail-link-active:
    backgroundColor: "{colors.charcoal-ink}"
    textColor: "{colors.ledger-white}"
    typography: "{typography.body-compact}"
    rounded: "{rounded.md}"
    padding: "9px 12px"
  topbar:
    backgroundColor: "{colors.ledger-white}"
    textColor: "{colors.charcoal-ink}"
    height: "64px"
    padding: "12px 28px"
  drawer-panel:
    backgroundColor: "{colors.ledger-white}"
    textColor: "{colors.charcoal-ink}"
    rounded: "{rounded.none}"
    width: "480px"
---

# Design System: SportFlow

## Overview

**Creative North Star: "The Swiss Olympic Timing Ledger"**

SportFlow is an operational competition-management console built for federation administrators, organizers, coaches, and athletes operating across REST, SOAP license verification, gRPC eligibility checks, and RabbitMQ event dispatch. Its aesthetic rejects soft-shadowed SaaS templates, rounded hero-metric cards, ambient dark modes, and decorative gradients in favor of daylight print-ledger precision: crisp white data sheets (`#FFFFFF`) anchored by heavy charcoal top rules (`2px solid #111615`), seated over a quiet chalk ground (`#F7F8F7`) beside a mineral graphite navigation rail (`#ECEFED`).

Every structural line, tabular column, and status indicator serves fast operational scanning under bright venue or office light. Typography pairs self-hosted `Public Sans` with strict `tabular-nums` alignment on counts and live scores alongside `JetBrains Mono` for identifiers, routing keys, category codes, and UTC timestamps. A single Timing Vermilion accent (`#C83E2B`) is rationed for primary actions, live match state, unread alert counters, and focus indicators so active control paths stand out immediately without visual noise.

**Key Characteristics:**
- Daylight mineral palette built on subtle cool-neutral slate steps (`#F7F8F7`, `#ECEFED`, `#FFFFFF`) and deep charcoal ink (`#111615`) rather than neutral pure grays.
- Structural hierarchy conveyed through border weight contrast (`2px` top ledger rules vs. `1px` structural hairlines and `1px` internal row rules) rather than drop shadows.
- Strict square (`0px`) container sheets paired with tight `3px`–`4px` corners on interactive buttons, form controls, navigation items, and status badges.
- Self-hosted `Public Sans` workhorse UI typography paired with `JetBrains Mono` reserved strictly for technical IDs, timestamps, categories, and scores.
- Single Timing Vermilion accent (`#C83E2B`) reserved for primary creation/start CTAs, unread indicators, live badges, and keyboard focus rings.

## Colors

The palette pairs cool mineral neutrals for architectural containment with one surgical Timing Vermilion brand accent and three high-contrast semantic status pairs for multi-service verification gates.

### Primary
- **Timing Vermilion** (`#C83E2B`): Reserved for primary call-to-action buttons (`.btn-primary`), the `8px` brand status dot in the sidebar header, the `6px` `.live-dot` inside `LIVE` match badges, unread notification count badges, browser text carets, and `:focus-visible` keyboard outlines.
- **Vermilion Deep** (`#A83222`): Hover/active fill for primary buttons and high-contrast foreground ink on `LIVE` and `START` badges.
- **Vermilion Tint** (`#FCECE9`): Soft surface wash exclusively for `.badge-live` status pills (`LIVE`, `START`).

### Neutral
- **Daylight Chalk** (`#F7F8F7`): Root viewport ground, table header strip background, scoreboard panel surface, and unread dispatch row highlight.
- **Mineral Graphite** (`#ECEFED`): Persistent left navigation rail surface, selected table row highlight, skeleton pulse base, and neutral status badge background (`FINISHED`, `END`, `MATCH_FINISHED`).
- **Ledger White** (`#FFFFFF`): Elevated sheet background (`.sheet`, `.ledger-strip`, `.auth-sheet`, `.drawer-panel`), top bar background, default input/button fill, and inverted text on dark/vermilion fills.
- **Slate Mist** (`#F2F4F2`): Subtle hover wash on table rows and default secondary buttons, plus the shimmer peak inside skeleton loaders.
- **Rail Hover** (`#E7EBE8`): Hover surface fill for inactive links inside the mineral graphite navigation rail.
- **Charcoal Ink** (`#111615`): Primary text ink, active rail link background, `.btn-ink` toggle background, text selection background, and `2px`/`3px` top/left structural ledger rules.
- **Pine Slate** (`#3D4742`): Secondary body ink, inactive rail navigation labels, form field labels, alert info copy, and neutral badge ink.
- **Ash Slate** (`#4A544F`): Muted table column headers, stat cell labels, timestamps, field hints, placeholder text, and hovered scrollbar thumbs.
- **Hairline Stone** (`#D5DBD7`): Outer `1px` borders on sheets, inputs, buttons, alerts, topbar bottom divider, rail right divider, and resting scrollbar thumbs.
- **Row Rule** (`#E8ECE9`): Quiet `1px` internal dividers separating table rows, ledger stat cells, and form action footers.

### Semantic Status
- **Verified Emerald / Verified Mint** (`#0B6B3A` on `#E6F4EC`): Positive verification and open-state badges (`OPEN`, `ACCEPTED`, `VALID`, `COMPETITION_CREATED`) and success alerts.
- **Pending Amber / Pending Cream** (`#92400E` on `#FEF3C7`): Transitional, gated, or paused states (`CLOSED`, `PENDING`, `REGISTRATION_CREATED`, `SCORE_UPDATE`) and warning alerts such as expired-session notices.
- **Rejected Crimson / Rejected Blush** (`#A6261B` on `#FCE8E6`): Rejection, license expiration, and destructive-action states (`REJECTED`, `EXPIRED`, `REGISTRATION_REJECTED`), error alerts, and `.btn-danger` hover states.

### Named Rules
**The One-Accent Ledger Rule.** Timing Vermilion (`#C83E2B`) is reserved strictly for primary actions, live match badges, unread notification counters, and focus rings; secondary toggles and active navigation states use Charcoal Ink (`#111615`) so red never competes with semantic error states.

**The Mineral Neutral Step Rule.** Structural surfaces step cleanly from Daylight Chalk (`#F7F8F7`) to Mineral Graphite (`#ECEFED`) to Ledger White (`#FFFFFF`) without warm beige or pure neutral grays, maintaining crisp contrast under venue lighting.

## Typography

**Display Font:** Public Sans (with `system-ui, -apple-system, BlinkMacSystemFont, sans-serif` fallback; self-hosted WOFF2 weights `400`, `500`, `600`, `700`)
**Body Font:** Public Sans (with `system-ui, -apple-system, BlinkMacSystemFont, sans-serif` fallback)
**Label/Mono Font:** JetBrains Mono (with `ui-monospace, SFMono-Regular, Menlo, monospace` fallback; self-hosted WOFF2 weights `400`, `500`, `600`)

**Character:** Utilitarian neo-grotesque clarity engineered for dense tabular ledgers paired with high-legibility monospace telemetry for competition IDs, weight categories, routing keys, and UTC timestamps.

### Hierarchy
- **Display / Scoreboard** (`700`, `2rem` / `32px` desktop scaling to `26px` at `<=820px`, `line-height: 1`, `-0.02em` tracking, `tabular-nums`): Used exclusively for live athlete scores inside `.scoreboard`.
- **Headline / Ledger Metric** (`700`, `1.5rem` / `24px`, `line-height: 1.5`, `-0.02em` tracking, `tabular-nums`): Primary stat figures inside the 4-column `.ledger-strip`.
- **Title / Topbar & Brand** (`600`–`700`, `1.25rem` / `20px`, `line-height: 1.5`, `-0.02em` tracking): Page headings in `.topbar-title` (`600`), auth headings (`600`), and the `SportFlow` rail mark (`700`).
- **Athlete Name** (`600`, `1.0625rem` / `17px`, `line-height: 1.5`): Competitor names flanking the live scoreboard (collapsing to `0.875rem` on mobile).
- **Sheet Title** (`600`, `0.9375rem` / `15px`, `line-height: 1.5`): Section and drawer headings (`.sheet-title`) and empty-state titles.
- **Body / Operational UI** (`400`–`500`, `1rem` / `16px` root and `0.875rem` / `14px` `--text-sm`, `line-height: 1.5`): Table cells, form controls, navigation links, alerts, and empty-state prose (`44ch` max measure in `.empty-state`).
- **Label / Metadata** (`500`–`600`, `0.75rem` / `12px`, `line-height: 1.4` on badges): Table column headers (`600`), form field labels (`600`), field hints (`400`), stat labels (`500`), small buttons (`500`), and status badges (`600`).
- **Monospace Telemetry** (`400`, `0.8125rem` / `13px`, `line-height: 1.5`): Applied via `.mono` to UUIDs, federation license IDs, category codes (`JUNIOR_LIGHTWEIGHT`), RabbitMQ routing keys, `VS` divider, and UTC timestamps.

### Named Rules
**The Tabular Numerals Rule.** Every numeric counter, capacity ratio (`1 / 32`), table data cell, scoreboard digit, and timestamp applies `font-variant-numeric: tabular-nums` so aligned columns never jitter during 2-second live polling.

**The Monospace-For-Telemetry Rule.** `JetBrains Mono` is strictly restricted to machine identifiers, category slugs, routing keys, match scores (`2 : 1`), and UTC timestamps; headings, navigation, and prose remain in `Public Sans`.

## Layout

SportFlow uses a persistent left-rail operational shell (`AppShell`) paired with a single fluid workspace column constrained to `1360px` max width (`page-body`), while unauthenticated routes (`/login`, `/register`) center a single `420px` `.auth-sheet` directly on the Daylight Chalk (`#F7F8F7`) ground.

- **Rail & Topbar Geometry:** Sticky `228px` left rail (`height: 100vh`, `24px 16px` padding, `16px` vertical gap) separated by a `1px solid #D5DBD7` vertical divider; `64px` minimum-height topbar (`12px 28px` padding) housing the page heading on the left and action buttons on the right.
- **Workspace Stack & Grids:** `.page-body` uses `24px 28px 32px` padding (`20px` vertical stack gap). Summary metrics occupy a 4-column `.ledger-strip` (`repeat(4, minmax(0, 1fr))`), and primary views pair a main ledger with a `360px` operational/log rail inside `.split-grid` (`minmax(0, 1fr) 360px`, `20px` gap).
- **Spacing Rhythm:** Grounded on a `4px` base scale (`4px`, `8px`, `12px`, `16px`, `20px`, `24px`, `28px`, `32px`), keeping compact internal control gaps (`4px`–`8px`) inside toolbars and tight `10px–16px` cell padding inside dense ledger tables.
- **Responsive Breakpoints:**
  - At `<= 1040px`: `.split-grid` collapses from two columns to a single stacked `1fr` column.
  - At `<= 820px`: `.ledger-strip` wraps into a 2x2 grid; `.rail` shifts to a fixed off-canvas slide-in drawer (`translateX(-100%)` to `.rail.open` at `translateX(0)`) triggered by `.mobile-menu-btn`; `.topbar` and `.page-body` tighten padding to `16px`; `.form-grid` collapses from two columns to `1fr`; `.scoreboard` reduces padding to `16px`, gap to `12px`, and `.score-digits` to `1.625rem` (`26px`).
  - At `<= 720px`: `.ledger-table` shifts from horizontal scrolling into stacked ledger rows (`thead` hidden, `tr` rendered as `display: block` with `12px 16px` padding and `1px solid #E8ECE9` bottom dividers); `td.td-primary` spans full width left-aligned, secondary `td` cells pair `attr(data-label)` in `12px` `#4A544F` (`600`) on the left with right-aligned values, and `td.td-cell-actions` aligns action buttons cleanly to the right.

## Elevation & Depth

SportFlow is flat by default. Spatial separation between background, navigation, and active work surfaces relies on tonal stepping (`#F7F8F7` ground, `#ECEFED` rail, `#FFFFFF` sheets) and crisp border-weight hierarchy (`2px` solid `#111615` top ledger rules vs. `1px` `#D5DBD7` outer hairlines and `1px` `#E8ECE9` inner dividers) rather than box shadows.

### Shadow Vocabulary
- **Drawer Elevation** (`box-shadow: -4px 0 18px rgba(17, 22, 21, 0.08)`): Applied exclusively to the right-edge `.drawer-panel` over a `rgba(17, 22, 21, 0.28)` backdrop scrim and anchored by a `2px solid #111615` left edge.

### Named Rules
**The Flat-By-Default Ledger Rule.** Resting sheets, tables, stats strips, and inputs carry zero drop shadows; elevation appears solely when a modal slide-over drawer (`--shadow-drawer`) enters above the operational workspace.

## Shapes

The form language contrasts architectural sheet squareness against subtle `3px`–`4px` corners on interactive controls and status tags:

- **Square Architectural Sheets (`0px` radius):** `.sheet`, `.ledger-strip`, `.auth-sheet`, and `.drawer-panel` maintain sharp `0px` right-angle corners, anchored along their leading edge by a `2px` (`3px` on `.auth-sheet`) `#111615` ledger rule.
- **Interactive Controls (`4px` radius, `--radius-md`):** `.btn`, `.input`, `.select`, `.rail-link`, and `.alert` share a disciplined `4px` corner radius that visually separates actionable targets from static sheets.
- **Micro Indicators (`3px` radius, `--radius-sm`):** `.badge`, `.rail-count`, `.skeleton`, and custom scrollbar thumbs use tight `3px` corners.
- **Live Indicator Dots (`50%` radius):** The `8px × 8px` `.rail-brand-dot` beside the `SportFlow` wordmark and the `6px × 6px` `.live-dot` inside active `LIVE` badges are the only circular marks in the system.
- **Browser Chrome Integration:** Text selection inverts to `#111615` background with `#FFFFFF` ink; text carets render in Timing Vermilion (`#C83E2B`); `:focus-visible` renders a `2px solid #C83E2B` outline with `2px` offset; links use `1px` underline thickness with `3px` offset; scrollbars are slim `8px` tracks (`#F7F8F7` track, `#D5DBD7` thumb shifting to `#4A544F` on hover).

## Components

Every component pairs hairline precision with crisp `160ms cubic-bezier(0.2, 0.8, 0.2, 1)` (`--ease-ui`) transitions and honors `@media (prefers-reduced-motion: reduce)` by collapsing animations and transitions to `0.01ms`.

### Buttons
Tactile, compact `36px`-minimum actions (`30px` for `.btn-sm`) with `4px` corners and `1px` structural borders.
- **Shape:** Subtle `4px` corner radius (`--radius-md`), `7px 14px` padding (`4px 10px` for `.btn-sm`), `6px` icon-label gap, `0.875rem` (`14px`) font size (`0.75rem` for `.btn-sm`).
- **Primary (`.btn-primary`):** Timing Vermilion (`#C83E2B`) fill and border with `#FFFFFF` text at weight `600`; reserved for primary page creation/start/submit actions.
- **Default / Secondary (`.btn`):** `#FFFFFF` fill, `1px solid #D5DBD7` border, `#111615` ink at weight `500`.
- **Ink / Active Toggle (`.btn-ink`):** `#111615` fill and border with `#FFFFFF` ink at weight `600`; used for active filter tabs, live polling toggle, and secondary submits (`Push Score`, `Add Coach`).
- **Danger (`.btn-danger`):** `#FFFFFF` fill, `#A6261B` crimson text, subtle crimson-tinted `1px` border (`#E2B3AD`), shifting to `#FCE8E6` fill and `#A6261B` border on hover.
- **Hover / Active / Disabled:** Secondary buttons shift to `#F2F4F2` fill and `#4A544F` border; primary shifts to `#A83222`; ink shifts to `#3D4742`. Active press translates `1px` downward; disabled buttons render at `0.52` opacity with `not-allowed` cursor.

### Badges
Compact inline verification and state pills (`Badge.tsx`) mapped automatically from uppercase backend statuses.
- **Style:** `3px` corners (`--radius-sm`), `2px 8px` padding, `0.75rem` (`12px`) weight `600` (`line-height: 1.4`), `5px` gap, optional `.mono` class.
- **Variants:** `.badge-ok` (`#E6F4EC` / `#0B6B3A` for `OPEN`, `ACCEPTED`, `VALID`, `COMPETITION_CREATED`), `.badge-warn` (`#FEF3C7` / `#92400E` for `CLOSED`, `PENDING`, `REGISTRATION_CREATED`, `SCORE_UPDATE`), `.badge-err` (`#FCE8E6` / `#A6261B` for `REJECTED`, `EXPIRED`, `REGISTRATION_REJECTED`), `.badge-neutral` (`#ECEFED` / `#3D4742` for `FINISHED`, `END`, `MATCH_FINISHED`), and `.badge-live` (`#FCECE9` / `#A83222` for `START`, `LIVE`), paired on active `LIVE` badges with a `6px` circular `.live-dot` (`#C83E2B`).

### Alerts
Inline status banners (`Alert.tsx`) that surface backend error messages, validation details lists, and `202`/`503` notices without modal interruption.
- **Style:** `4px` corners, `12px 14px` padding, `0.875rem` (`14px`) text, `12px` flex gap between message stack and optional `30px` close button (`X` icon). Uses `role="alert"` for errors and `role="status"` otherwise.
- **Variants:** `.alert-err` (`#FCE8E6` fill / `#A6261B` ink), `.alert-warn` (`#FEF3C7` fill / `#92400E` ink), `.alert-ok` (`#E6F4EC` fill / `#0B6B3A` ink), and `.alert-info` (`#FFFFFF` fill / `#D5DBD7` border / `#3D4742` ink).

### Cards / Ledger Sheets & Tables
Architectural square containers displaying tabular records, statistics, and event logs.
- **Ledger Strip (`.ledger-strip`):** `0px` corners, `#FFFFFF` fill, `2px solid #111615` top border, `1px solid #D5DBD7` side/bottom borders, divided internally by `1px solid #E8ECE9` rules (`16px 20px` cell padding).
- **Data Sheet (`.sheet`):** `0px` corners, `#FFFFFF` fill, `1px solid #D5DBD7` outer border with `2px solid #111615` top rule; `.sheet-header` (`14px 20px` padding) separates from content via `1px solid #111615`; `.sheet-body` applies `20px` padding.
- **Ledger Table (`.ledger-table`):** Full-width collapsed table inside `.table-wrap` (`overflow-x: auto`); `<th>` cells (`10px 16px` padding, `#F7F8F7` ground, `1px solid #D5DBD7` bottom rule, `12px` weight `600` `#4A544F`); `<td>` cells (`12px 16px` padding, `1px solid #E8ECE9` bottom rule, `tabular-nums`); hover rows shift to `#F2F4F2` and selected rows (`.row-selected`) shift to `#ECEFED`. Below `720px`, rows stack vertically using `data-label` key-value pairs, `.td-primary` headers, and `.td-cell-actions` right-aligned controls.
- **Roster List (`.roster-list` / `.roster-row`):** Flush hairline-ruled row list (`border-top: 1px solid #D5DBD7`, `10px 0` row padding, `1px solid #E8ECE9` bottom dividers except the last row, `12px` horizontal gap) used inside side sheets such as the Club Roster panel instead of nested sub-cards or bullet lists.

### Inputs / Fields
Clean, single-border operational fields designed for fast form completion inside drawers and inline panels.
- **Style:** `38px` minimum height, `7px 11px` padding, `#FFFFFF` fill, `1px solid #D5DBD7` border, `4px` corner radius (`--radius-md`), `0.875rem` (`14px`) `#111615` text, paired inside `.field` (`6px` vertical gap) with `12px` weight `600` `#3D4742` `.field-label` and `#4A544F` `.field-hint`.
- **Hover / Focus:** Border shifts to `#4A544F` on hover and `#111615` on `:focus`; `.input:focus:not(:focus-visible)` and `.select:focus:not(:focus-visible)` clear the outline on pointer focus while preserving the global `2px solid #C83E2B` `:focus-visible` ring (`2px` offset) for keyboard navigation; placeholders render in `#4A544F` at `0.9` opacity.
- **Form Layout:** Two-column `.form-grid` (`16px` gap, collapsing to `1fr` at `<=820px`) with `.form-full` spanning full width and `.form-actions` separated by a `1px solid #E8ECE9` top rule.

### Navigation
Sticky `228px` mineral graphite rail (`AppShell.tsx`) paired with a `64px` white topbar.
- **Rail Brand:** `SportFlow` (`1.25rem` weight `700`) opposite an `8px` circular vermilion dot over a `2px solid #111615` bottom rule (`16px` bottom padding).
- **Rail Links (`.rail-link`):** `9px 12px` padding, `4px` radius, `0.875rem` weight `500` `#3D4742` ink with `16px` `lucide-react` icons (`strokeWidth={1.75}`), hovering to `#E7EBE8` / `#111615` and activating to solid `#111615` fill with `#FFFFFF` ink. Unread notification counts render in `.rail-count` (`#C83E2B` fill, `#FFFFFF` monospace `12px`, `3px` radius, `1px 6px` padding).
- **Rail Footer:** Pinned to bottom above a `1px solid #D5DBD7` rule showing current username, neutral role badge, and compact `Sign out` button.
- **Mobile Treatment:** Below `820px`, the rail collapses off-screen (`translateX(-100%)`) and slides in at `z-index: 50` over a backdrop scrim via the topbar `.mobile-menu-btn`.

### Slide-Over Drawer
Right-anchored operational drawer (`Drawer.tsx`) for creating and editing clubs, athletes, and competitions without losing table context.
- **Dimensions & Surface:** `min(480px, 100vw)` width, `100%` viewport height, `#FFFFFF` surface, `2px solid #111615` left border, `--shadow-drawer`, over `rgba(17, 22, 21, 0.28)` backdrop (`z-index: 40`).
- **Structure & Motion:** `.drawer-header` (`16px 24px` padding, `1px solid #D5DBD7` bottom rule) with `.sheet-title` and `Close panel` icon button; scrollable `.drawer-body` (`20px 24px` padding, `16px` gap). Enters with `drawerIn` (`translateX(16px)` to `0`, opacity `0.7` to `1` over `160ms cubic-bezier(0.2, 0.8, 0.2, 1)`) and closes on backdrop click or `Escape`.

### Scoreboard & Empty / Loading States
- **Scoreboard (`.scoreboard`):** Three-column grid (`1fr auto 1fr`, `24px` padding, `20px` gap) set on `#F7F8F7` above a `1px solid #D5DBD7` divider inside a `.sheet`, flanking a centered monospace `VS` label with left- and right-aligned athlete blocks and `2rem` (`32px`) tabular score numerals.
- **Skeletons & Empty States (`EmptyState.tsx`):** `.skeleton` bars (`16px` height, `3px` radius) animate horizontally across `#ECEFED` and `#F2F4F2` (`1.2s ease-in-out infinite`); `.empty-state` centers a bold title, `44ch`-capped `#4A544F` description (`14px`), and optional primary button (`32px 20px` padding).

## Do's and Don'ts

### Do:
- **Do** anchor major data tables, stat strips, and match panels inside `.sheet` or `.ledger-strip` containers topped by `2px solid #111615` ledger rules and `0px` corners.
- **Do** reserve Timing Vermilion (`#C83E2B`) strictly for primary creation/start CTAs, unread counters, live match states (`LIVE`, `START`), the brand status dot, and focus rings (`<=10%` of any screen).
- **Do** apply `tabular-nums` (`.tabular`) to all numeric counts, participant ratios, scoreboard digits, and table cells, and `.mono` (`JetBrains Mono`) to UUIDs, categories, licenses, routing keys, and UTC timestamps.
- **Do** render multi-service outcomes (`PENDING`, `ACCEPTED`, `REJECTED` with explicit reason codes and `503` notices) directly using semantic `Badge` and `Alert` components rather than hiding failure states behind generic spinners.
- **Do** use `Drawer` for CRUD creation/editing workflows and `lucide-react` icons at `strokeWidth={1.75}` consistently across navigation, actions, and alerts.

### Don't:
- **Don't** add drop shadows, frosted glass/backdrop-blur, or rounded pill corners (`>4px`) to resting cards, tables, or stat strips; keep surfaces flat and separated by tonal steps and hairline rules.
- **Don't** place kickers or eyebrows above headings, add decorative section numbers (`01 / 02`), or apply gradient fills to text or buttons.
- **Don't** use monospace typography as decorative chrome on page titles, button prose, or navigation labels.
- **Don't** substitute Unicode glyphs or emoji for `lucide-react` vector icons.
- **Don't** use Timing Vermilion (`#C83E2B`) for neutral filter tabs or active navigation items; use Charcoal Ink (`#111615`) via `.btn-ink` and `.rail-link.active`.
