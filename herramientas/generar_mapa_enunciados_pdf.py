#!/usr/bin/env python3
"""Genera la guía visual A4 apaisada con Chromium; no modifica el chuletario."""
from html import escape
from pathlib import Path
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'practicas/UT02/00_Chuleta/Mapa-rapido-de-enunciados.pdf'


def text(x, y, value, size=12, color='#243449', weight='normal'):
    return (f'<text x="{x}" y="{y}" font-size="{size}" fill="{color}" '
            f'font-weight="{weight}">{escape(value)}</text>')


def arrow(x1, y1, x2, y2, color='#52708a'):
    return (f'<path d="M{x1},{y1} L{x2},{y2}" stroke="{color}" '
            'stroke-width="1.25" fill="none" marker-end="url(#a)"/>')


def node(x, y, title, kind, branches, blank=False):
    """Solo el nombre se encuadra. Tipo y multiplicidad son anotaciones externas."""
    s = text(x, y - 13, kind, 10, '#41627b', 'bold')
    s += f'<rect x="{x}" y="{y}" width="145" height="31" rx="2" fill="white" stroke="#173c59" stroke-width="1.5"/>'
    s += text(x + 9, y + 21, title, 13, '#173c59', 'bold')
    for i, line in enumerate(branches):
        yy = y + i * 23 + 9
        s += arrow(x + 145, y + 15.5, x + 166, yy)
        if blank:
            label = line + ': '
            s += text(x + 173, yy + 4, label, 10.5, '#53677a')
            s += f'<path d="M{x + 173 + len(label) * 5.3},{yy + 7} H{x + 365}" stroke="#a9b8c5" stroke-dasharray="2 3"/>'
        else:
            s += text(x + 173, yy + 4, line, 10.5)
    return s


def page(n, title, sub, body):
    return f'''<section><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 842 595">
    <defs><marker id="a" markerWidth="6" markerHeight="6" refX="5" refY="3" orient="auto"><path d="M0,0 L6,3 L0,6" fill="none" stroke="#52708a"/></marker></defs>
    <rect width="842" height="595" fill="white"/>
    {text(32, 29, 'PSP / UT02     ·     DEL ENUNCIADO AL ESQUEMA', 10, '#41627b', 'bold')}
    {text(32, 60, title, 25, '#173c59', 'bold')}
    {text(32, 82, sub, 11)}
    <path d="M32,98 H810" stroke="#b8c8d4"/>
    {body}
    <path d="M32,563 H810" stroke="#b8c8d4"/>
    {text(32, 581, 'Mapa rápido · No es UML: es una ayuda para decidir y recordar.', 9, '#53677a')}
    {text(735, 581, f'{n} / 4', 10, '#53677a')}
    </svg></section>'''


