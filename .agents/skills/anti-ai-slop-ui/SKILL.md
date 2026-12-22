---
name: anti-ai-slop-ui
description: Enforce disciplined layout spacing, visual hierarchy, typography, colour restraint, and surface elevation when building or refactoring React, Tailwind, or CSS interfaces. Use whenever creating cards, dashboards, forms, lists, or pages to avoid cramped layouts, nested borders, competing CTAs, and generic AI-generated UI aesthetics.
---

# Anti-AI-Slop UI Rules

Apply these 14 concrete rules whenever you write or review React, HTML, Tailwind, or CSS UI code. Every rule translates directly to standard CSS properties and Tailwind utilities — no external design-system dependency required.

---

## 1. Layout & Spacing (`cramped`)

### `no-nested-cards` — No cards inside cards
- **Problem:** Placing framed cards inside other framed cards stacks borders, shadows, and margins until the content shrinks inside layers of boxes.
- **Rule:** Keep **one** card level only: give the outer card a surface fill, large radius (`28px` / `rounded-[28px]`), and soft card shadow. Inside it, group sections with whitespace or a borderless, shadowless tinted inner panel (`background` slightly offset from the card surface). Never put a bordered or shadowed card inside another card.

### `space-not-lines` — Use whitespace and fills, not borders everywhere
- **Problem:** A `1px` border around every item and a divider under every row floods the screen with thin lines and looks dated.
- **Rule:** Hold a group in a single filled panel (`20px` radius, `16px` / `p-4` padding) and separate rows with `12px` (`gap-3`) of whitespace. In tables, allow at most one `1px` subtle hairline between rows — never add a border around each item on top of row dividers.

### `concentric-radius` — Nested corners must be concentric
- **Problem:** Giving an inner box the same corner radius as its parent creates a gap that looks thick in the corners and thin along the edges.
- **Rule:** Always compute `innerRadius = max(0, outerRadius - padding)`.
  - Example: a `28px` outer card with `8px` (`p-2`) padding gives its inner image/panel `20px` (`calc(28px - 8px)`).
  - Never assign identical radii to nested containers.

### `card-padding` — Generous, uniform card padding
- **Problem:** Text sitting close to a card edge feels stuffed and makes the border compete with the copy.
- **Rule:** Pad cards `20px` (`p-5`) on all four sides, and `24px` (`p-6`) on cards wider than `480px`. Never go below `16px` (`p-4`), even on mobile viewports.

### `row-gap` — Breathing room between list rows
- **Problem:** Rows packed edge-to-edge merge into a single visual block.
- **Rule:** Space list rows `12px` (`gap-3`) apart, give interactive rows a minimum height of `44px` (`min-h-11`), and keep `8px` (`gap-2`) between an icon and its text inside a row.

### `line-height` — Readable line spacing matched to font size
- **Problem:** Tight line leading turns multi-line paragraphs into dense grey walls.
- **Rule:** Pair `14px` body copy with `22px` line height (`text-[14px] leading-[22px]`, ~1.57×) and `16px` card titles with `24px` line height (`text-base leading-6`, 1.5×). Always scale line height together with font size.

### `group-by-distance` — Group by proximity
- **Problem:** Equal vertical gaps everywhere leave labels floating halfway between fields.
- **Rule:** Follow the **2× proximity rule** (`gapBetweenGroups >= 2 * gapWithinGroup`):
  - Label above its field: `6px` (`mb-1.5`)
  - Fields within one group: `16px` (`gap-4`)
  - Distinct groups under section headings: `32px` (`gap-8`)

---

## 2. Focus & Typography Hierarchy (`focus`)

### `one-primary` — One primary action per view
- **Problem:** Three solid accent-filled buttons on the same screen force users to stop and read every label because nothing leads.
- **Rule:** Render **at most one** solid accent-filled button per view or dialog. Demote all other actions to subtle tinted secondary buttons or plain muted text buttons.

### `three-sizes` — At most three font sizes per card
- **Problem:** Five or six font sizes inside one card destroy reading order.
- **Rule:** Restrict each card or block to **3 sizes**:
  1. One key figure (`28px+`)
  2. One title (`16px`)
  3. Everything else (`13px`–`14px`)
  Create further hierarchy with font weight (`500`/`600`) and muted text colours, not extra font sizes.

### `hero-number` — One hero metric, quiet supporting numbers
- **Problem:** Four numbers rendered at identical size and weight hide the one figure the screen exists to communicate.
- **Rule:** Set the primary KPI at `28px+`, weight `600`, `letter-spacing: -0.03em`, with its unit beside it at `14px` in muted grey on a shared baseline (`align-items: baseline`). Set all secondary numbers at `13px`.

### `muted-support` — Quiet supporting text
- **Problem:** Setting captions, dates, and labels at the same ink darkness as primary titles makes the whole screen shout at one volume.
- **Rule:** Use a strict 3-step text contrast ladder:
  - Primary titles & values: strongest foreground text colour
  - Descriptions & secondary copy: mid-grey secondary text
  - Metadata (timestamps, counts, units): lighter muted grey
  Never make a label darker than the value it describes.

### `tabular-numbers` — Tabular digits for aligned data
- **Problem:** Proportional digits cause price columns to misalign and live counters/timers to jitter horizontally on every tick.
- **Rule:** Add `font-variant-numeric: tabular-nums` (`tabular-nums` in Tailwind) to all prices, numeric table columns, badges, timers, and counters. Right-align numeric table columns (`text-right`) so decimal points align vertically.

---

## 3. Surface & Colour Restraint (`cheap`)

### `one-accent` — One accent colour only
- **Problem:** Mixing blue buttons, purple tags, orange icons, and green links makes an app look like an unopinionated template sampler.
- **Rule:** Use **one** brand accent colour strictly for primary actions, links, and active/selected states (with a soft tint for selected backgrounds). Keep icons, decorative tags, and chrome in neutral greys. Reserve green, amber, and red strictly for semantic status.

### `soft-shadow` — Soft, layered elevation instead of dark drop shadows
- **Problem:** A single tight, dark shadow (e.g. `0 2px 4px rgba(0,0,0,0.4)`) looks like a smudge and makes cards feel pasted on.
- **Rule:** Combine a subtle `1px` ambient hairline ring with a wide, low-opacity shadow, and do not stack a visible CSS border on top:
  - Resting cards: `box-shadow: 0 0 0 1px rgba(0, 0, 0, 0.05), 0 1px 2px rgba(0, 0, 0, 0.04), 0 8px 24px -4px rgba(0, 0, 0, 0.06);`
  - Menus & dialogs: `box-shadow: 0 0 0 1px rgba(0, 0, 0, 0.06), 0 12px 32px -4px rgba(0, 0, 0, 0.12);`

---

*Want interactive Before/After demos for all 71 design rules + 220 React components (99 free)? Explore [LayQ](https://layq.dev/?utm_source=github&utm_medium=skill&utm_campaign=ai-ui-design-skills).*
