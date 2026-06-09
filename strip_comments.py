import os
import re
import sys

FRONTEND_SRC = r"C:\Users\2484879\Downloads\Insurenext\InsureFrontend\InsureFrontend\InsureFrontend\insurenext360-frontend\src"
BACKEND_SRC = r"C:\Users\2484879\Downloads\Insurenext\InsureBackend\InsureBackend\InsureNext360_FINAL_backend\InsureNext360_final"

JS_EXTS = {'.js', '.jsx', '.ts', '.tsx'}
PY_EXTS = {'.py'}
CSS_EXTS = {'.css'}

def strip_js(src):
    result = []
    i = 0
    in_string = None
    while i < len(src):
        # Handle template literals, strings
        if in_string:
            if src[i] == '\\':
                result.append(src[i])
                result.append(src[i+1] if i+1 < len(src) else '')
                i += 2
                continue
            if src[i:i+len(in_string)] == in_string:
                result.append(in_string)
                i += len(in_string)
                in_string = None
                continue
            result.append(src[i])
            i += 1
            continue
        # Start of string
        if src[i] in ('"', "'", '`'):
            in_string = src[i]
            result.append(src[i])
            i += 1
            continue
        # Line comment
        if src[i:i+2] == '//':
            # Skip to end of line
            while i < len(src) and src[i] != '\n':
                i += 1
            continue
        # Block comment
        if src[i:i+2] == '/*':
            end = src.find('*/', i+2)
            if end == -1:
                break
            i = end + 2
            continue
        result.append(src[i])
        i += 1
    return ''.join(result)

def strip_css(src):
    result = re.sub(r'/\*.*?\*/', '', src, flags=re.DOTALL)
    return result

def strip_python(src):
    lines = src.split('\n')
    result = []
    in_multiline = None
    for line in lines:
        stripped = line.lstrip()
        # Handle multiline strings (docstrings)
        if in_multiline:
            if in_multiline in line:
                in_multiline = None
            continue
        # Check for start of triple-quoted string used as docstring
        for q in ('"""', "'''"):
            if stripped.startswith(q):
                # Check if it ends on same line
                rest = stripped[len(q):]
                if q in rest:
                    # Single line docstring - skip
                    line = ''
                    break
                else:
                    in_multiline = q
                    line = ''
                    break
        else:
            # Remove inline # comments (but not shebang on line 1)
            if stripped.startswith('#') and result:
                line = ''
            elif '#' in line:
                # Remove comment part, careful about strings
                new_line = remove_py_inline_comment(line)
                line = new_line
        if in_multiline:
            continue
        result.append(line)
    return '\n'.join(result)

def remove_py_inline_comment(line):
    in_str = None
    i = 0
    while i < len(line):
        c = line[i]
        if in_str:
            if c == '\\':
                i += 2
                continue
            if line[i:i+len(in_str)] == in_str:
                i += len(in_str)
                in_str = None
                continue
        else:
            if line[i:i+3] in ('"""', "'''"):
                in_str = line[i:i+3]
                i += 3
                continue
            if c in ('"', "'"):
                in_str = c
                i += 1
                continue
            if c == '#':
                return line[:i].rstrip()
        i += 1
    return line

def collapse_blank_lines(text, max_blank=1):
    # Collapse consecutive blank lines to at most max_blank
    pattern = r'\n(' + r'\n' * max_blank + r')\n+'
    return re.sub(r'\n{3,}', '\n\n', text)

def process_file(path):
    ext = os.path.splitext(path)[1].lower()
    with open(path, 'r', encoding='utf-8', errors='replace') as f:
        src = f.read()
    original = src
    if ext in JS_EXTS:
        src = strip_js(src)
    elif ext in CSS_EXTS:
        src = strip_css(src)
    elif ext in PY_EXTS:
        src = strip_python(src)
    else:
        return
    src = collapse_blank_lines(src)
    src = src.strip() + '\n'
    if src != original:
        with open(path, 'w', encoding='utf-8') as f:
            f.write(src)
        print(f"Cleaned: {path}")

def process_dir(root, exts):
    for dirpath, dirnames, filenames in os.walk(root):
        # Skip node_modules, __pycache__
        dirnames[:] = [d for d in dirnames if d not in ('node_modules', '__pycache__', '.git')]
        for fname in filenames:
            ext = os.path.splitext(fname)[1].lower()
            if ext in exts:
                process_file(os.path.join(dirpath, fname))

print("Processing frontend...")
process_dir(FRONTEND_SRC, JS_EXTS | CSS_EXTS)

print("Processing backend...")
process_dir(BACKEND_SRC, PY_EXTS | JS_EXTS)

print("Done.")
