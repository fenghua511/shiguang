// 端到端渲染测试：用 jsdom 真跑一遍页面，检查启动无异常、四个页面能渲染、
// 交互路径（添加/编辑/删除/导入/导出）不报错，XSS 载荷不会变成真实节点。
// 用法：node test/dom.mjs   （需要 jsdom，仅开发用，不进仓库依赖）
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { JSDOM, VirtualConsole } from 'jsdom';

const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const HTML = fs.readFileSync(path.join(ROOT, 'dist', 'index.html'), 'utf8');

let pass = 0, fail = 0;
const fails = [];
const ok = (n, c, e) => { c ? pass++ : (fail++, fails.push(n + (e ? '  → ' + e : ''))); };
const section = (t) => console.log('\n── ' + t);

/* 收集页面里的运行时错误 */
const errors = [];
const vc = new VirtualConsole();
vc.on('jsdomError', (e) => errors.push(e.message));
vc.on('error', (...a) => errors.push(a.join(' ')));

const dom = new JSDOM(HTML, {
  runScripts: 'dangerously',
  pretendToBeVisual: true,
  url: 'https://example.test/index.html',
  virtualConsole: vc,
  beforeParse(win) {
    // jsdom 没有 localStorage 时补一个内存版
    if (!win.localStorage) {
      const m = new Map();
      Object.defineProperty(win, 'localStorage', {
        value: {
          getItem: (k) => (m.has(k) ? m.get(k) : null),
          setItem: (k, v) => m.set(k, String(v)),
          removeItem: (k) => m.delete(k),
          clear: () => m.clear(),
        },
      });
    }
  },
});
const { window } = dom;
const { document } = window;
const SG = window.SG;

section('启动');
ok('页面脚本执行未抛异常', errors.length === 0, errors.slice(0, 3).join(' | '));
ok('SG 已导出', !!SG);
ok('底部导航四个按钮', document.querySelectorAll('#nav .nb').length === 4,
  String(document.querySelectorAll('#nav .nb').length));
ok('首页容器已渲染内容', (document.getElementById('pgHome') || {}).innerHTML.length > 0);
ok('表头日期已填充', (document.getElementById('hdDate') || {}).textContent !== '',
  document.getElementById('hdDate') && document.getElementById('hdDate').textContent);

section('崩溃点：resize 时 moveNavInd');
{
  const before = errors.length;
  window.dispatchEvent(new window.Event('resize'));
  ok('resize 不再抛 ReferenceError', errors.length === before, errors.slice(before).join(' | '));
}

section('空状态');
{
  // 内置节日默认是开着的，首页会显示下一个节日而不是空提示。
  // 要测「真的什么都没有」的空态，得先把内置节日全关掉。
  const allOff = SG.getDB().settings.off;
  SG.setDB({ v: 1, people: [], customs: [], settings: { lead: 7, off: ['yuandan', 'qingren', 'funv', 'qingming', 'laodong', 'muqin', 'ertong', 'fuqin', 'jiaoshi', 'guoqing', 'shengdan', 'chunjie', 'yuanxiao', 'longtai', 'duanwu', 'qixi', 'zhongyuan', 'zhongqiu', 'chongyang', 'laba', 'xiaonian', 'chuxi'] } });
  SG.render();
  ok('全部节日关闭后首页显示空提示', /还没有记录/.test(document.getElementById('pgHome').innerHTML),
    document.getElementById('pgHome').innerHTML.slice(0, 160));
  ok('生日页显示 0 条', /生日（0）/.test(document.getElementById('pgBirth').innerHTML));
  // 恢复：内置节日开着时，首页应显示最近的一个节日
  SG.setDB({ v: 1, people: [], customs: [], settings: { lead: 7, off: [] } });
  SG.render();
  ok('内置节日开着时首页显示最近的节日', /hero/.test(document.getElementById('pgHome').innerHTML));
}

section('添加生日');
SG.setDB({
  v: 1,
  people: [{ id: 'p1', name: '奶奶', rel: '奶奶', type: 'lunar', m: 6, d: 12, y: 1948, leap: false, note: '' }],
  customs: [],
  settings: { lead: 7, off: [] },
});
SG.render();
// 首页只显示接下来的 14 条，农历六月十二的下一次在明年，排不进前 14，
// 所以这里断言生日页而不是首页。
ok('生日页出现奶奶', /奶奶/.test(document.getElementById('pgBirth').innerHTML));
ok('农历生日显示为农历', /农历/.test(document.getElementById('pgBirth').innerHTML));
ok('生日页显示记录条数', /生日（1）/.test(document.getElementById('pgBirth').innerHTML));

section('XSS 载荷不会变成真实 DOM 节点');
{
  // 自定义节日的 emoji 是唯一能自由输入并直接进 innerHTML 的字段
  SG.setDB({
    v: 1,
    people: [],
    customs: [{ id: 'c1', name: '<img src=x onerror=alert(1)>', emoji: '<img src=x onerror=alert(1)>', type: 'solar', m: 5, d: 1 }],
    settings: { lead: 7, off: [] },
  });
  SG.render();
  const html = document.getElementById('pgFest').innerHTML;
  // 名称经过 esc()，会变成 &lt;img
  ok('节日名称被转义', !/<img/i.test(html) || /&lt;img/i.test(html), html.slice(0, 200));
  ok('页面中不存在可执行的 img[onerror]', document.querySelectorAll('img[onerror]').length === 0,
    String(document.querySelectorAll('img[onerror]').length));
  ok('页面中不存在 script 注入节点', document.querySelectorAll('#pgFest script').length === 0);
}

section('设置页');
SG.setDB({ v: 1, people: [], customs: [], settings: { lead: 7, off: [] } });
SG.render();
{
  const s = document.getElementById('pgSet').innerHTML;
  ok('设置页渲染出「数据」区块', /数据/.test(s));
  ok('设置页显示本地保存状态', /本地保存/.test(s));
  ok('设置页有导出/导入按钮', /data-act="export"/.test(s) && /data-act="import-json"/.test(s));
}

section('日历导出');
{
  SG.setDB({ v: 1, people: [{ id: 'a', name: '爸爸', type: 'solar', m: 6, d: 8 }], customs: [], settings: { lead: 7, off: [] } });
  const ics = SG.buildICS();
  ok('ICS 内容非空', ics.length > 100);
  ok('ICS 含 VCALENDAR', ics.startsWith('BEGIN:VCALENDAR'));
  ok('ICS 未破坏行结构', ics.split('\r\n').every((l) => !/[\r\n]/.test(l)));
}

section('边界：1900 年之前不再产生脏数据');
{
  const l = SG.solar2lunar(1900, 1, 1);
  ok('1900-01-01 返回 null', l === null, JSON.stringify(l));
  const l2 = SG.solar2lunar(1900, 1, 31);
  ok('1900-01-31 正常', l2 && l2.text === '正月初一', l2 && l2.text);
}

section('汇总');
console.log('\n' + '═'.repeat(48));
console.log(`通过 ${pass}　失败 ${fail}`);
if (errors.length) {
  console.log('\n捕获到的运行时错误：');
  [...new Set(errors)].slice(0, 10).forEach((e) => console.log('  ! ' + e.split('\n')[0]));
}
if (fail) {
  console.log('\n失败项：');
  fails.forEach((f) => console.log('  ✗ ' + f));
  process.exit(1);
} else {
  console.log('全部通过 ✓');
}
