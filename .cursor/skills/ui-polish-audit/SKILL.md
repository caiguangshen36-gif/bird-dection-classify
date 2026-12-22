---
name: ui-polish-audit
description: Read-only pre-ship UI review checklist for React, Tailwind, and CSS components and views. Audits missing states, form validation, accessibility contrast, touch targets, alignment, and visual polish, outputting a structured Critical / Should Fix / Polish report.
---

# Pre-Ship UI Polish Audit

Perform a **read-only** inspection of the target UI files, styles, or rendered views against the 9 checks below. **Do not edit files during the audit** unless the user asks you to fix findings afterward.

---

## Audit Checklist

### 1. `empty-next-step` — Actionable empty states
- **Check:** Are empty lists, tables, or panels reduced to a bare `"No data"` / `"Nothing here"` string?
- **Pass criteria:** Shows a `48px` soft tinted circle with a `24px` icon, a `16px` title, one concise sentence in secondary text explaining what will appear here, and **one primary CTA button** to create or import the first item.

### 2. `inline-validation` — Field-level blur validation
- **Check:** Do forms dump a single generic error banner at the top, forcing users to hunt for the broken input?
- **Pass criteria:** Validates on `blur`, highlights the invalid field with a danger ring, places an icon + `12px` danger-coloured fix instruction **directly beneath that field**, and clears the error immediately once valid.

### 3. `readable-disabled` — Legible disabled controls with reason
- **Check:** Are disabled buttons/inputs faded with `opacity < 0.5` until their label becomes unreadable, with no explanation of why?
- **Pass criteria:** Uses a muted surface fill + readable muted text (`cursor: not-allowed`) instead of low opacity, and displays the unlock requirement in `12px` secondary text beside the control.

### 4. `status-with-mark` — Status never relies on colour alone
- **Check:** Are statuses communicated only via red/amber/green dots or coloured text?
- **Pass criteria:** Pairs every status colour with both an **icon** and a **text label** inside a soft-tinted pill (e.g., check + `"Done"`, clock + `"Waiting"`, exclamation + `"Blocked"`) so status stays clear in greyscale and for colour-blind users.

### 5. `text-on-tint` — Contrast on tinted badges and banners
- **Check:** Does mid-tone coloured text sit on a pale tint of the same hue (e.g., light green text on pale green background), failing `4.5:1` WCAG AA contrast?
- **Pass criteria:** Uses full-contrast primary foreground text (`font-weight: 600`) on soft semantic/accent tints, carrying the hue via the background tint and a `6px` solid-colour dot (verified `>= 4.5:1` contrast).

### 6. `target-size` — Sufficient hit targets and spacing
- **Check:** Are icon buttons, close buttons, or table row actions cramped below `36px` or packed edge-to-edge?
- **Pass criteria:** Every button and icon button is at least `36px × 36px` (`44px × 44px` on touch screens), with at least `8px` separation between neighbouring targets (`20px` icon centred inside the hit box).

### 7. `line-clamp` — Uniform card heights via clamped previews
- **Check:** Do multi-line descriptions of 1–5 lines create ragged card grids with misaligned footers?
- **Pass criteria:** Card descriptions are clamped (e.g., `-webkit-line-clamp: 2`, `13px` font size / `20px` line height), cards in the same grid row stretch to equal height, and footers align at the bottom (`margin-top: auto`).

### 8. `baseline-align` — Numbers, units, and deltas share a baseline
- **Check:** Are large KPI figures (`28px+`) vertically centred (`align-items: center`) with smaller units (`14px`) or delta chips, leaving units floating mid-air?
- **Pass criteria:** Uses `display: flex; align-items: baseline` with `4px` gap so the hero figure, unit, and delta chip sit cleanly on one text baseline.

### 9. `optical-centre` — Visual centring for asymmetric icons
- **Check:** Are play triangles, right arrows, or chevrons centred purely by bounding box so they appear pulled toward their heavier flat side?
- **Pass criteria:** Asymmetric shapes are optically nudged (e.g., a `24px` play triangle inside a circular button shifted right with `translateX(4px)`, or `2px` for a `12px` triangle; chevrons beside text balanced visually).

---

## Required Output Format

Report findings using this exact structure. Omit empty severity buckets only if zero issues exist in that tier, and state clearly if a tier has no findings.

```markdown
## UI Polish Audit Summary
- **Scope:** <files / components inspected>
- **Result:** <N Critical · N Should Fix · N Polish>

### Critical (Ship Blockers — broken states, inaccessible contrast/targets)
- **[`<rule-id>`]** `path/to/File.tsx:L42` — What is wrong and why it fails.
  - **Fix:** Concrete CSS/React change to apply.

### Should Fix (Usability & Clarity — validation, status clarity, clamping)
- **[`<rule-id>`]** `path/to/File.tsx:L88` — What is wrong.
  - **Fix:** Concrete change to apply.

### Polish (Visual Craft — baseline alignment, optical centring)
- **[`<rule-id>`]** `path/to/File.tsx:L115` — What is slightly off.
  - **Fix:** Concrete change to apply.
```

---

*Browse all 71 interactive Before/After rules & 220 React components (99 free) at [LayQ](https://layq.dev/?utm_source=github&utm_medium=skill&utm_campaign=ai-ui-design-skills).*
