<img src="logo.gif" alt="Primitive Start" width="520">

# Branding

The logo, banners, diagrams, section headers and badges for Primitive Start.
They are all drawn in code, from the HTML pages in [`src/`](src), and rendered
to GIF and PNG with Chromium, so they stay crisp and can be re-rendered when
something changes.

## Assets

| File | Size | Used for |
| --- | --- | --- |
| [`icon.gif`](icon.gif) | 512 × 512 | Project avatar on CurseForge |
| [`logo.gif`](logo.gif) | 1139 × 300 | Icon and wordmark, transparent background |
| [`banner.gif`](banner.gif) | 1600 × 512 | Hero banner at the top of the README and the CurseForge page |
| [`first-day.gif`](first-day.gif) | 1600 × 384 | The five steps from leaves to bone tools |
| [`tiers.gif`](tiers.gif) | 1600 × 344 | Every tool in its three tiers (without the spears, which only 26.x has), and how each tier is made, using the in-game textures |
| [`footer.gif`](footer.gif) | 1600 × 208 | Closing banner |
| [`headers/`](headers) | 1600 × 160 | Section headers |
| [`badges/`](badges) | 80 px high | Download, loader, version and dependency badges. Show them at `height="40"` |
| [`items/`](items) | 64 × 64 | Every inventory texture at 4×, plus the improvised planks and the bone shield (drawn from its 3D model), for the tables in the README and on the CurseForge page. Show them at 32 px |
| [`../common/src/main/resources/primitivestart.png`](../common/src/main/resources/primitivestart.png) | 256 × 256 | The in-game mod icon (mod list, Mod Menu) |

The full-width images share the same width, so they line up when shown at 100%.
The badges are rendered at twice their display size so they stay sharp on
high-density screens.

Every GIF has a PNG of the same name next to it: its first frame, for places
that don't show GIFs. Don't delete those, because older versions of the
CurseForge page load them.

## Where they're used

- [`README.md`](../README.md) uses relative paths.
- [`curseforge.html`](../curseforge.html) (pasted into CurseForge's description
  editor in source mode) loads the images from
  `https://raw.githubusercontent.com/ISenseHostility/PrimitiveStart/HEAD/branding/…`
  (`HEAD` is the repository's default branch), so they only show up once this
  folder is on the default branch.

## Rendering

```bash
cd branding
npm install
npx playwright install chromium
npm run render              # everything
npm run render -- headers/  # only outputs whose path contains "headers/"
npm run render -- .gif      # only what moves
npm run render -- sprites   # a preview sheet of every sprite, in build/
```

[`render.js`](render.js) lists every output: to add a section header, add a line
to its `headers` list and run the render again. The diagrams and item icons read
the mod's own textures from `common/src/main/resources`, so they follow along
when a texture changes.

| Source | What it draws |
| --- | --- |
| [`src/lib/pixel.js`](src/lib/pixel.js) | Palette, sprites (bones, pickaxe, campfire, logs, ingots, section icons) and helpers for movement, dithered gradients, glows, rock textures, shaded material maps and frames. The 32 × 32 mod icon is `PX.icon()` |
| [`src/lib/base.css`](src/lib/base.css) | Fonts, the wordmark styles and chips |
| [`src/icon.html`](src/icon.html) | The mod icon, `?scale=` sets the size |
| [`src/logo.html`](src/logo.html) | Icon and wordmark |
| [`src/banner.html`](src/banner.html) | The hero banner (200 × 64 pixel cave scene at 8×) |
| [`src/first-day.html`](src/first-day.html) | The first-day steps |
| [`src/tiers.html`](src/tiers.html) | The tool tier board |
| [`src/header.html`](src/header.html) | Section headers, `?title=…&icon=…` |
| [`src/badge.html`](src/badge.html) | Badges, `?kind=platform\|loader\|requires\|minecraft` |
| [`src/item.html`](src/item.html) | One item texture, scaled up, `?texture=…` |
| [`src/model.html`](src/model.html) | An item with a 3D model, turned the way an inventory slot shows it |
| [`src/footer.html`](src/footer.html) | The footer |
| [`src/sprites.html`](src/sprites.html) | A preview sheet of every sprite (not published) |

## Movement

A page that moves hands its drawing to `show` in [`pixel.js`](src/lib/pixel.js),
which draws one frame at a time. `clock` holds the current frame, and everything
that moves reads it, mostly through `sway`, `loop`, `during` and `flicker`. A
frame takes 80 ms.

- The first frame has to be the picture without any movement, because it's also
  the PNG.
- Use a multiple of 24 frames, so that everything is back in its place at the end
  of the loop.
- To add movement to a page, list it with `moving` in [`render.js`](render.js).

## Palette

| Name | Hex | Use |
| --- | --- | --- |
| Ink | `#1c120c` | Outlines |
| Cave | `#0f2421` | Panels, badge labels, the cave walls |
| Moss | `#24594d` | Lit cave walls, chips |
| Bone | `#efe3c2` | Text, "Primitive" in the wordmark, the bone tools |
| Copper | `#e2773d` | Accent colour, "Start" in the wordmark, reinforced tools |
| Patina | `#4fbfa5` | Highlights, captions |
| Gold | `#f6c443` | Plated tools, sparkles |
| Earth | `#5b402b` | The cave floor, dirt in the headers |

## Credits

- Fonts: [Jersey 10](https://fonts.google.com/specimen/Jersey+10),
  [Silkscreen](https://fonts.google.com/specimen/Silkscreen) and
  [Pixelify Sans](https://fonts.google.com/specimen/Pixelify+Sans), under the
  SIL Open Font License 1.1 (see [`src/fonts/OFL.txt`](src/fonts/OFL.txt)).
- CurseForge and GitHub glyphs: [Simple Icons](https://simpleicons.org/) (CC0).
  The names and logos belong to their owners.
- Everything else (pixel art, layouts, item textures) is part of Primitive Start, under the
  [MIT License](../LICENSE).
