// 把 src/app.html 里的占位符替换成农历/节气数据，输出 dist/index.html
//
// 旧版用 new Function(txt) 直接跑数据文件，再用 "'" + v + "'" 拼字符串注入。
// 数据文件里一旦出现引号或反斜杠，注入的 JS 就会被破坏（好在当前两张表都不含引号，
// 但这是运气，不是设计）。现在改成：只接受纯数字/十六进制字符串字面量，逐条严格校验，
// 并且用 JSON.stringify 做转义，数据里出现什么都注入不出坏代码。
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { execSync } from 'node:child_process';

const ROOT = path.dirname(fileURLToPath(import.meta.url));
const SRC = path.join(ROOT, 'src', 'app.html');
const OUT = path.join(ROOT, 'dist', 'index.html');
const EXPECT = { lunar: 201, term: 201 };

const RANGE_START = 1900;
const RANGE_END = 2100;

/** 把数据文件里的字面量抽出来：整数、0x 十六进制串、或纯十六进制字符串。 */
function parseLiterals(file) {
  const raw = fs.readFileSync(path.join(ROOT, 'src', file), 'utf8');
  const body = raw
    .replace(/\/\*[\s\S]*?\*\//g, ' ')   // 块注释
    .replace(/\/\/[^\n]*/g, ' ')         // 行注释
    .replace(/export\s+default\s*/, ' ')
    .replace(/^\s*\[/, ' ')              // 去掉数组开头
    .replace(/\]\s*;?\s*$/, ' ');        // 去掉数组结尾
  const out = [];
  for (const tok of body.split(',')) {
    const t = tok.trim().replace(/;$/, '').trim();
    if (!t) continue;
    let m;
    if ((m = /^'([0-9a-fA-F]+)'$/.exec(t)) || (m = /^"([0-9a-fA-F]+)"$/.exec(t))) {
      // 纯十六进制字符串（节气表这种 30 字符的编码，超出 Number 精度，必须按串保留）
      out.push(m[1]);
    } else if ((m = /^(0x[0-9a-fA-F]+|\d+)$/.exec(t))) {
      out.push(Number(m[0]));
    } else {
      throw new Error(`${file}: 不认识的条目 ${JSON.stringify(t.slice(0, 40))}`);
    }
  }
  return out;
}

function loadArray(file, { numeric, expectCount } = {}) {
  const vals = parseLiterals(file);
  if (expectCount && vals.length !== expectCount) {
    throw new Error(`${file}: 条目数 ${vals.length}，应为 ${expectCount}`);
  }
  vals.forEach((v, i) => {
    if (numeric && (typeof v !== 'number' || !Number.isInteger(v) || v < 0)) {
      throw new Error(`${file}: 第 ${i} 项非法 (${v})`);
    }
    if (!numeric && (typeof v !== 'string' || !/^[0-9a-fA-F]+$/.test(v))) {
      throw new Error(`${file}: 第 ${i} 项不是合法十六进制串 (${v})`);
    }
  });

  // 统一用 JSON.stringify 转义，数据里出现引号/反斜杠也注入不出坏代码
  const body = numeric
    ? vals.map((v) => '0x' + v.toString(16).padStart(5, '0')).join(',\n  ')
    : vals.map((v) => JSON.stringify(v)).join(',\n  ');
  return { body, count: vals.length };
}

/** 农历表结构合理性自检：每年闰月 0..12，且含 1900 基准年。 */
function checkLunar(vals) {
  if (vals.length !== EXPECT.lunar) throw new Error('lunarInfo 长度 ' + vals.length);
  vals.forEach((v, i) => {
    const leap = v & 0xf;
    if (leap < 0 || leap > 12) throw new Error(`lunarInfo ${RANGE_START + i}: 闰月 ${leap} 非法`);
  });
  // 1900 年正月初一 = 1900-01-31，这是全表的锚点
  if ((vals[0] & 0xf) !== 8) throw new Error('lunarInfo 1900 年闰月异常，基准锚点校验失败');
  return true;
}

const lunarVals = parseLiterals('lunarInfo.js');
checkLunar(lunarVals);
const lunar = loadArray('lunarInfo.js', { numeric: true, expectCount: EXPECT.lunar });
const terms = loadArray('lTermInfo.js', { expectCount: EXPECT.term });

if (terms.count !== EXPECT.term) throw new Error('lTermInfo count ' + terms.count);

let html = fs.readFileSync(SRC, 'utf8');
for (const ph of ['/*__LUNAR_INFO__*/', '/*__LTERM__*/', '__APP_VERSION__']) {
  if (!html.includes(ph)) throw new Error(`占位符 ${ph} 没了，检查 src/app.html`);
}

/* 版本号：优先最近的 git tag（v2.8 → 2.8），退回到 package.json，再退回 0.0.0 */
function detectVersion() {
  try {
    const tag = execSync('git describe --tags --abbrev=0', {
      cwd: ROOT, stdio: ['ignore', 'pipe', 'ignore'],
    }).toString().trim();
    if (tag) return tag.replace(/^v/i, '');
  } catch { /* 不在 git 仓库里 */ }
  try {
    const pkg = JSON.parse(fs.readFileSync(path.join(ROOT, 'package.json'), 'utf8'));
    if (pkg.version) return pkg.version;
  } catch { /* 没有 package.json */ }
  return '0.0.0';
}

const VERSION = detectVersion();

html = html
  .replace('/*__LUNAR_INFO__*/', '\n  ' + lunar.body + '\n')
  .replace('/*__LTERM__*/', '\n  ' + terms.body + '\n')
  .replace('__APP_VERSION__', VERSION.replace(/['"\\\r\n]/g, ''));

fs.mkdirSync(path.dirname(OUT), { recursive: true });
fs.writeFileSync(OUT, html, 'utf8');
console.log(`built ${path.relative(ROOT, OUT)} (${html.length} chars, lunar ${lunar.count}, term ${terms.count})`);
