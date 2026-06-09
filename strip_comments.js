const fs = require('fs');
const path = require('path');

const FRONTEND_SRC = String.raw`C:\Users\2484879\Downloads\Insurenext\InsureFrontend\InsureFrontend\InsureFrontend\insurenext360-frontend\src`;
const BACKEND_SRC = String.raw`C:\Users\2484879\Downloads\Insurenext\InsureBackend\InsureBackend\InsureNext360_FINAL_backend\InsureNext360_final`;

const JS_EXTS = new Set(['.js', '.jsx', '.ts', '.tsx', '.java']);
const CSS_EXTS = new Set(['.css']);
const PY_EXTS = new Set(['.py']);
const SKIP_DIRS = new Set(['node_modules', '__pycache__', '.git', '.metadata', '.settings', 'target']);

function stripJS(src) {
  const result = [];
  let i = 0;
  let inString = null;
  while (i < src.length) {
    if (inString) {
      if (src[i] === '\\') {
        result.push(src[i], src[i + 1] || '');
        i += 2;
        continue;
      }
      if (src.slice(i, i + inString.length) === inString) {
        result.push(inString);
        i += inString.length;
        inString = null;
        continue;
      }
      result.push(src[i++]);
      continue;
    }
    if (src[i] === '"' || src[i] === "'" || src[i] === '`') {
      inString = src[i];
      result.push(src[i++]);
      continue;
    }
    if (src.slice(i, i + 2) === '//') {
      while (i < src.length && src[i] !== '\n') i++;
      continue;
    }
    if (src.slice(i, i + 2) === '/*') {
      const end = src.indexOf('*/', i + 2);
      if (end === -1) break;
      i = end + 2;
      continue;
    }
    result.push(src[i++]);
  }
  return result.join('');
}

function stripCSS(src) {
  return src.replace(/\/\*[\s\S]*?\*\//g, '');
}

function stripPython(src) {
  const lines = src.split('\n');
  const result = [];
  let inMultiline = null;

  for (let lineIdx = 0; lineIdx < lines.length; lineIdx++) {
    let line = lines[lineIdx];
    const stripped = line.trimStart();

    if (inMultiline) {
      if (line.includes(inMultiline)) {
        inMultiline = null;
      }
      continue;
    }

    let skipLine = false;
    for (const q of ['"""', "'''"]) {
      if (stripped.startsWith(q)) {
        const rest = stripped.slice(q.length);
        if (rest.includes(q)) {
          line = '';
        } else {
          inMultiline = q;
          line = '';
        }
        skipLine = true;
        break;
      }
    }

    if (!skipLine) {
      if (stripped.startsWith('#')) {
        line = '';
      } else if (line.includes('#')) {
        line = removePyInlineComment(line);
      }
    }

    if (inMultiline) continue;
    result.push(line);
  }
  return result.join('\n');
}

function removePyInlineComment(line) {
  let inStr = null;
  let i = 0;
  while (i < line.length) {
    const c = line[i];
    if (inStr) {
      if (c === '\\') { i += 2; continue; }
      if (line.slice(i, i + inStr.length) === inStr) { i += inStr.length; inStr = null; continue; }
    } else {
      const triple = line.slice(i, i + 3);
      if (triple === '"""' || triple === "'''") { inStr = triple; i += 3; continue; }
      if (c === '"' || c === "'") { inStr = c; i += 1; continue; }
      if (c === '#') return line.slice(0, i).trimEnd();
    }
    i++;
  }
  return line;
}

function collapseBlankLines(text) {
  return text.replace(/\n\s*\n/g, '\n');
}

function processFile(filePath) {
  const ext = path.extname(filePath).toLowerCase();
  let src;
  try {
    src = fs.readFileSync(filePath, 'utf8');
  } catch (e) {
    console.error(`Cannot read: ${filePath}`);
    return;
  }
  const original = src;
  if (JS_EXTS.has(ext)) {
    src = stripJS(src);
  } else if (CSS_EXTS.has(ext)) {
    src = stripCSS(src);
  } else if (PY_EXTS.has(ext)) {
    src = stripPython(src);
  } else {
    return;
  }
  src = collapseBlankLines(src).trim() + '\n';
  if (src !== original) {
    fs.writeFileSync(filePath, src, 'utf8');
    console.log(`Cleaned: ${filePath}`);
  }
}

function processDir(root, exts) {
  if (!fs.existsSync(root)) {
    console.log(`Directory not found: ${root}`);
    return;
  }
  const entries = fs.readdirSync(root, { withFileTypes: true });
  for (const entry of entries) {
    if (SKIP_DIRS.has(entry.name)) continue;
    const full = path.join(root, entry.name);
    if (entry.isDirectory()) {
      processDir(full, exts);
    } else if (entry.isFile()) {
      const ext = path.extname(entry.name).toLowerCase();
      if (exts.has(ext)) processFile(full);
    }
  }
}

console.log('Processing frontend...');
processDir(FRONTEND_SRC, new Set([...JS_EXTS, ...CSS_EXTS]));

console.log('Processing backend...');
processDir(BACKEND_SRC, new Set([...PY_EXTS, ...JS_EXTS]));

console.log('Done.');
