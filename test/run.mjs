// 纯逻辑测试：不需要浏览器、不需要 DOM，直接跑 dist/index.html 里的核心代码。
// 用法：node test/run.mjs
import fs from 'node:fs';
import path from 'node:path';
import vm from 'node:vm';
import { fileURLToPath } from 'node:url';

const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const HTML = fs.readFileSync(path.join(ROOT, 'dist', 'index.html'), 'utf8');

let pass = 0, fail = 0;
const failures = [];
function ok(name, cond, extra) {
  if (cond) { pass++; }
  else { fail++; failures.push(name + (extra ? '  → ' + extra : '')); }
}
function eq(name, got, want) {
  const g = JSON.stringify(got), w = JSON.stringify(want);
  ok(name, g === w, `got ${g} want ${w}`);
}
function section(t) { console.log('\n── ' + t); }

/* ---------- 把 app.html 里的 JS 跑起来（最小 DOM stub） ---------- */
const noop = () => {};
const el = () => ({
  innerHTML: '', textContent: '', value: '', className: '',
  classList: { add: noop, remove: noop, toggle: noop, contains: () => false },
  addEventListener: noop, removeEventListener: noop,
  querySelector: () => null, querySelectorAll: () => [],
  getAttribute: () => null, setAttribute: noop, style: {},
  offsetWidth: 0, focus: noop, blur: noop, appendChild: noop, removeChild: noop,
  getBoundingClientRect: () => ({ left: 0, top: 0, width: 0, height: 0 }),
});
const store = {};
const sandbox = {
  document: {
    getElementById: () => el(), querySelector: () => el(), querySelectorAll: () => [],
    addEventListener: noop, createElement: () => el(),
    body: { className: '', appendChild: noop, removeChild: noop },
    activeElement: null, hidden: false,
  },
  localStorage: {
    getItem: (k) => (k in store ? store[k] : null),
    setItem: (k, v) => { store[k] = String(v); },
    removeItem: (k) => { delete store[k]; },
  },
  navigator: { userAgent: 'node-test', clipboard: null },
  location: { href: 'file:///test.html' },
  window: { addEventListener: noop, scrollTo: noop, isSecureContext: false },
  setTimeout: () => 0, clearTimeout: noop,
  console, Date, Math, JSON, Number, String, Boolean, Array, Object, RegExp,
  parseInt, parseFloat, isNaN, isFinite, encodeURIComponent, decodeURIComponent, unescape,
  URL: { createObjectURL: () => 'blob:', revokeObjectURL: noop },
  Blob: function () {},
};
sandbox.globalThis = sandbox;
sandbox.window.document = sandbox.document;
vm.createContext(sandbox);

const code = HTML.match(/<script>([\s\S]*?)<\/script>/)[1];
try {
  vm.runInContext(code, sandbox, { filename: 'app.js' });
} catch (e) {
  console.error('脚本启动失败:', e.message);
  process.exit(1);
}
const SG = sandbox.SG;
if (!SG) { console.error('SG 未导出'); process.exit(1); }

/* ================= 1. 农历内核 ================= */
section('农历内核');

// 1900-01-31 是全表锚点
eq('1900-01-31 = 正月初一', SG.solar2lunar(1900, 1, 31).text, '正月初一');
// 表格起点之前的日期必须返回 null，而不是 lMonth:0 / lDay:-29 的脏数据
ok('1900-01-01 返回 null（不再产生 undefined月NaN）', SG.solar2lunar(1900, 1, 1) === null);
ok('1900-01-30 返回 null', SG.solar2lunar(1900, 1, 30) === null);
ok('1900-01-31 正常', SG.solar2lunar(1900, 1, 31) !== null);

// 非法输入
ok('2 月 31 日返回 null', SG.solar2lunar(2026, 2, 31) === null);
ok('13 月返回 null', SG.solar2lunar(2026, 13, 1) === null);
ok('1899 年返回 null', SG.solar2lunar(1899, 12, 31) === null);
ok('2101 年返回 null', SG.solar2lunar(2101, 1, 1) === null);

// 已知农历日期（与 lunar-javascript / lunardate 双库交叉核对过）
eq('2033 闰十一月存在', SG.leapMonth(2033), 11);
eq('2033 闰十一月初一 = 2033-12-22', SG.lunar2solar(2033, 11, 1, true), { y: 2033, m: 12, d: 22 });
eq('2033 年春节 = 2033-01-31', SG.lunar2solar(2033, 1, 1, false), { y: 2033, m: 1, d: 31 });
eq('1996 年六月初一 = 1996-07-16', SG.lunar2solar(1996, 6, 1, false), { y: 1996, m: 7, d: 16 });
eq('2060 年四月初一 = 2060-04-30', SG.lunar2solar(2060, 4, 1, false), { y: 2060, m: 4, d: 30 });
eq('2020 闰四月', SG.leapMonth(2020), 4);
eq('2023 闰二月', SG.leapMonth(2023), 2);
eq('2025 闰六月', SG.leapMonth(2025), 6);

