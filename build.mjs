// 把 src/app.html 里的占位符替换成农历数据，输出 dist/index.html
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const ROOT = path.dirname(fileURLToPath(import.meta.url));
const SRC = path.join(ROOT, 'src', 'app.html');
const OUT = path.join(ROOT, 'dist', 'index.html');

function loadArray(file) {
  const txt = fs.readFileSync(path.join(ROOT, 'src', file), 'utf8')
    .replace(/export\s+default/, 'return');
  const val = new Function(txt)();
  if (!Array.isArray(val)) throw new Error('not an array: ' + file);
  const body = val.map(v => typeof v === 'string'
    ? "'" + v + "'"
    : '0x' + Number(v).toString(16).padStart(5, '0')).join(',\n  ');
  return { body, count: val.length };
}

const lunar = loadArray('lunarInfo.js');
const terms = loadArray('lTermInfo.js');
if (lunar.count !== 201) throw new Error('lunarInfo count ' + lunar.count);
if (terms.count !== 201) throw new Error('lTermInfo count ' + terms.count);

let html = fs.readFileSync(SRC, 'utf8');
if (!html.includes('/*__LUNAR_INFO__*/') || !html.includes('/*__LTERM__*/')) {
  throw new Error('占位符没了，检查 src/app.html');
}
html = html.replace('/*__LUNAR_INFO__*/', '\n  ' + lunar.body + '\n')
           .replace('/*__LTERM__*/', '\n  ' + terms.body + '\n');

fs.mkdirSync(path.dirname(OUT), { recursive: true });
fs.writeFileSync(OUT, html, 'utf8');
console.log('built ' + OUT + ' (' + html.length + ' chars)');