def build():
    b = text(32, 125, '01  TU NOTACIÓN: TÍTULO EN CAJA, DATOS FUERA', 12, '#173c59', 'bold')
    b += node(32, 161, 'Herrero', 'H · 2 hilos / 2 objetos', [
        'USA: ciclo, guardia, herrería', 'HASTA: guardia despierto',
        'SI: día y hay capacidad', 'HACE: forjar → depositar',
        'T: 200–400 ms por arma', 'FALLO: conservar y reintentar *'])
    b += text(465, 146, 'Siempre las mismas preguntas', 15, '#173c59', 'bold')
    for i, line in enumerate([
        'H = hilo: ejecuta tareas. R = recurso compartido.',
        'D = dato: representa algo; no trabaja por sí solo.',
        '×N cuenta objetos; anota aparte cuántos son hilos.',
        'USA indica referencias, no crea nuevos objetos.',
        'HASTA es la salida; SI es cuándo puede actuar.',
        'T es duración; CAP es capacidad, no permisos.',
        '* marca una decisión tuya, no una frase del texto.',
    ]):
        b += text(465, 173 + i * 22, line, 10.5)
    b += text(32, 344, '02  TRES PASADAS AL PÁRRAFO', 12, '#173c59', 'bold')
    for i, line in enumerate([
        '1. QUIÉNES: subraya actores, recursos y cantidades; dibuja los títulos.',
        '2. REGLAS: saca tiempos, capacidades, condiciones y operaciones a las flechas.',
        '3. FINAL: marca cierre, resultados y qué ocurre si está vacío, lleno o cambia el estado.',
    ]):
        b += text(32, 370 + i * 23, line, 12)
    b += text(32, 458, '03  ALTERNATIVA A MUCHAS FLECHAS: UNA TIRA DE OPERACIÓN', 12, '#173c59', 'bold')
    b += text(32, 484, 'QUIÉN → CONDICIÓN → OPERACIÓN → SI FALLA → SALIDA', 15, '#173c59', 'bold')
    b += text(32, 507, 'Ladrón día → día + guardia dormido → retirar 1 → reintentar * → guardia despierto', 11)
    b += text(32, 537, 'Primero describe el comportamiento. Después decide qué proteges y con qué mecanismo.', 11, '#41627b')
    pages = [page(1, 'Tu mapa de examen, sin UML', 'Un orden fijo para leer una vez y empezar a construir las clases.', b)]

    b = node(32, 133, 'Herrero', 'H · 2 hilos', [
        'USA: herrería, ciclo, guardia', 'SI: día; CAP cofre: 20',
        'HACE: arma aleatoria → cofre', 'T: 200–400 ms / arma',
        'NOCHE: duerme; FIN: guardia'])
    b += node(440, 133, 'Ladrón día', 'H · 1 hilo', [
        'USA: herrería, ciclo, guardia', 'SI: día + guardia dormido',
        'HACE: roba 1 → guarida propia', 'T: 700–800 ms / robo',
        'CAP guarida: sin límite'])
    b += node(32, 283, 'Herrería', 'R · 1 objeto compartido / 0 hilos', [
        'GUARDA: cofre de armas', 'CAP: 20; meter / sacar 1 / todo',
        'DATO: espada 2; hacha 5;', 'martillo 7 monedas',
        'PROTEGER: comprobar + cambiar'])
    b += node(440, 283, 'Ladrón noche', 'H · 1 hilo', [
        'USA: herrería, ciclo, guardia', 'SI: noche + guardia dormido',
        'HACE: roba todo → guarida', 'CAP guarida: sin límite',
        'T de robo: no especificado'])
    b += node(32, 433, 'Ciclo', 'H · 1 hilo · decisión de diseño *', [
        'Día 5 s → noche 5 s; ×3', 'PUBLICA: fase y ciclos completos',
        'No confundir 3 ciclos con', 'el número de permisos'])
    b += node(440, 433, 'Guardia', 'H · 1 hilo coordinador *', [
        'Tras 3 días completos: cierre', 'Espera fin de ladrones *',
        'Valor >50: ejecución + devolución', 'Si no: multa = valor + exilio'])
    b += text(32, 550, 'TOTAL PROPUESTO: 6 hilos de trabajo + main. * Un coordinador representa a los guardias; no es una cantidad fijada.', 10, '#41627b')
    pages.append(page(2, 'Ejemplo 1 · Herrería', 'Datos del enunciado del aula. Las anotaciones con * son decisiones de implementación.', b))

    b = node(32, 133, 'Pizzero', 'H · 5 hilos', [
        'USA: nevera y mostrador', 'HACE: recoge de 1 en 1',
        '5 ingredientes → pizza propia', 'Si faltan: usa lo que tenga',
        'Si no tiene ninguno: se va'])
    b += node(440, 133, 'Cliente', 'H · 10 hilos', [
        'USA: mostrador', 'HACE: consume si es posible',
        'Vacío: esperar si habrá más *', 'FIN: cierre / no habrá pizzas *',
        'No inventar turnos obligatorios'])
    b += node(32, 283, 'Nevera', 'R · 1 objeto compartido / 0 hilos', [
        'CAP: 500 ingredientes', 'Carga aleatoria; sacar 1',
        'A los 30 s: retirar todo y cerrar', 'Tras retirar: nadie más accede',
        'PROTEGER: acceso y cierre'])
    b += node(440, 283, 'Mostrador', 'R · 1 objeto compartido * / 0 hilos', [
        'Dejan pizzeros; sacan clientes', 'meter pizza / sacar pizza',
        'CAP: no especificada', 'Vacío + abierto: esperar *',
        'Cierre: despertar a los clientes *'])
    b += node(32, 433, 'Repartidor', 'H · 1 hilo', [
        'ANTES: llena la nevera', 'A los 30 s: recoge y bloquea',
        'Camión propio: CAP 500', 'Preparación previa en main *'])
    b += node(440, 433, 'Pizza', 'D · objetos de datos / 0 hilos *', [
        'GUARDA: sus ingredientes', 'No necesita Runnable',
        'T de preparación: no fijado', 'Sobras: las de cada pizzero'])
    b += text(32, 550, 'TOTAL: 16 hilos de trabajo + main. * Mostrador común y política de fin: concretar; el párrafo tiene redacción ambigua.', 10, '#41627b')
    pages.append(page(3, 'Ejemplo 2 · Pizzería', 'Preparación → llegada de trabajadores → servicio → retirada a los 30 segundos.', b))

    b = text(32, 122, 'EJERCICIO: __________________________________    HILOS DE TRABAJO: ____    RECURSOS: ____', 12, '#173c59', 'bold')
    for x, y, label, prompts in [
        (32, 158, 'ACTOR / CLASE', ['USA', 'HASTA', 'SI', 'HACE', 'T / FALLO']),
        (440, 158, 'ACTOR / CLASE', ['USA', 'HASTA', 'SI', 'HACE', 'T / FALLO']),
        (32, 315, 'RECURSO / CLASE', ['GUARDA / CAP', 'QUIÉN LO USA', 'OPERACIONES', 'PROTEGER', 'VACÍO / LLENO']),
        (440, 315, 'ACTOR / RECURSO', ['TIPO / CANTIDAD', 'USA', 'CONDICIÓN', 'OPERACIÓN', 'CIERRE']),
    ]:
        b += node(x, y, '______________', 'Tipo: ____    Objetos: ____    Hilos: ____', prompts, True)
    b += text(32, 461, 'VIDA DEL PROGRAMA', 11, '#173c59', 'bold')
    b += text(32, 485, 'Preparación __________________ → trabajo __________________ → cierre __________________', 12)
    b += text(32, 511, 'COMPROBACIÓN FINAL', 11, '#173c59', 'bold')
    b += text(32, 532, '□ vacío / lleno   □ cambia el estado   □ tarea pendiente   □ avisar al cerrar   □ esperar antes del resultado', 11)
    b += text(32, 550, 'Si un dato no está en el enunciado, escribe «no fijado» o marca tu elección con *. No inventes un requisito.', 10, '#41627b')
    pages.append(page(4, 'Plantilla · Tu hoja y tu boli', 'Imprime esta página. Añade o repite nodos según el ejercicio; no hace falta rellenar todo siempre.', b))
    return '''<!doctype html><html lang="es"><meta charset="utf-8"><title>Mapa rápido de enunciados · UT02</title>
    <style>@page{size:A4 landscape;margin:0}*{box-sizing:border-box}body{margin:0;font-family:'DejaVu Sans',sans-serif}
    section{width:297mm;height:210mm;break-after:page}section:last-child{break-after:auto}svg{width:100%;height:100%;display:block}
    </style>''' + ''.join(pages) + '</html>'


def main():
    with tempfile.TemporaryDirectory(prefix='mapa-', dir='/tmp/opencode') as tmp:
        src = Path(tmp) / 'mapa.html'
        src.write_text(build(), encoding='utf-8')
        subprocess.run(['chromium', '--headless', '--disable-gpu', '--no-pdf-header-footer',
                        f'--user-data-dir={tmp}/perfil', f'--print-to-pdf={OUT}', src.as_uri()],
                       check=True, capture_output=True, timeout=120)
    print(OUT)


if __name__ == '__main__':
    main()
