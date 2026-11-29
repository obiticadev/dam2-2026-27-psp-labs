#!/usr/bin/env python3
"""Convierte practicas/UT02/00_Chuleta/Chuleta-concurrencia.md en PDF A4 (Chromium sin interfaz)."""
import re, subprocess, tempfile
from pathlib import Path
import markdown
from html import escape
from pygments.lexers import JavaLexer
from pygments.token import Comment, Keyword, Name, String, Number

CONTROL = {'if', 'else', 'while', 'for', 'do', 'return', 'break', 'continue', 'try', 'catch', 'finally', 'throw', 'switch', 'case'}

def clase(tok, v, sig):
    """Color VS Code Dark+ de un token Java (sig = siguiente token no blanco)."""
    if tok in Comment: return 'c'
    if tok in String: return 's'
    if tok in Number: return 'n'
    if tok in Keyword: return 'kc' if v in CONTROL else 'k'
    if tok in Name.Decorator: return 'f'
    if tok in Name:
        if sig == '(': return 'f'                       # método / llamada
        if v.isupper() and len(v) > 1: return 'cte'     # CONSTANTE
        if v[:1].isupper(): return 't'                  # Clase / tipo
        return 'v'                                      # variable / campo
    return ''

def resaltar(code):
    toks = [t for t in JavaLexer().get_tokens(code)]
    out = []
    for i, (tok, v) in enumerate(toks):
        sig = next((w for _, w in toks[i + 1:] if w.strip()), '')
        c = clase(tok, v, sig)
        out.append(f'<span class="{c}">{escape(v)}</span>' if c else escape(v))
    return '<pre class="code"><code>' + ''.join(out).rstrip('\n') + '</code></pre>'

FENCE = re.compile(r'^```java\n(.*?)^```', re.S | re.M)

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / 'practicas/UT02/00_Chuleta/Chuleta-concurrencia.md'
OUT = SRC.with_suffix('.pdf')

CSS = """
@page { size: A4; margin: 13mm 13mm 14mm 13mm; }
body { font-family: 'Inter','DejaVu Sans','Liberation Sans',sans-serif; font-size: 9.6pt; line-height: 1.38; color: #1d2330; }
h1 { font-size: 19pt; color: #123a6b; border-bottom: 3px solid #123a6b; padding-bottom: 4px; margin: 0 0 8px; }
h2 { font-size: 13.5pt; color: #fff; background: #123a6b; padding: 4px 8px; border-radius: 4px; margin: 16px 0 8px; break-after: avoid; }
h3 { font-size: 11pt; color: #123a6b; margin: 12px 0 4px; break-after: avoid; }
p { margin: 4px 0 6px; }
code { font-family: 'JetBrains Mono','DejaVu Sans Mono',monospace; font-size: 8.4pt; background: #eef2f8; padding: 0 3px; border-radius: 3px; }
pre { background: #f5f7fb; border: 1px solid #d5dcea; border-left: 4px solid #2f6fb8; border-radius: 4px; padding: 6px 8px; break-inside: avoid; margin: 6px 0 8px; white-space: pre-wrap; }
pre code { background: none; padding: 0; font-size: 8.1pt; line-height: 1.32; }
table { border-collapse: collapse; width: 100%; margin: 6px 0 10px; font-size: 8.5pt; break-inside: auto; }
tr { break-inside: avoid; }
th { background: #dfe8f5; color: #123a6b; text-align: left; }
th, td { border: 1px solid #c8d2e3; padding: 3px 5px; vertical-align: top; }
tr:nth-child(even) td { background: #f8fafd; }
blockquote { margin: 8px 0; padding: 6px 10px; background: #fff6e0; border-left: 4px solid #e0a100; border-radius: 4px; break-inside: avoid; }
blockquote p { margin: 2px 0; }
h2 { break-before: page; }
h2[id="1-lock"] { break-before: auto; }
h3 + table, h3 + p + table { break-inside: avoid; }
pre.code { background: #1e1e1e; color: #d4d4d4; border: none; border-left: 4px solid #007acc; -webkit-print-color-adjust: exact; print-color-adjust: exact; }
pre.code code { color: #d4d4d4; font-size: 8.6pt; line-height: 1.4; }
.c { color: #6a9955; font-style: italic; } .s { color: #ce9178; } .n { color: #b5cea8; }
.k { color: #569cd6; } .kc { color: #c586c0; } .f { color: #dcdcaa; }
.t { color: #4ec9b0; } .v { color: #9cdcfe; } .cte { color: #4fc1ff; }
blockquote, h2, th { -webkit-print-color-adjust: exact; print-color-adjust: exact; }
.extra { break-inside: avoid; border: 1px dashed #aaa; border-radius: 4px; padding: 0 8px 4px; }
.extra, .extra h3, .extra p, .extra em { color: #999 !important; }
.extra pre.code { background: #f0f0f0; border-left-color: #bbb; }
.extra pre.code code, .extra pre.code span { color: #8a8a8a !important; font-style: normal; }
hr { border: none; border-top: 1px solid #c8d2e3; margin: 10px 0; }
ul, ol { margin: 4px 0 6px 18px; padding: 0; }
li { margin: 1px 0; }
"""

def main():
    bloques = []
    def guardar(m):
        bloques.append(resaltar(m.group(1)))
        return f'\n\nBLOQUECODIGO{len(bloques) - 1}\n\n'
    md = FENCE.sub(guardar, SRC.read_text(encoding='utf-8'))
    html = markdown.markdown(md, extensions=['tables', 'fenced_code', 'toc'])
    for i, b in enumerate(bloques):
        html = html.replace(f'<p>BLOQUECODIGO{i}</p>', b)
    # gris para secciones marcadas FUERA DE EXAMEN: desde su h3 hasta el siguiente h2/h3/hr/blockquote
    html = re.sub(r'(<h3[^>]*>[^<]*FUERA DE EXAMEN.*?)(?=<h[23]|<hr|<blockquote)',
                  r'<div class="extra">\1</div>', html, flags=re.S)
    assert 'BLOQUECODIGO' not in html, 'bloque de código sin sustituir'

    page = f'<!doctype html><html lang="es"><head><meta charset="utf-8"><title>Chuleta UT02</title><style>{CSS}</style></head><body>{html}</body></html>'
    with tempfile.TemporaryDirectory(prefix='chuleta-') as tmp:
        h = Path(tmp) / 'chuleta.html'
        h.write_text(page, encoding='utf-8')
        subprocess.run(['chromium', '--headless', '--disable-gpu', '--no-pdf-header-footer',
                        f'--user-data-dir={tmp}/perfil', f'--print-to-pdf={OUT}', h.as_uri()],
                       check=True, capture_output=True, timeout=120)
    assert OUT.exists() and OUT.stat().st_size > 10_000, 'PDF no generado'
    print(OUT)

if __name__ == '__main__':
    main()
