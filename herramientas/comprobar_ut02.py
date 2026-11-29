#!/usr/bin/env python3
"""Compila fuera del repositorio y comprueba finalización/balances, no orden de hilos."""
import argparse
import json
from pathlib import Path
import subprocess
import tempfile
from datetime import datetime

ROOT = Path(__file__).resolve().parents[1]
UNIT = ROOT / 'practicas/UT02'
CASES = [
    ('08_Contador/Comparativa_Lock_Semaforos_Synchronized/Contadores-solucion-anadida', 'Contadores', [], 'synchronized: 80000'),
    ('02_Heladeria/Synchronized/Heladería-solucion-anadida', 'Heladeria', ['--rapido'], 'FIN: nevera vacía'),
    ('07_Cafeteria/Synchronized/Cafeteria-solucion-anadida', 'Cafeteria', [], 'FIN: todos los clientes'),
    ('04_Tuercas_y_tornillos/Semaforos/Tuercas_y_tornillos-solucion-anadida', 'Tornilleria', [], 'Blísteres=25; piezas=2500'),
    ('05_ZampaBombones/Synchronized/ZampaBombones-solucion-anadida', 'Bomboneria', [], 'FIN: chefs terminados'),
    ('06_Sopa_de_letras/Synchronized/Sopa_de_letras-solucion-anadida', 'Sopa', [], 'FIN: tres hilos terminados'),
    ('11_Pizzeria/Synchronized/Pizzeria-solucion-anadida', 'Pizzeria', ['500', '30', '1'], 'FIN: refrigerador cerrado'),
    ('00_Chuleta/plantillas', 'PlantillaLock', [], 'FIN: sacados=20 de 20'),
    ('00_Chuleta/plantillas', 'PlantillaSynchronized', [], 'FIN: sacados=20 de 20'),
    ('00_Chuleta/plantillas', 'PlantillaSemaforo', [], 'balance=true'),
]

def run(command, cwd, timeout=20):
    p = subprocess.run(command, cwd=cwd, capture_output=True, text=True,
                       encoding='utf-8', timeout=timeout)
    if p.returncode or p.stderr.strip():
        raise RuntimeError(f'{command[0]}: código {p.returncode}\n{p.stderr}')
    return p.stdout

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--repeticiones', type=int, default=5)
    parser.add_argument('--informe', type=Path)
    args = parser.parse_args()
    if args.repeticiones < 1:
        parser.error('Se necesita al menos una repetición')
    results = []
    for folder, main_class, parameters, expected in CASES:
        try:
            with tempfile.TemporaryDirectory(prefix='psp-ut02-') as tmp:
                build = Path(tmp)
                sources = sorted((UNIT / folder).rglob('*.java'))
                run(['javac', '-encoding', 'UTF-8', '--release', '17', '-d', tmp,
                     *map(str, sources)], build)
                outputs = []
                # Diversas semillas y planificaciones. Las aserciones Java están activas
                # como comprobaciones explícitas (no dependen de la opción -ea).
                for repetition in range(args.repeticiones):
                    extra = parameters
                    if main_class == 'Heladeria' and repetition % 2:
                        extra = ['--rapido', '--capacidad=1']
                    if main_class in ('Cafeteria', 'Bomboneria', 'Sopa'):
                        extra = [str(repetition)]
                    if main_class == 'Pizzeria':
                        extra = [["500", "30", "1"], ["3", "30", "1"],
                                 ["0", "1", "0"], ["500", "1", "1"]][repetition % 4]
                    output = run(['java', '-Dfile.encoding=UTF-8', '-cp', tmp,
                                  main_class, *extra], build)
                    if expected not in output:
                        raise AssertionError('No se encontró el balance/final esperado')
                    outputs.append({'args': extra, 'stdout': output})
                results.append({'project': folder, 'status': 'correcto',
                                'release': 17, 'runs': outputs})
        except (RuntimeError, AssertionError, subprocess.TimeoutExpired) as exc:
            results.append({'project': folder, 'status': 'fallo', 'detail': str(exc)})
    report = {'date': datetime.now().astimezone().isoformat(), 'platform': 'Linux',
              'method': 'javac --release 17; JVM aislada por ejecución; timeout 20 s; '
                        'sin stderr; balances internos y finalización; no prueba de equidad',
              'results': results}
    if args.informe:
        args.informe.parent.mkdir(parents=True, exist_ok=True)
        args.informe.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n')
    for item in results:
        print(item['project'] + ': ' + item['status'])
        if item['status'] == 'fallo': print(item['detail'])
    raise SystemExit(any(item['status'] != 'correcto' for item in results))

if __name__ == '__main__':
    main()
