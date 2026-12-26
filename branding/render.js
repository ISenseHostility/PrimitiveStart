#!/usr/bin/env node
/*
 * Renders every branding image from the HTML sources in ./src.
 *
 *   node render.js            render everything
 *   node render.js header     render only outputs whose path contains "header"
 *   node render.js sprites    render a preview sheet of every sprite to build/
 *
 * Needs Playwright with Chromium: npm install && npx playwright install chromium
 */
const path = require('path');
const fs = require('fs');
const { chromium } = require('playwright');

const ROOT = __dirname;
const REPO = path.resolve(ROOT, '..');

const headers = [
  ['about', 'About', 'bone'],
  ['features', 'Features', 'star'],
  ['first-day', 'Your first day', 'campfire'],
  ['tool-tiers', 'Tool tiers', 'pickaxe'],
  ['recipes', 'Recipes', 'table'],
  ['installation', 'Installation', 'arrow'],
  ['configuration', 'Configuration', 'gear'],
  ['compatibility', 'Compatibility', 'puzzle'],
  ['faq', 'FAQ', 'question'],
  ['building', 'Building from source', 'hammer'],
  ['support', 'Support', 'bubble'],
];

const badges = [
  ['curseforge', 'platform', { platform: 'curseforge' }],
  ['modrinth', 'platform', { platform: 'modrinth' }],
  ['github', 'platform', { platform: 'github' }],
  ['fabric', 'loader', { loader: 'fabric' }],
  ['forge', 'loader', { loader: 'forge' }],
  ['neoforge', 'loader', { loader: 'neoforge' }],
  ['requires-balm', 'requires', { name: 'Balm' }],
  ['requires-fabric-api', 'requires', { name: 'Fabric API' }],
  ['minecraft', 'minecraft', { versions: '1.20.1 · 1.21.1 · 26.x' }],
];

// Every item gets a 64 px icon for the tables on the mod pages, straight from its in-game texture.
const TEXTURES = path.join(REPO, 'common/src/main/resources/assets/primitivestart/textures');
const modelled = ['bone_shield']; // its texture is a sheet for a 3D model
const items = [
  ...fs.readdirSync(path.join(TEXTURES, 'item'))
    .filter((f) => f.endsWith('.png') && !f.startsWith('empty_slot') && !f.endsWith('_in_hand.png') && !modelled.includes(f.slice(0, -4)))
    .map((f) => [f.slice(0, -4), 'item/' + f.slice(0, -4)]),
  ['improvised_planks', 'block/improvised_planks'],
];

const jobs = [
  { page: 'icon.html', query: { scale: 16 }, out: 'icon.png' },
  { page: 'icon.html', query: { scale: 8 }, out: '../common/src/main/resources/primitivestart.png' },
  { page: 'logo.html', out: 'logo.png' },
  { page: 'banner.html', out: 'banner.png' },
  { page: 'first-day.html', out: 'first-day.png' },
  { page: 'tiers.html', out: 'tiers.png' },
  { page: 'footer.html', out: 'footer.png' },
  ...headers.map(([file, title, icon]) => ({ page: 'header.html', query: { title, icon }, out: `headers/${file}.png` })),
  ...badges.map(([file, kind, q]) => ({ page: 'badge.html', query: { kind, ...q }, out: `badges/${file}.png` })),
  ...items.map(([item, texture]) => ({ page: 'item.html', query: { texture }, out: `items/${item}.png` })),
  ...modelled.map((item) => ({ page: 'model.html', query: { model: 'item/' + item }, out: `items/${item}.png` })),
];

(async () => {
  const filter = process.argv[2];
  const todo = filter === 'sprites'
    ? [{ page: 'sprites.html', out: 'build/sprites.png' }]
    : jobs.filter((j) => !filter || j.out.includes(filter));
  // File access lets the pages read the mod's own textures from common/.
  const browser = await chromium.launch({ args: ['--allow-file-access-from-files'] });
  const page = await browser.newPage({ viewport: { width: 2000, height: 1200 }, deviceScaleFactor: 1 });
  let failed = false;
  page.on('pageerror', (e) => { failed = true; console.error('page error:', e.message); });
  page.on('console', (m) => { if (m.type() === 'error') { failed = true; console.error('console:', m.text()); } });
  for (const job of todo) {
    const url = new URL('file://' + path.join(ROOT, 'src', job.page));
    for (const [k, v] of Object.entries(job.query || {})) url.searchParams.set(k, v);
    await page.goto(url.href);
    await page.waitForSelector('body[data-ready="1"]', { timeout: 15000 });
    const out = path.resolve(ROOT, job.out);
    fs.mkdirSync(path.dirname(out), { recursive: true });
    await page.locator('#art').screenshot({ path: out, omitBackground: true });
    console.log('rendered', path.relative(REPO, out));
  }
  await browser.close();
  if (failed) process.exit(1);
})().catch((e) => {
  console.error(e);
  process.exit(1);
});
