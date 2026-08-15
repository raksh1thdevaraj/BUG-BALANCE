# Design Doc — Crypto Trading Landing Page
**Reference:** "Crypto Trading Landing Page Design" by Shakuro (Dribbble shot #21855055)
**Scope note:** this doc documents what's visible in the captured viewport (hero + first two feature sections). It does not cover sections further down the page that weren't captured — flagged explicitly wherever an assumption fills a gap.

---

## 1. Visual direction

A dark, high-contrast fintech aesthetic aimed at a technical/pro-trader audience rather than a mass-market consumer feel. The mood is precise and "engineered" — bold condensed uppercase display type, thin decorative crop-marks around the headline, and glossy 3D abstract objects standing in for literal crypto iconography (no coin/chart clip art). Strong use of negative space punctuated by dense, data-rich UI-card inserts (mock app screens, live price tickers) that visually prove the product's substance without needing real screenshots to dominate the layout.

## 2. Color palette

| Role | Color | Notes |
|---|---|---|
| Base background | Near-black charcoal (`#0E0F11`–`#151619` range) | Entire page runs on this; sections are differentiated by content, not background color shifts |
| Primary accent | Teal / turquoise (`#2EE6C5`–`#3DDFC4` range) | Reserved exclusively for the 3D hero objects and small UI glyphs (wavy ribbon icon) — never used for large fields, keeping it feeling premium rather than decorative |
| Secondary accent | Warm orange (`#F5A623`–`#F7931A` range) | Used once, deliberately, on the primary CTA ("Download App") — the only warm color on the page, so it reads instantly as "the action to take" |
| Card surfaces | Dark gray, slightly lifted from base (`#1B1C20`–`#202226`) | Feature cards, mock-app panels, partner-logo strip background |
| Text — primary | Off-white (`#F5F5F5`) | Headlines |
| Text — secondary | Mid-gray (`#8B8D93`) | Body copy, captions, partner logos (dimmed/monochrome) |
| Data/chart color | Muted gold/tan line on dark card backgrounds | Used inside the mock trading-app screens for chart lines, distinct from the teal brand accent so "brand" and "data visualization" don't visually compete |

Only two accent colors are used across the whole visible page — teal (brand/decorative) and orange (single CTA) — which is the core discipline worth carrying into any rebuild: don't add a third accent.

## 3. Typography

- **Display/headline:** a bold, condensed, geometric sans in ALL CAPS (e.g., "TRANSFORM YOUR TRADING EXPERIENCE"). Tight letter-spacing, large size, set in a 3-line stacked block rather than one long line — this is the dominant visual anchor of the hero.
- **Decorative bracket marks:** small corner "crop mark" glyphs (⌐ and ⌐ mirrored) bracket the first headline word ("TRANSFORM") — a subtle technical/editorial detail, not a functional UI element. Nice-to-copy detail, low effort, high perceived-craft payoff.
- **Body copy:** small, regular-weight, gray, tightly line-height'd paragraph text (e.g., the "CryptoPro is your ultimate companion for tracking, analyzing, and managing your cryptocurrency portfolio" line under the hero). Kept deliberately short — one or two sentences per block, never a long paragraph.
- **Labels/eyebrows:** tiny uppercase micro-labels in a pill/badge shape (e.g., "NEW FEATURE") in a muted teal-tinted badge, sitting above a feature card headline.
- **UI/mock-screen type:** the embedded app-mockup screens use a smaller, denser, more standard UI font (not the display font) — correctly signaling "this is a product screenshot," distinct from marketing copy.

## 4. Layout & structure (sections visible in this capture)

### Section A — Hero
- Left: 3-line stacked display headline + supporting feature card (see 4a) + partner/exchange logo strip beneath.
- Right: large teal 3D abstract "cube cluster" object floating with no container — pure decoration, establishes the brand accent color immediately.
- **4a — Inline feature card (floats inside the hero, lower-left):** dark card, "NEW FEATURE" eyebrow badge, bold short headline ("Advanced Charting Tools"), one-line description, small arrow icon top-right signaling "expand/learn more." This card interrupts the hero rather than sitting in its own section — a deliberate way to prove product depth before the user even scrolls.
- **4b — Primary CTA row:** orange filled "Download App" button (with a small Apple-style icon) paired with a circular play-button icon beside it (likely opens a product demo video) — two calls to action, one primary (download) one secondary (watch demo), side by side, not stacked.
- **4c — Partner/exchange trust strip:** a horizontal row of monochrome, dimmed exchange/wallet logos (Ledger, Trezor, Bitget, Bybit, OKX-style marks visible) directly beneath the hero — classic "as seen with / integrates with" social-proof pattern, kept visually quiet (low-contrast gray) so it doesn't compete with the hero.

### Section B — Split feature panel (right side, partially visible)
- A secondary dark panel to the right of the hero, at nearly full page height, containing:
  - A small "swap/receive" flow diagram (three icon nodes connected by bracket lines — a wallet-swap icon, a currency icon, and a "receive" label) — communicates the product's transfer/exchange capability through an abstract diagram rather than a literal screenshot.
  - A lifestyle photograph (two people at laptops in a bright office) inset in a rounded card in the top-right corner — the one warm/human image on an otherwise abstract, dark page, used sparingly to signal "real team/real support," not as a hero image.

### Section C — "Unlock the Power of Trading" (second content section)
- Mirrors the hero's structure: bold stacked headline (left), decorative 3D object (a teal wavy ribbon shape) paired with a feature card, teal 3D sphere as an additional decorative accent.
- **Feature card:** "Real-Time Market Data" headline, short supporting copy ("Enabling traders to stay connected... in real time"), same dark-card treatment as the hero's feature card — this establishes a repeatable card component used throughout the page, not a one-off.

### Section D — Mock app / dashboard showcase (right side, continues from Section B)
- Headline fragment visible: "...K THE POWER / ...RYPTOPRO" (continuation of a heading, cut by the capture) with supporting copy about analyzing "price movements, indicators, and oscillators to spot potential entry and exit points."
- A cluster of overlapping mock UI panels: a mobile phone frame showing a live portfolio screen ($1,857.31 balance, percentage change, candlestick chart, buy/sell tabs), flanked by smaller floating data-card fragments (a mini line chart, an order-book-style numeric list, a small "SOL" balance card). This overlapping, slightly rotated/staggered arrangement of real-looking (but fictional) app UI is the page's signature technique for "showing the product" without a single flat screenshot.

## 5. Component inventory (reusable across the page)

| Component | Where used | Key traits |
|---|---|---|
| Feature card | Hero, Section C | Dark surface, optional eyebrow badge, bold short headline, 1-line description, optional corner icon |
| Primary CTA button | Hero | Orange fill, rounded, icon + label |
| Secondary/play button | Hero | Circular, outlined or subtle fill, icon-only |
| Partner logo strip | Below hero | Horizontal row, monochrome/dimmed logos, generous spacing |
| 3D decorative object | Hero, Section C | Teal, glossy, floating with no container/shadow-box — purely atmospheric |
| Mock app panel (mobile) | Section D | Realistic phone-frame UI, live-looking data, drop shadow to lift it off the dark background |
| Mock data-fragment card | Section D | Small, cropped chart/list snippets that overlap the main mobile mockup, implying a larger connected dashboard |
| Flow-diagram icons | Section B | Simple bracket-and-node diagram, no photography, communicates a process abstractly |
| Lifestyle photo card | Section B | Rounded corners, single instance, used to humanize an otherwise abstract page |

## 6. Layout/spacing principles worth carrying forward

- **Alternating column split:** every section pairs a "text + decorative object" column with a "product/UI proof" column — the page never shows two consecutive sections with the same left/right emphasis.
- **Cards float, they don't grid:** feature cards and mock panels are placed at slightly irregular positions/rotations rather than a strict grid, giving the page a more designed, less templated feel — but text blocks themselves stay strictly left-aligned and grid-disciplined, so the irregularity reads as intentional rather than sloppy.
- **One accent color per functional purpose:** teal = brand/decoration, orange = action. This discipline is the single most portable takeaway for a rebuild.
- **Copy stays short everywhere:** no block of body text exceeds roughly two short sentences anywhere in the captured viewport — headlines and mock-UI data carry the visual weight instead.

## 7. What's not covered by this capture

The screenshot only reaches the top portion of the page (through the start of Section D). Sections further down — pricing/plans, testimonials, FAQ, footer, and any closing CTA — aren't visible and aren't described here. If you need those documented too, scroll further on the live shot and share another capture, or I can note this section as "to be extended" in whatever spec/build doc this feeds into.