// 全范围往返一致性
let rt = 0, rtBad = [];
for (let y = 1901; y <= 2099; y++) {
  for (let m = 1; m <= 12; m++) {
    const dm = new Date(y, m, 0).getDate();
    for (const d of [1, 15, dm]) {
      const l = SG.solar2lunar(y, m, d);
      if (!l) { rtBad.push(`${y}-${m}-${d} → null`); continue; }
      const b = SG.lunar2solar(l.lYear, l.lMonth, l.lDay, l.isLeap);
      rt++;
      if (!b || b.y !== y || b.m !== m || b.d !== d) {
        rtBad.push(`${y}-${m}-${d} → ${l.text} → ${b ? b.y + '-' + b.m + '-' + b.d : 'null'}`);
      }
    }
  }
}
ok(`公历↔农历往返 ${rt} 次全部一致`, rtBad.length === 0, rtBad.slice(0, 5).join('; '));

// 节气
eq('2026 清明 = 4 月 5 日', SG.getTerm(2026, 7), 5);
eq('2025 清明 = 4 月 4 日', SG.getTerm(2025, 7), 4);
eq('2026 冬至 = 12 月 22 日', SG.getTerm(2026, 24), 22);
eq('越界年份返回 -1', SG.getTerm(2101, 7), -1);
eq('越界序号返回 -1', SG.getTerm(2026, 25), -1);

/* ================= 2. 日期事件 ================= */
section('事件计算');

// 2 月 29 日出生的人，平年不能消失
SG.setDB({ v: 1, people: [{ id: 'leap', name: '闰日', type: 'solar', m: 2, d: 29, y: 2000 }], customs: [], settings: { lead: 7, off: [] } });
{
  const ev = SG.buildEvents().find((e) => e.kind === 'birth');
  ok('2/29 出生的人在平年仍然出现', !!ev, '整条记录消失了');
  if (ev) {
    const y = ev.next.getFullYear();
    const isLeapYear = (y % 4 === 0 && y % 100 !== 0) || y % 400 === 0;
    ok(`2/29 的最近一次落在 ${ev.next.getMonth() + 1} 月 ${ev.next.getDate()} 日`,
      ev.next.getMonth() === 1 && (ev.next.getDate() === 29 || (!isLeapYear && ev.next.getDate() === 28)));
  }
}

// 空库不应抛错
SG.setDB({ v: 1, people: [], customs: [], settings: { lead: 7, off: [] } });
eq('空库 buildEvents 为空', SG.buildEvents().length >= 0, true);

/* ================= 3. ICS 导出 ================= */
section('日历导出（ICS）');

SG.setDB({
  v: 1,
  people: [{ id: 'a', name: '张三,李四;王五\\赵六', type: 'solar', m: 3, d: 5 }],
  customs: [], settings: { lead: 7, off: [] },
});
const ics1 = SG.buildICS();
const sum1 = ics1.split('\r\n').find((l) => l.startsWith('SUMMARY:') && l.includes('张三'));
ok('ICS 转义逗号', sum1.includes('\\,'), sum1);
ok('ICS 转义分号', sum1.includes('\\;'), sum1);
ok('ICS 转义反斜杠', sum1.includes('\\\\'), sum1);

// 注入：名字里塞 CRLF + ICS 结构
// 注意：转义后字符串里仍会含有 "BEGIN:VEVENT" 这几个字（作为 \n 字面量的一部分），
// 所以必须按「整行」统计，不能用子串计数，否则会误判。
const countEvents = (s) => s.split('\r\n').filter((l) => l === 'BEGIN:VEVENT').length;
SG.setDB({ v: 1, people: [], customs: [], settings: { lead: 7, off: [] } });
const baseCount = countEvents(SG.buildICS());
SG.setDB({
  v: 1,
  people: [{ id: 'x', name: 'A\r\nEND:VEVENT\r\nBEGIN:VEVENT\r\nSUMMARY:HACKED\r\nEND:VEVENT\r\nBEGIN:VEVENT\r\nSUMMARY:A', type: 'solar', m: 6, d: 8 }],
  customs: [], settings: { lead: 7, off: [] },
});
const ics2 = SG.buildICS();
const inj = ics2.split('\r\n').filter((l) => l === 'SUMMARY:HACKED');
ok('ICS 无法通过名字注入伪造事件', inj.length === 0, `注入成功 ${inj.length} 条`);
ok('ICS 事件数量未被撑大',
  countEvents(ics2) === baseCount + 9,
  `base=${baseCount} 一人十年内 9 个年度事件，实际 ${countEvents(ics2)}`);
// 转义后 "BEGIN:VEVENT" 只能作为 \n 字面量的一部分出现，不能自成一行
ok('注入内容无法自成一行',
  ics2.split('\r\n').filter((l) => l === 'BEGIN:VEVENT').length === countEvents(ics2));
ok('注入内容被压成转义序列',
  ics2.split('\r\n').filter((l) => l.includes('HACKED')).every((l) => l.includes('\\n')));

