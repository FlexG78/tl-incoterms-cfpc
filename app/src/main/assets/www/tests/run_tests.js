const assert = require('assert');
const fs = require('fs');
const path = require('path');

const proj = path.resolve(__dirname, '..');
require(path.join(proj, 'js/security.js'));
require(path.join(proj, 'js/incoterms-meta.js'));

const sec = globalThis.TLSecurity;
let passed = 0;
function test(name, fn) {
  try {
    fn();
    passed++;
    console.log(`PASS  ${name}`);
  } catch (e) {
    console.error(`FAIL  ${name}: ${e.message}`);
    process.exitCode = 1;
  }
}

test('escHtml neutralizes <script> and quotes', () => {
  const out = sec.escHtml(`<script>alert("x")</script>'&`);
  assert.strictEqual(out, '&lt;script&gt;alert(&quot;x&quot;)&lt;/script&gt;&#39;&amp;');
});

test('safeUrl blocks javascript: and data: URIs', () => {
  assert.strictEqual(sec.safeUrl('javascript:alert(1)', '#'), '#');
  assert.strictEqual(sec.safeUrl('data:text/html,<script>x</script>', '#'), '#');
  assert.strictEqual(sec.safeUrl('https://fr.wikipedia.org/wiki/FOB'), 'https://fr.wikipedia.org/wiki/FOB');
});

test('safeStripHtml strips HTML tags cleanly', () => {
  assert.strictEqual(sec.safeStripHtml('<b>Bonjour</b> <img src=x onerror=alert(1)>'), 'Bonjour ');
});

test('safeJsonParse handles corrupted JSON gracefully', () => {
  assert.deepStrictEqual(sec.safeJsonParse('{broken', { ok: false }), { ok: false });
  assert.deepStrictEqual(sec.safeJsonParse('{"a":1}', {}), { a: 1 });
});

test('validatePlanningData rejects invalid schemas', () => {
  assert.strictEqual(sec.validatePlanningData(null), null);
  assert.strictEqual(sec.validatePlanningData({ days: [] }), null);
  assert.strictEqual(sec.validatePlanningData({ days: {} }), null);
  assert.strictEqual(sec.validatePlanningData({ days: { Lundi: 'bad' } }), null);
});

test('validatePlanningData accepts real planning.json and trims oversized strings', () => {
  const realPlan = JSON.parse(fs.readFileSync(path.join(proj, 'planning.json'), 'utf8'));
  const validated = sec.validatePlanningData(realPlan);
  assert.ok(validated);
  assert.strictEqual(validated.room, 'A03');
  assert.strictEqual(validated.days.Lundi.length, 4);
  const trimmed = sec.validatePlanningData({
    days: { Lundi: [{ start: '08:00', end: '10:00', subject: 'X'.repeat(250), teacher: 'Prof' }] }
  });
  assert.strictEqual(trimmed.days.Lundi[0].subject.length, 120);
});

test('ICC Incoterms 2020 metadata loaded', () => {
  assert.strictEqual(globalThis.TL_VERSION, '19.0.0');
  assert.ok(globalThis.TL_ICC_NOTES.nuances.FCA.includes('Deux lieux'));
  assert.ok(globalThis.TL_ICC_NOTES.nuances.CIP.includes('Clause (A)'));
  assert.ok(globalThis.TL_ICC_NOTES.nuances.DPU.includes('DAT 2010'));
});

test('manifest.json and sw.js CORE_ASSETS all exist on disk', () => {
  const m = JSON.parse(fs.readFileSync(path.join(proj, 'manifest.json'), 'utf8'));
  assert.ok(m.name && m.start_url);
  const sw = fs.readFileSync(path.join(proj, 'sw.js'), 'utf8');
  const match = sw.match(/const CORE_ASSETS\s*=\s*\[([\s\S]*?)\];/);
  assert.ok(match, 'CORE_ASSETS not found in sw.js');
  const assets = [...match[1].matchAll(/'([^']+)'/g)].map(x => x[1]).filter(x => x !== './');
  for (const a of assets) {
    assert.ok(fs.existsSync(path.join(proj, a.replace(/^\.\//, ''))), `Missing asset: ${a}`);
  }
});

console.log(`\nTotal unit tests passed: ${passed}/8`);
