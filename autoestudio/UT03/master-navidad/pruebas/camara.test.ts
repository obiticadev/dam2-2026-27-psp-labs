import assert from 'node:assert/strict';
import { test } from 'node:test';
import { LECCIONES } from '../src/ejercicios/index.ts';
import type { Paso, Pieza } from '../src/ejercicios/tipos.ts';
import { chocan, componer, planificar } from '../src/motor/camara.ts';

const ESCRITORIO = { w: 812, h: 585, arriba: 66, abajo: 34 };
const MOVIL = { w: 346, h: 430, arriba: 8, abajo: 8 };
const pieza = (id: string, x: number, y: number): Pieza => ({ id, tipo: 'servidor', en: [x, y], titulo: id });
const paso = (piezas: Pieza[]): Paso => ({ titulo: '', corto: '', etiqueta: 'Técnica', texto: [], indicadores: [], piezas, enlaces: [], mensajes: [], ciclo: 3, descripcion: 'x' });

test('la cámara no se mueve si la escena sigue cabiendo', () => {
  const [a, b, c] = planificar([paso([pieza('a', 0, 0)]), paso([pieza('a', 0, 0), pieza('b', 4, 0)]), paso([pieza('b', 4, 0)])], ESCRITORIO);
  assert.deepEqual(a!.vista, b!.vista);
  assert.deepEqual(b!.vista, c!.vista);
});

test('la cámara se aleja cuando la escena crece mucho', () => {
  const planes = planificar([paso([pieza('a', 0, 0)]), paso([pieza('a', 0, 0), pieza('b', 14, 0)])], ESCRITORIO);
  assert.ok(planes[1]!.zoom < planes[0]!.zoom * 0.85);
});

test('en un escenario grande la escena también crece', () => {
  const zoom = (w: number, h: number) => planificar([paso([pieza('a', 0, 0), pieza('b', 3, 0)])], { ...ESCRITORIO, w, h })[0]!.zoom;
  assert.ok(zoom(1290, 780) > zoom(812, 585));
});

for (const [nombre, marco] of Object.entries({ ESCRITORIO, MOVIL }))
  for (const l of LECCIONES)
    test(`${l.slug} en ${nombre}: encuadre limpio`, () => {
      const planes = planificar(l.pasos, marco);
      planes.forEach((p, i) => {
        const donde = `paso ${i + 1}`;
        assert.ok(Math.abs(p.vista.w / p.vista.h - marco.w / marco.h) < 1e-6, `${donde}: proporción`);
        assert.ok(p.zoom <= 1.35 && Math.abs(p.zoom * 20 - Math.round(p.zoom * 20)) < 1e-6, `${donde}: zoom ${p.zoom}`);
        const pantalla = componer(l.pasos[i]!, p.escalaTexto).cajas.map((c) => ({
          x0: (c.x0 - p.vista.x) * p.zoom, x1: (c.x1 - p.vista.x) * p.zoom, y0: (c.y0 - p.vista.y) * p.zoom, y1: (c.y1 - p.vista.y) * p.zoom,
        }));
        for (const c of pantalla) {
          assert.ok(c.x0 >= 0 && c.x1 <= marco.w && c.y0 >= marco.arriba - 1 && c.y1 <= marco.h - marco.abajo + 1, `${donde}: algo se sale ${JSON.stringify(c)}`);
          for (const s of p.paneles) assert.ok(!chocan(c, s.caja), `${donde}: el panel tapa la escena`);
        }
      });
      const cambios = planes.filter((p, i) => i && p.vista !== planes[i - 1]!.vista).length;
      assert.ok(cambios <= Math.ceil(l.pasos.length / 3), `demasiados movimientos de cámara: ${cambios}`);
    });