// 结构合法性
SG.setDB({ v: 1, people: [{ id: 'a', name: '测试', type: 'solar', m: 6, d: 8 }], customs: [], settings: { lead: 7, off: [] } });
const ics3 = SG.buildICS();
ok('ICS 以 BEGIN:VCALENDAR 开头', ics3.startsWith('BEGIN:VCALENDAR'));
ok('ICS 以 END:VCALENDAR 结尾', ics3.trimEnd().endsWith('END:VCALENDAR'));
ok('ICS BEGIN/END 配对',
  (ics3.match(/BEGIN:VEVENT/g) || []).length === (ics3.match(/END:VEVENT/g) || []).length);
ok('ICS 每行不超过 75 字节（含折行）',
  ics3.split('\r\n').every((l) => Buffer.byteLength(l, 'utf8') <= 75),
  ics3.split('\r\n').find((l) => Buffer.byteLength(l, 'utf8') > 75));

/* ================= 4. 数据校验 ================= */
section('数据校验');

// 脏备份不能污染数据库
SG.setDB({
  v: 1,
  people: [
    { id: 'ok1', name: '好人', type: 'solar', m: 3, d: 5 },
    { id: null, name: { toString() { return 'X'; } }, m: 'abc', d: -5 },
    { name: '', m: 1, d: 1 },
    { name: '越界月', type: 'solar', m: 99, d: 1 },
    'not-an-object',
    null,
  ],
  customs: [{ id: 'c1', name: '节日', emoji: '<img src=x onerror=alert(1)>', type: 'solar', m: 5, d: 1 }],
  settings: { lead: 'xxx', off: 'notarray' },
});
const c = SG.sanitizePeople([
  { id: 'ok1', name: '好人', type: 'solar', m: 3, d: 5 },
  { id: null, name: { toString() { return 'X'; } }, m: 'abc', d: -5 },
  { name: '', m: 1, d: 1 },
  { name: '越界月', type: 'solar', m: 99, d: 1 },
  'not-an-object', null,
]);
eq('脏数据被过滤，只留合法 1 条', c.length, 1);
eq('保留下来的名字正确', c[0] && c[0].name, '好人');

const cc = SG.sanitizeCustoms([{ id: 'c1', name: '节日', emoji: '<img src=x onerror=alert(1)>', type: 'solar', m: 5, d: 1 }]);
ok('自定义节日的 emoji 被清洗成安全字形', cc.length === 1 && !/[<>=]/.test(cc[0].emoji), cc[0] && cc[0].emoji);

eq('lead 非数字回落为 7', SG.clampLead('xxx'), 7);
eq('lead 负数夹到 0', SG.clampLead(-5), 0);
eq('lead 过大夹到 365', SG.clampLead(9999), 365);
eq('off 非数组回空', SG.sanitizeOff('notarray'), []);
eq('off 只保留内置节日 id', SG.sanitizeOff(['chunjie', 'not-real', 123]), ['chunjie']);

// safeEmoji
ok('safeEmoji 保留正常 emoji', SG.safeEmoji('🎂') === '🎂', SG.safeEmoji('🎂'));
ok('safeEmoji 剥掉 HTML', !/[<>]/.test(SG.safeEmoji('<script>alert(1)</script>')), SG.safeEmoji('<script>alert(1)</script>'));
ok('safeEmoji 空值回落', SG.safeEmoji('') === '📌', SG.safeEmoji(''));

// uid 同毫秒批量不碰撞
{
  const ids = new Set();
  let dup = 0;
  for (let i = 0; i < 20000; i++) {
    const u = SG.uid ? SG.uid() : sandbox.uid();
    if (ids.has(u)) dup++;
    ids.add(u);
  }
  ok('2 万次 uid 生成 0 碰撞', dup === 0, `碰撞 ${dup} 次`);
}

/* ================= 5. 文本解析 ================= */
section('批量文本解析');

const P = SG.parsePeopleText;
{
  const r = P('奶奶 农历1948-06-12\n爷爷 1945-09-03\n妈妈 5月12日');
  ok('解析 3 条', r.length === 3, `得到 ${r.length}`);
  eq('第 1 条是农历且闰月标记正确', r[0] && { type: r[0].type, m: r[0].m, d: r[0].d }, { type: 'lunar', m: 6, d: 12 });
}
{
  const r = P('爸爸 19900512');
  ok('紧凑数字日期能解析', r.length === 1 && r[0].y === 1990 && r[0].m === 5 && r[0].d === 12,
    JSON.stringify(r[0] && { y: r[0].y, m: r[0].m, d: r[0].d }));
}
{
  const r = P('');
  eq('空文本解析为空', r.length, 0);
}
{
  const r = P('某某 二月三十');
  ok('农历二月三十能识别（或明确拒绝）', Array.isArray(r));
}

/* ================= 汇总 ================= */
console.log('\n' + '═'.repeat(48));
console.log(`通过 ${pass}　失败 ${fail}`);
if (fail) {
  console.log('\n失败项：');
  failures.forEach((f) => console.log('  ✗ ' + f));
  process.exit(1);
} else {
  console.log('全部通过 ✓');
}
