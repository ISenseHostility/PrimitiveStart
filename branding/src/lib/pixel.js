/*
 * Primitive Start: a tiny pixel-art engine shared by every branding page.
 *
 * Art is drawn on small canvases (1 canvas pixel = 1 art pixel) and scaled up
 * with nearest-neighbour sampling, so every output image stays crisp.
 * Everything is deterministic: random scenery uses a seeded generator.
 */
(function (global) {
  'use strict';

  // ---------------------------------------------------------------- palette
  const C = {
    ink: '#1c120c',        // outlines

    // Earth browns: panels, headers, badges, the cave floor.
    e0: '#140d09',
    e1: '#1e140e',
    e2: '#2a1c13',
    e3: '#38261a',
    e4: '#483222',
    e5: '#5b402b',
    e6: '#715036',

    // Deep cave: teal shadows, the colour of old copper.
    t0: '#0b1b19',
    t1: '#0f2421',
    t2: '#133029',
    t3: '#173a32',
    t4: '#1d4a40',
    t5: '#24594d',
    t6: '#2c695a',
    t7: '#3d836f',
    t8: '#5aa08a',

    // Stone: warm greys.
    s0: '#181412',
    s1: '#221d1a',
    s2: '#2d2723',
    s3: '#3a322d',
    s4: '#4a4039',
    s5: '#5d5148',
    s6: '#776a5e',

    white: '#ffffff',
    bone: '#efe3c2',
    boneLight: '#fffaea',
    boneDim: '#d6c69c',
    boneDark: '#a8956c',
    boneDeep: '#6f5f43',

    copper: '#e2773d',
    copperLight: '#ffa76b',
    copperDark: '#a94d27',
    copperDeep: '#6c2e19',
    patina: '#4fbfa5',
    patinaLight: '#98ead3',
    patinaDark: '#2b8a78',

    gold: '#f6c443',
    goldLight: '#fff0a0',
    goldDark: '#c2861b',
    goldDeep: '#7e5017',

    iron: '#dcb9a0',
    ironDark: '#a27f69',

    flame: '#ff8a2b',
    flameHot: '#ffcb4d',
    flameCore: '#fff4c8',
    ember: '#d8462a',
    smoke: '#6b625b',

    ochre: '#c8663b',
    ochreDark: '#8f3d25',

    leaf: '#5f9e37',
    leafLight: '#8fca4f',
    leafDark: '#3c7429',
    leafDeep: '#25501f',

    wood: '#9a6436',
    woodLight: '#c08550',
    woodDark: '#653a1f',
    woodDeep: '#3f2414',

    // Daylight outside the cave.
    sky0: '#6ab7d6',
    sky1: '#8dcbe0',
    sky2: '#b5ddea',
    sky3: '#dcefe9',
    sky4: '#f6f1d2',
    hill: '#8fbf8a',
    hillDark: '#6fa26a',
  };

  // ----------------------------------------------------------------- random
  function rng(seed) {
    let a = seed >>> 0;
    return function () {
      a = (a + 0x6d2b79f5) >>> 0;
      let t = a;
      t = Math.imul(t ^ (t >>> 15), t | 1);
      t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
      return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
    };
  }

  // ---------------------------------------------------------------- canvas
  function canvas(w, h) {
    const c = document.createElement('canvas');
    c.width = w;
    c.height = h;
    const ctx = c.getContext('2d');
    ctx.imageSmoothingEnabled = false;
    return c;
  }

  function px(ctx, x, y, color) {
    if (!color) return;
    ctx.fillStyle = color;
    ctx.fillRect(x, y, 1, 1);
  }

  function rect(ctx, x, y, w, h, color) {
    ctx.fillStyle = color;
    ctx.fillRect(x, y, w, h);
  }

  /** Nearest-neighbour upscale of an art canvas into a new canvas. */
  function scaled(src, s) {
    const c = canvas(src.width * s, src.height * s);
    const ctx = c.getContext('2d');
    ctx.imageSmoothingEnabled = false;
    ctx.drawImage(src, 0, 0, c.width, c.height);
    return c;
  }

  /** Shades a hex colour by factor `f` (below 1 darkens, above 1 lightens). */
  function shade(hex, f) {
    return '#' + [0, 2, 4].map((i) => Math.max(0, Math.min(255,
      Math.round(parseInt(hex.slice(1 + i, 3 + i), 16) * f))).toString(16).padStart(2, '0')).join('');
  }

  // ------------------------------------------------------------- dithering
  const BAYER4 = [
    [0, 8, 2, 10],
    [12, 4, 14, 6],
    [3, 11, 1, 9],
    [15, 7, 13, 5],
  ];

  /** Picks between two colours using an ordered dither (t in 0..1). */
  function dither(x, y, t, a, b) {
    return (BAYER4[y & 3][x & 3] + 0.5) / 16 < t ? b : a;
  }

  /** Vertical gradient through `stops` (array of colours) with ordered dithering. */
  function vGradient(ctx, x0, y0, w, h, stops) {
    const n = stops.length - 1;
    for (let y = 0; y < h; y++) {
      const f = (y / Math.max(1, h - 1)) * n;
      const i = Math.min(n - 1, Math.floor(f));
      const t = f - i;
      for (let x = 0; x < w; x++) {
        px(ctx, x0 + x, y0 + y, dither(x0 + x, y0 + y, t, stops[i], stops[i + 1]));
      }
    }
  }

  /** Soft circular glow made of dithered rings, drawn only where `mask` allows. */
  function glow(ctx, cx, cy, radius, colors, mask, squash = 1) {
    const n = colors.length;
    for (let y = Math.floor(cy - radius); y <= cy + radius; y++) {
      for (let x = Math.floor(cx - radius); x <= cx + radius; x++) {
        if (mask && !mask(x, y)) continue;
        const d = Math.hypot(x + 0.5 - cx, (y + 0.5 - cy) / squash) / radius;
        if (d >= 1) continue;
        const f = (1 - d) * n; // 0 at the rim, n at the centre
        const i = Math.floor(f);
        const t = f - i;
        if (i === 0) {
          if ((BAYER4[y & 3][x & 3] + 0.5) / 16 < t) px(ctx, x, y, colors[0]);
        } else {
          px(ctx, x, y, dither(x, y, t, colors[i - 1], colors[Math.min(i, n - 1)]));
        }
      }
    }
  }

  // ---------------------------------------------------------------- sprites
  /**
   * A sprite from an ASCII map. `.` and space are transparent; every other
   * character is looked up in `pal`.
   */
  function sprite(rows, pal) {
    const w = rows[0].length;
    rows.forEach((r, i) => {
      if (r.length !== w) throw new Error(`sprite row ${i} is ${r.length} wide, expected ${w}`);
      [...r].forEach((ch) => {
        if (ch !== '.' && ch !== ' ' && !(ch in pal)) throw new Error(`no colour for '${ch}'`);
      });
    });
    const data = rows.map((r) => [...r].map((ch) => (ch === '.' || ch === ' ' ? null : pal[ch])));
    return { w, h: rows.length, data };
  }

  /**
   * A shaded sprite from an inside-test: pixels touching the outside on the top
   * or left get the light shade, on the bottom or right the dark shade, and a
   * one-pixel outline is added around the shape (so the sprite grows by 2).
   */
  function bevel(w, h, inside, col) {
    const ins = (x, y) => x >= 0 && y >= 0 && x < w && y < h && inside(x, y);
    const data = [];
    for (let y = -1; y <= h; y++) {
      const row = [];
      for (let x = -1; x <= w; x++) {
        let c = null;
        if (ins(x, y)) {
          if (!ins(x, y - 1) || !ins(x - 1, y)) c = col.light || col.fill;
          else if (!ins(x, y + 1) || !ins(x + 1, y)) c = col.dark || col.fill;
          else c = col.fill;
          if (col.paint) c = col.paint(x, y, c) || c;
        } else if (col.outline && (ins(x - 1, y) || ins(x + 1, y) || ins(x, y - 1) || ins(x, y + 1))) {
          c = col.outline;
        }
        row.push(c);
      }
      data.push(row);
    }
    return { w: w + 2, h: h + 2, data };
  }

  /** Shaded sprite from a mask drawn with `#` (inside) and `.` (outside). */
  function mask(rows, col) {
    const w = rows[0].length;
    return bevel(w, rows.length, (x, y) => rows[y][x] === '#', col);
  }

  function draw(ctx, spr, x, y, opts = {}) {
    for (let j = 0; j < spr.h; j++) {
      for (let i = 0; i < spr.w; i++) {
        const c = spr.data[j][opts.flip ? spr.w - 1 - i : i];
        if (c) px(ctx, x + i, y + j, opts.tint || c);
      }
    }
  }

  /** Stacks sprites into one: each part is [sprite, x, y]; later parts sit on top. */
  function compose(w, h, parts) {
    const data = Array.from({ length: h }, () => Array(w).fill(null));
    parts.forEach(([spr, ox, oy]) => spr.data.forEach((row, j) => row.forEach((c, i) => {
      const X = ox + i, Y = oy + j;
      if (c && X >= 0 && Y >= 0 && X < w && Y < h) data[Y][X] = c;
    })));
    return { w, h, data };
  }

  /** Adds a one-pixel outline around every opaque pixel (the sprite grows by 2). */
  function outline(spr, color = C.ink) {
    const at = (x, y) => (x >= 0 && y >= 0 && x < spr.w && y < spr.h ? spr.data[y][x] : null);
    const data = [];
    for (let y = -1; y <= spr.h; y++) {
      const row = [];
      for (let x = -1; x <= spr.w; x++) {
        const c = at(x, y);
        row.push(c || (at(x - 1, y) || at(x + 1, y) || at(x, y - 1) || at(x, y + 1) ? color : null));
      }
      data.push(row);
    }
    return { w: spr.w + 2, h: spr.h + 2, data };
  }

  /** Draws a sprite onto its own canvas, scaled by `s`. */
  function spriteCanvas(spr, s) {
    const c = canvas(spr.w, spr.h);
    draw(c.getContext('2d'), spr, 0, 0);
    return scaled(c, s);
  }

  // ------------------------------------------------------------- textures
  /** The mod's own textures, relative to the pages in branding/src. */
  const TEX = '../../common/src/main/resources/assets/primitivestart/textures/';

  /**
   * Loads one of the mod's textures (e.g. 'item/bone_pickaxe') as a sprite.
   * Needs Chromium started with --allow-file-access-from-files (render.js does).
   */
  function texture(name) {
    return new Promise((resolve, reject) => {
      const img = new Image();
      img.onload = () => {
        const c = canvas(img.width, img.height);
        const ctx = c.getContext('2d');
        ctx.drawImage(img, 0, 0);
        const d = ctx.getImageData(0, 0, img.width, img.height).data;
        const data = [];
        for (let y = 0; y < img.height; y++) {
          const row = [];
          for (let x = 0; x < img.width; x++) {
            const i = (y * img.width + x) * 4;
            row.push(d[i + 3] < 128 ? null : '#' + [d[i], d[i + 1], d[i + 2]].map((v) => v.toString(16).padStart(2, '0')).join(''));
          }
          data.push(row);
        }
        resolve({ w: img.width, h: img.height, data });
      };
      img.onerror = () => reject(new Error('missing texture ' + name));
      img.src = TEX + name + '.png';
    });
  }

  /** Loads several textures at once: resolves to { name: sprite }. */
  function textures(names) {
    return Promise.all(names.map(texture)).then((list) => Object.fromEntries(names.map((n, i) => [n, list[i]])));
  }

  // -------------------------------------------------------- sprite library
  const S = {};

  /** Distance from point p to the segment a-b. */
  function segDist(px_, py, ax, ay, bx, by) {
    const dx = bx - ax, dy = by - ay;
    const t = Math.max(0, Math.min(1, ((px_ - ax) * dx + (py - ay) * dy) / (dx * dx + dy * dy || 1)));
    return Math.hypot(px_ - (ax + t * dx), py - (ay + t * dy));
  }

  /**
   * A bone lying diagonally (top left to bottom right) in an n×n box: a shaft
   * with a pair of round knobs at each end.
   */
  S.bone = (n = 11, opts = {}) => {
    const k = opts.knob ?? 1.45, w = opts.width ?? 0.95;
    const a = 2.2, b = n - 2.2;
    const ends = [[a, a, -1], [b, b, 1]];
    const inside = (x, y) => {
      const X = x + 0.5, Y = y + 0.5;
      if (segDist(X, Y, a, a, b, b) <= w) return true;
      return ends.some(([ex, ey]) => {
        // Two knobs side by side, across the shaft.
        const o = 1.25;
        return Math.hypot(X - (ex + o), Y - (ey - o)) <= k || Math.hypot(X - (ex - o), Y - (ey + o)) <= k;
      });
    };
    return bevel(n, n, inside, {
      fill: opts.fill || C.bone, light: opts.light || C.boneLight, dark: opts.dark || C.boneDark,
      outline: opts.outline === undefined ? C.ink : opts.outline,
    });
  };

  /**
   * A sprite from an ASCII map of materials: each character names a material
   * ({ fill, light, dark }). Pixels on the top or left edge of the shape get the
   * light shade, on the bottom or right edge the dark shade, and the shape gets
   * a one-pixel outline (so the sprite grows by 2). `flat` lists characters that
   * keep their fill colour wherever they are (for hand-placed details).
   */
  function shaded(rows, mats, opts = {}) {
    const h = rows.length, w = rows[0].length;
    rows.forEach((r, i) => { if (r.length !== w) throw new Error(`row ${i} is ${r.length} wide, expected ${w}`); });
    const at = (x, y) => (x >= 0 && y >= 0 && x < w && y < h && rows[y][x] !== '.' ? rows[y][x] : null);
    const flat = opts.flat || '';
    const data = [];
    for (let y = -1; y <= h; y++) {
      const row = [];
      for (let x = -1; x <= w; x++) {
        const ch = at(x, y);
        let c = null;
        if (ch) {
          const m = mats[ch];
          if (!m) throw new Error(`no material for '${ch}'`);
          if (flat.includes(ch)) c = m.fill;
          else if (!at(x, y - 1) || !at(x - 1, y)) c = m.light || m.fill;
          else if (!at(x, y + 1) || !at(x + 1, y)) c = m.dark || m.fill;
          else c = m.fill;
        } else if (at(x - 1, y) || at(x + 1, y) || at(x, y - 1) || at(x, y + 1)) {
          c = opts.outline === undefined ? C.ink : opts.outline;
        }
        row.push(c);
      }
      data.push(row);
    }
    return { w: w + 2, h: h + 2, data };
  }

  // ------------------------------------------------------- lit 3D shapes
  /*
   * For the big pickaxe: each part is a rounded solid (spheres and rods) seen
   * from above. Where parts overlap, the one standing taller wins; each pixel
   * is lit from the top left and picks its colour from its material's ramp.
   */

  /** Height and surface normal of a sphere at point (X, Y), or null outside it. */
  function dome(X, Y, cx, cy, r) {
    const dx = X - cx, dy = Y - cy, d2 = dx * dx + dy * dy;
    if (d2 > r * r) return null;
    const z = Math.sqrt(r * r - d2);
    return { z, nx: dx / r, ny: dy / r, nz: z / r };
  }

  /** The point of segment a-b nearest to (X, Y), and how far along it lies (0..1). */
  function nearest(X, Y, ax, ay, bx, by) {
    const dx = bx - ax, dy = by - ay;
    const t = Math.max(0, Math.min(1, ((X - ax) * dx + (Y - ay) * dy) / (dx * dx + dy * dy || 1)));
    return [ax + t * dx, ay + t * dy, t];
  }

  /** A rod from a to b; with `square`, its ends are cut off flat instead of rounded. */
  function rod(ax, ay, bx, by, r, square = false) {
    return (X, Y) => {
      const [cx, cy, t] = nearest(X, Y, ax, ay, bx, by);
      if (square && (t <= 0 || t >= 1)) return null;
      return dome(X, Y, cx, cy, r);
    };
  }

  /** A tube along `points` ([x, y, t] from a curve), `radius(t)` thick. */
  function tube(points, radius) {
    return (X, Y) => {
      let best = null, bd = Infinity;
      for (let i = 0; i < points.length - 1; i++) {
        const [ax, ay, ta] = points[i], [bx, by, tb] = points[i + 1];
        const [cx, cy, u] = nearest(X, Y, ax, ay, bx, by);
        const d = Math.hypot(X - cx, Y - cy);
        if (d < bd) { bd = d; best = [cx, cy, ta + (tb - ta) * u]; }
      }
      return dome(X, Y, best[0], best[1], radius(best[2]));
    };
  }

  /** Points along a quadratic Bezier curve, as [x, y, t]. */
  function bezier(p0, p1, p2, n = 120) {
    return Array.from({ length: n + 1 }, (_, i) => {
      const t = i / n, a = (1 - t) * (1 - t), b = 2 * (1 - t) * t, c = t * t;
      return [a * p0[0] + b * p1[0] + c * p2[0], a * p0[1] + b * p1[1] + c * p2[1], t];
    });
  }

  // Light from the top left, a little in front.
  const SUN = (() => { const v = [-0.62, -0.72, 0.78], m = Math.hypot(...v); return v.map((k) => k / m); })();

  // Colour ramps, brightest first: [lowest brightness for this colour, colour].
  const RAMPS = {
    bone: [[0.93, C.white], [0.7, C.boneLight], [0.4, C.bone], [0.1, C.boneDim], [-0.3, C.boneDark], [-9, C.boneDeep]],
    wood: [[0.8, '#d39a62'], [0.48, C.woodLight], [0.1, C.wood], [-0.3, C.woodDark], [-9, C.woodDeep]],
    copper: [[0.88, '#ffd2a8'], [0.55, C.copperLight], [0.15, C.copper], [-0.3, C.copperDark], [-9, C.copperDeep]],
  };

  /**
   * The bone pickaxe drawn big for the mod icon, laid out on the icon's 32×32
   * grid (outlined, so 34×34: draw it at -1, -1). The head is a curved bone,
   * thinner in the middle, with a pair of knobs at each end; the wooden handle
   * runs under it and pokes out on top, bound with a few turns of copper wire.
   */
  S.bigPickaxe = () => {
    const W = 32, H = 32;
    // Symmetric about the line x + y = 31, which the handle runs along.
    const P0 = [6.4, 7.2], P1 = [25.2, 5.6], P2 = [31 - P0[1], 31 - P0[0]];
    const curve = bezier(P0, P1, P2);
    const parts = [];

    const thickness = (t) => { const e = Math.abs(t - 0.5) * 2; return 1.35 + 0.45 * e * e * e; };
    parts.push({ mat: 'bone', z: 0, at: tube(curve, thickness) });
    [[P0, P1], [P2, P1]].forEach(([end, ctrl]) => {
      let tx = end[0] - ctrl[0], ty = end[1] - ctrl[1];
      const m = Math.hypot(tx, ty); tx /= m; ty /= m;
      [1, -1].forEach((side) => {
        const kx = end[0] + tx * 0.2 - side * ty * 1.55, ky = end[1] + ty * 0.2 + side * tx * 1.55;
        parts.push({ mat: 'bone', z: 0, at: (X, Y) => dome(X, Y, kx, ky, 1.62) });
      });
    });

    // Positions along the handle, measured down from where it meets the head.
    const [jx, jy] = curve[curve.length >> 1];
    const down = (s) => [jx - s / Math.SQRT2, jy + s / Math.SQRT2];
    parts.push({ mat: 'wood', z: -2, at: rod(...down(23.4), ...down(-3), 1.5) });
    parts.push({ mat: 'copper', z: -0.6, at: rod(...down(0.7), ...down(7.4), 2, true), wire: true });

    const cell = Array.from({ length: H }, () => Array(W).fill(null));
    for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) {
      let top = null;
      parts.forEach((p) => {
        const h = p.at(x + 0.5, y + 0.5);
        if (h && (!top || h.z + p.z > top.z)) top = { ...h, z: h.z + p.z, p };
      });
      if (!top) continue;
      const ramp = RAMPS[top.p.mat];
      const b = top.nx * SUN[0] + top.ny * SUN[1] + top.nz * SUN[2];
      let k = ramp.findIndex(([min]) => b >= min);
      let patina = false;
      if (top.p.wire && ((x - y) % 3 + 3) % 3 === 0) {
        // Every third diagonal is the dark gap between two turns of wire, flecked with patina.
        k = Math.min(ramp.length - 1, k + 2);
        patina = (x + y) % 4 === 1 && k < ramp.length - 1;
      }
      cell[y][x] = { k, z: top.z, mat: top.p.mat, patina };
    }

    // A part tucked under another is shaded where they meet, more so below and right of it.
    const data = cell.map((row, y) => row.map((c, x) => {
      if (!c) return null;
      const over = (dx, dy) => { const n = cell[y + dy] && cell[y + dy][x + dx]; return n && n.mat !== c.mat && n.z > c.z; };
      const ramp = RAMPS[c.mat];
      const k = c.k + (over(-1, 0) || over(0, -1) ? 2 : over(1, 0) || over(0, 1) ? 1 : 0);
      return c.patina && k === c.k ? C.patinaDark : ramp[Math.min(ramp.length - 1, k)][1];
    }));
    return outline({ w: W, h: H, data });
  };

  /** A bone lying on its side, knobs up and down at both ends. */
  S.boneFlat = (len = 11) => mask([
    '##' + '.'.repeat(len - 4) + '##',
    '#'.repeat(len),
    '#'.repeat(len),
    '##' + '.'.repeat(len - 4) + '##',
  ], { fill: C.bone, light: C.boneLight, dark: C.boneDark, outline: C.ink });

  /**
   * An ore block set into the rock: stone with clumps of ore, `cols` being
   * { fill, light, dark } of the ore.
   */
  S.oreBlock = (cols, seed = 1, n = 10) => {
    const rand = rng(seed);
    const spots = new Map();
    for (let k = 0; k < 5; k++) {
      const x = 1 + Math.floor(rand() * (n - 3)), y = 1 + Math.floor(rand() * (n - 3));
      spots.set(x + ',' + y, cols.light);
      spots.set(x + 1 + ',' + y, cols.fill);
      spots.set(x + ',' + (y + 1), cols.fill);
      spots.set(x + 1 + ',' + (y + 1), cols.dark);
    }
    return bevel(n, n, () => true, {
      fill: C.s5, light: C.s6, dark: C.s4, outline: C.ink,
      paint: (x, y, c) => spots.get(x + ',' + y) || ((x * 7 + y * 5) % 11 === 0 ? C.s4 : null),
    });
  };

  // Four-pointed twinkle star, gold.
  S.star = () => mask([
    '....#....',
    '....#....',
    '...###...',
    '..#####..',
    '#########',
    '..#####..',
    '...###...',
    '....#....',
    '....#....',
  ], { fill: C.gold, light: C.goldLight, dark: C.goldDark, outline: C.ink });

  S.sparkle = (color = C.bone, core = C.white, rim = C.copperDark) => sprite([
    '..a..',
    '..b..',
    'abcba',
    '..b..',
    '..a..',
  ], { a: rim, b: color, c: core });

  /** A campfire: two crossed logs in a ring of stones, with a crackling fire. */
  S.campfire = () => sprite([
    '.......a.........',
    '......aba........',
    '.....abba..a.....',
    '.....abcba.ab....',
    '....abccba.aba...',
    '...abcdccbaabba..',
    '...abcddcccbcba..',
    '..abccdddcccba...',
    '..abcdddddccba...',
    '...abcddddcba....',
    '..LlabcccbaLLl...',
    '.oLLlLabbaLLl.o..',
    'oSoWWwLlLLlwWWoSo',
    'oSsoWWWwwWWWWosSo',
    '.ooooooooooooooo.',
  ], {
    a: C.flame, b: C.flameHot, c: C.flameCore, d: C.white,
    L: C.wood, l: C.woodLight, W: C.woodDark, w: C.woodDeep,
    S: C.s5, s: C.s4, o: C.ink,
  });

  /** A stick, the hard-won reward for breaking leaves. */
  S.stick = () => sprite([
    '..........oo',
    '.........olo',
    '........olwo',
    '.......olwo.',
    '......olwo..',
    '.....olwo...',
    '....olwo....',
    '...olwo.....',
    '..olwo......',
    '.olwo.......',
    'olwo........',
    'oo..........',
  ], { o: C.ink, l: C.woodLight, w: C.wood });

  /** A leaf block, a little bushy at the edges. */
  S.leaves = () => {
    const rand = rng(41);
    const cols = [C.leafDeep, C.leafDark, C.leaf, C.leafLight];
    const n = 14;
    const holes = new Set(['0,0', '13,0', '0,13', '13,13', '6,0', '0,7', '13,5', '8,13']);
    return bevel(n, n, (x, y) => !holes.has(x + ',' + y), {
      fill: C.leaf, light: C.leafLight, dark: C.leafDark, outline: C.ink,
      paint: (x, y, c) => {
        if (c !== C.leaf) return c;
        const r = rand();
        return r < 0.18 ? cols[0] : r < 0.45 ? cols[1] : r < 0.85 ? cols[2] : cols[3];
      },
    });
  };

  /** A log seen end-on: bark around the outside, growth rings inside. */
  S.log = (d = 14) => {
    const r = d / 2;
    const dist = (x, y) => Math.hypot(x + 0.5 - r, y + 0.5 - r);
    return bevel(d, d, (x, y) => dist(x, y) <= r, {
      fill: '#c99a63', light: C.woodLight, dark: C.woodDeep, outline: C.ink,
      paint: (x, y, c) => {
        const k = dist(x, y);
        if (k > r - 1.6) return c === C.woodDeep ? C.woodDeep : C.woodDark;   // bark
        if (k < 1.2) return '#8a5a30';                                          // the heart
        return Math.round(k) % 2 === 0 ? '#c99a63' : '#a87742';                 // rings
      },
    });
  };

  /** A crafting table: a grid on top, a saw and a hammer hanging on the front. */
  S.craftingTable = () => sprite([
    'oooooooooooooooo',
    'oTtTtTtTTtTtTtTo',
    'otDtttDttttDtttO',
    'oTDDDDDDDDDDDDTo',
    'otttDtttDtttDtto',
    'oDDDDDDDDDDDDDDo',
    'oWwwwwwwWwwwwwwo',
    'oWwsswwwWwwhhwwo',
    'oWwsSswwWwwhHwwo',
    'oWwwsSswWwwlhwwo',
    'oWwwwsSwWwwlwwwo',
    'oWwwwwswWwwlwwwo',
    'oWwwwwwwWwwlwwwo',
    'oWwwwwwwWwwwwwwo',
    'oWWWWWWWWWWWWWWo',
    'oooooooooooooooo',
  ], {
    o: C.ink, O: C.ink, T: '#d8a86a', t: '#c08550', D: C.woodDark,
    W: C.woodDark, w: C.wood, s: C.s6, S: '#b8aea2', h: C.s5, H: C.s6, l: C.woodLight,
  });

  /** Raw copper: a lumpy nugget with green spots. */
  S.rawCopper = () => mask([
    '...####.....',
    '..#######...',
    '.##########.',
    '############',
    '############',
    '.###########',
    '..#########.',
    '....#####...',
  ], {
    fill: C.copper, light: C.copperLight, dark: C.copperDark, outline: C.ink,
    paint: (x, y, c) => (c === C.copper && (x * 5 + y * 7) % 13 === 0 ? C.patina : (c === C.copper && (x + y * 3) % 7 === 0 ? C.copperDark : null)),
  });

  /** An ingot in three-quarter view: lit top, front face, shaded right side. Gold by default. */
  S.ingot = (col = { top: '#fff6c8', light: C.goldLight, fill: C.gold, side: C.goldDark, base: '#d99a26' }) => shaded([
    '...TTTTTTTTTT',
    '..LLLLLLLLLLR',
    '.LLLLLLLLLLRR',
    'FFFFFFFFFFRRR',
    'FFFFFFFFFFRR.',
    'DDDDDDDDDDR..',
  ], {
    T: { fill: col.top }, L: { fill: col.light }, F: { fill: col.fill }, R: { fill: col.side }, D: { fill: col.base },
  }, { flat: 'TLFRD' });

  /** A feather, for the plucking. */
  S.feather = () => sprite([
    '........ooo',
    '.......owwo',
    '......owwvo',
    '.....owwwvo',
    '....owwwvo.',
    '...owwwvo..',
    '..owwwvo...',
    '..owwvo....',
    '.oqvvo.....',
    'oqoo.......',
    'oo.........',
  ], { o: C.ink, w: C.white, v: C.boneDim, q: C.boneDark });

  S.arrow = () => mask([
    '..#####..',
    '..#####..',
    '..#####..',
    '..#####..',
    '#########',
    '.#######.',
    '..#####..',
    '...###...',
    '....#....',
  ], { fill: C.copper, light: C.copperLight, dark: C.copperDark, outline: C.ink });

  S.tray = () => mask([
    '#.........#',
    '#.........#',
    '###########',
  ], { fill: C.bone, light: C.boneLight, dark: C.boneDark, outline: C.ink });

  /** A small right-pointing arrow for diagrams. */
  S.next = () => mask([
    '....#...',
    '....##..',
    '#######.',
    '########',
    '#######.',
    '....##..',
    '....#...',
  ], { fill: C.bone, light: C.boneLight, dark: C.boneDark, outline: C.ink });

  S.plus = () => mask([
    '..##..',
    '..##..',
    '######',
    '######',
    '..##..',
    '..##..',
  ], { fill: C.bone, light: C.boneLight, dark: C.boneDark, outline: C.ink });

  S.question = () => mask([
    '.#####.',
    '###.###',
    '##...##',
    '....###',
    '...###.',
    '..###..',
    '..##...',
    '.......',
    '..##...',
    '..##...',
  ], { fill: C.bone, light: C.boneLight, dark: C.boneDark, outline: C.ink });

  S.gear = (d = 13) => {
    const c = d / 2;
    const inside = (x, y) => {
      const dx = x + 0.5 - c, dy = y + 0.5 - c;
      const r = Math.hypot(dx, dy);
      const a = Math.atan2(dy, dx) + Math.PI / 8;
      const tooth = ((a / (Math.PI / 4)) % 1 + 1) % 1 < 0.5;
      if (r < d * 0.16) return false;
      return r <= d * 0.36 || (r <= d * 0.5 && tooth);
    };
    return bevel(d, d, inside, { fill: C.copper, light: C.copperLight, dark: C.copperDark, outline: C.ink });
  };

  S.puzzle = () => mask([
    '....####........',
    '...######.......',
    '...######.......',
    '....####........',
    '############....',
    '############....',
    '############....',
    '############.##.',
    '..##############',
    '..##############',
    '..##############',
    '..##############',
    '############.##.',
    '############....',
    '############....',
    '############....',
  ], { fill: C.patina, light: C.patinaLight, dark: C.patinaDark, outline: C.ink });

  S.bubble = () => {
    const inside = (x, y) => {
      const X = x + 0.5, Y = y + 0.5;
      const inRect = (X >= 1 && X <= 14 && Y >= 0 && Y <= 9) && !(
        (X < 2 && Y < 1) || (X > 13 && Y < 1) || (X < 2 && Y > 8) || (X > 13 && Y > 8));
      const tail = Y > 9 && Y <= 12 && X >= 3 && X <= 3 + (12 - Y) * 1.4 + 0.5;
      return inRect || tail;
    };
    const dots = [[4, 4], [5, 4], [7, 4], [8, 4], [10, 4], [11, 4], [4, 5], [5, 5], [7, 5], [8, 5], [10, 5], [11, 5]];
    return bevel(15, 12, inside, {
      fill: C.bone, light: C.boneLight, dark: C.boneDark, outline: C.ink,
      paint: (x, y) => (dots.some(([a, b]) => a === x && b === y) ? C.e3 : null),
    });
  };

  S.hammer = () => {
    const head = mask([
      '.##########.',
      '############',
      '############',
      '.##########.',
    ], { fill: C.s6, light: '#a1958a', dark: C.s4, outline: C.ink });
    const handle = mask(['##', '##', '##', '##', '##', '##', '##', '##'],
      { fill: C.wood, light: C.woodLight, dark: C.woodDark, outline: C.ink });
    return compose(head.w, head.h + handle.h - 1, [[handle, 5, head.h - 1], [head, 0, 0]]);
  };

  /** A sheet of paper with a scribbled recipe. */
  S.scroll = () => sprite([
    '.oooooooooooo.',
    'oBbbbbbbbbbbbo',
    'obwwwwwwwwwwdo',
    'obwkkkwkkkkwdo',
    'obwwwwwwwwwwdo',
    'obwkkkkkwkkwdo',
    'obwwwwwwwwwwdo',
    'obwkkwkkkkkwdo',
    'obwwwwwwwwwwdo',
    'obwkkkkwkkwwdo',
    'obwwwwwwwwwwdo',
    'oBddddddddddDo',
    '.oooooooooooo.',
  ], { o: C.ink, B: C.boneDim, b: C.boneLight, w: C.bone, d: C.boneDark, D: C.boneDeep, k: C.boneDeep });

  // ------------------------------------------------------------- scenery
  /** Blocky heightmap: steps of random width, flat across `flats` ([x0, x1, y]). */
  function heights(w, seed, base, spread, step, flats = []) {
    const rand = rng(seed), h = [];
    let cur = base, run = 0;
    for (let x = 0; x < w; x++) {
      const flat = flats.find(([a, b]) => x >= a && x <= b);
      if (flat) { cur = flat[2]; run = 0; } else if (run-- <= 0) {
        cur = Math.max(base - spread, Math.min(base + spread, cur + Math.round((rand() - 0.5) * 2 * step)));
        run = 2 + Math.floor(rand() * 6);
      }
      h.push(cur);
    }
    return h;
  }

  /**
   * A tree: a trunk under a lumpy crown made of three overlapping blobs, lit
   * from the top left.
   */
  function tree(ctx, x, ground, h, col, seed = 1) {
    const rand = rng(seed);
    const r = Math.max(3, Math.round(h * 0.6));
    const cy = ground - h - r + 2;
    for (let j = 0; j < h; j++) px(ctx, x, ground - j - 1, col.trunk);
    if (h > 5) for (let j = 0; j < h - 2; j++) px(ctx, x + 1, ground - j - 1, col.trunkDark || col.trunk);
    const blobs = [[0, -r * 0.25, r], [-r * 0.65, r * 0.25, r * 0.72], [r * 0.7, r * 0.2, r * 0.75]];
    const inCrown = (i, j) => blobs.some(([bx, by, br]) => Math.hypot(i + 0.5 - bx, j + 0.5 - by) <= br);
    for (let j = -r * 1.4; j <= r * 1.2; j++) {
      for (let i = -r * 1.6; i <= r * 1.6; i++) {
        const I = Math.round(i), J = Math.round(j);
        if (!inCrown(I, J)) continue;
        const edge = !inCrown(I, J - 1) || !inCrown(I - 1, J) || !inCrown(I + 1, J) || !inCrown(I, J + 1);
        if (edge && rand() < 0.25) continue;
        let c = col.leaf;
        if (col.leafLight && (!inCrown(I, J - 1) || !inCrown(I - 1, J)) && I < r * 0.5) c = col.leafLight;
        else if (col.leafDark && (!inCrown(I, J + 1) || !inCrown(I + 1, J) || J > r * 0.55)) c = col.leafDark;
        px(ctx, x + I, cy + J, c);
      }
    }
  }

  /**
   * Rock texture: sprinkles darker and lighter specks over whatever is there,
   * where `mask` allows. `cols` are [dark, light].
   */
  function grain(ctx, x0, y0, w, h, seed, density, cols, mask) {
    const rand = rng(seed);
    for (let y = y0; y < y0 + h; y++) {
      for (let x = x0; x < x0 + w; x++) {
        const r = rand();
        if (r >= density || (mask && !mask(x, y))) continue;
        px(ctx, x, y, r < density * 0.6 ? cols[0] : cols[1]);
      }
    }
  }

  /** An ore vein: little clumps of coloured specks with a highlight. */
  function ore(ctx, cx, cy, seed, cols, count = 4) {
    const rand = rng(seed);
    for (let k = 0; k < count; k++) {
      const x = cx + Math.round((rand() - 0.5) * 6), y = cy + Math.round((rand() - 0.5) * 5);
      px(ctx, x, y, cols.fill);
      px(ctx, x + 1, y, cols.dark);
      px(ctx, x, y + 1, cols.dark);
      if (rand() < 0.6) px(ctx, x - 1, y, cols.fill);
      px(ctx, x, y - (rand() < 0.5 ? 1 : 0), cols.light);
    }
  }

  /** Rounded-rectangle frame: clears the corners and draws a 1px outline. */
  function frame(ctx, w, h, r, outlineColor, inner) {
    const inside = (x, y) => {
      if (x < 0 || y < 0 || x >= w || y >= h) return false;
      const cx = x < r ? r : x >= w - r ? w - r : x + 0.5;
      const cy = y < r ? r : y >= h - r ? h - r : y + 0.5;
      return Math.hypot(x + 0.5 - cx, y + 0.5 - cy) <= r;
    };
    for (let y = 0; y < h; y++) {
      for (let x = 0; x < w; x++) {
        if (!inside(x, y)) ctx.clearRect(x, y, 1, 1);
        else if (!inside(x - 1, y) || !inside(x + 1, y) || !inside(x, y - 1) || !inside(x, y + 1)) px(ctx, x, y, outlineColor);
        else if (inner && (!inside(x, y - 2) || !inside(x - 2, y) || !inside(x + 2, y))) px(ctx, x, y, inner);
      }
    }
    return inside;
  }

  /**
   * The 32×32 mod icon: the bone pickaxe on a bevelled tile of copper-green
   * rock, with copper and gold ore glinting around it.
   */
  function icon() {
    const W = 32, H = 32;
    const sub = canvas(W, H);
    const c = sub.getContext('2d', { willReadFrequently: true });
    let d;
    const snap = () => { d = c.getImageData(0, 0, W, H).data; };
    const at = (x, y) => '#' + [0, 1, 2].map((k) => d[(y * W + x) * 4 + k].toString(16).padStart(2, '0')).join('');

    // Rock: dark in the corners, lit up behind the pickaxe.
    rect(c, 0, 0, W, H, C.t1);
    const inside = frame(c, W, H, 3, C.ink, null);
    const inner = (x, y) => inside(x, y) && x > 0 && y > 0 && x < W - 1 && y < H - 1;
    glow(c, 16, 15, 23, [C.t2, C.t3, C.t4, C.t5], inner);

    // Chips in the rock: a lit pixel over a shadowed one.
    snap();
    const rand = rng(11);
    for (let k = 0; k < 30; k++) {
      const x = 2 + Math.floor(rand() * (W - 5)), y = 2 + Math.floor(rand() * (H - 5));
      if (!inner(x, y) || !inner(x + 1, y + 1)) continue;
      px(c, x, y, shade(at(x, y), 1.25));
      px(c, x + 1, y + 1, shade(at(x + 1, y + 1), 0.75));
    }

    // Copper ore up in the corner and gold down below: where the pickaxe is headed.
    // l, f and d are the ore's light, fill and dark, p is patina, s the shadow it casts.
    const vein = (x0, y0, col, rows) => {
      snap();
      rows.forEach((r, j) => [...r].forEach((ch, i) => {
        const x = x0 + i, y = y0 + j;
        if (ch === 's') px(c, x, y, shade(at(x, y), 0.62));
        else if (ch !== '.') px(c, x, y, { l: col.light, f: col.fill, d: col.dark, p: C.patina }[ch]);
      }));
    };
    vein(24, 3, { light: C.copperLight, fill: C.copper, dark: C.copperDark }, ['.lf...', 'lffs..', 'fpds.l', '.ss.fd', '....s.']);
    vein(15, 21, { light: C.goldLight, fill: C.gold, dark: C.goldDark }, ['.lf...', 'lffs..', 'fdds.l', '.ss.fd', '....s.']);

    // The pickaxe, with its shadow on the rock.
    const pick = S.bigPickaxe();
    snap();
    for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) {
      if (inner(x, y) && pick.data[y] && pick.data[y][x]) px(c, x, y, shade(at(x, y), 0.55));
    }
    draw(c, pick, -1, -1);
    draw(c, S.sparkle(C.goldLight, C.white, null), 17, 16);

    // Bevelled edge: lit along the top and left, in shadow along the bottom and right.
    frame(c, W, H, 3, C.ink, null);
    for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) {
      if (!inner(x, y)) continue;
      const tl = !inner(x - 1, y) || !inner(x, y - 1), br = !inner(x + 1, y) || !inner(x, y + 1);
      if (tl && !br) px(c, x, y, C.t6);
      else if (br && !tl) px(c, x, y, C.t0);
    }
    return sub;
  }

  /** Marks the page as finished once fonts are loaded (the renderer waits on this). */
  function ready() {
    document.fonts.ready.then(() => requestAnimationFrame(() => { document.body.dataset.ready = '1'; }));
  }

  function param(name, fallback) {
    const v = new URLSearchParams(location.search).get(name);
    return v === null ? fallback : v;
  }

  global.PX = {
    C, rng, canvas, px, rect, scaled, shade, dither, vGradient, glow, sprite, bevel, mask, draw, compose,
    outline, shaded, spriteCanvas, texture, textures, S, heights, tree, grain, ore, frame, icon, ready, param,
  };
})(window);
