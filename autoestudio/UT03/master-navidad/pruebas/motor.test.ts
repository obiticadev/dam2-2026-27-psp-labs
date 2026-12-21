import assert from 'node:assert/strict';
import { test } from 'node:test';
import type { Pieza } from '../src/ejercicios/tipos.ts';
import { diferencia } from '../src/motor/diferencia.ts';
import { CELDA, TAMANO, encuadre, iso, ruta } from '../src/motor/geometria.ts';
import { faseMensaje } from '../src/motor/tiempo.ts';

const pieza = (id: string, x: number, y: number): Pieza => ({ id, tipo: 'servidor', en: [x, y], titulo: id });

test('iso', () => {
  assert.deepEqual(iso([0, 0]), [0, 0]);
  assert.equal(iso([1, 1])[0], 0);
  assert.equal(iso([1, 1])[1], 64);
  assert.equal(iso([1, 1], 10)[1], 54);
});

test('un mensaje viaja, espera y termina', () => {
  const m = { enlace: 'e', sentido: 'ida', tipo: 'peticion', inicio: 1, retener: 0.5 } as const;
  assert.equal(faseMensaje(m, 0.5, 4).fase, 'oculto');
  assert.equal(faseMensaje(m, 1.55, 4).fase, 'viaja');
  assert.ok(Math.abs(faseMensaje(m, 1.55, 4).avance - 0.5) < 0.01);
  assert.equal(faseMensaje(m, 2.3, 4).fase, 'retenido');
  assert.equal(faseMensaje(m, 3, 4).fase, 'fin');
  assert.equal(faseMensaje(m, 5.55, 4).fase, 'viaja');
  assert.equal(faseMensaje({ ...m, unaVez: true }, 5.55, 4).fase, 'fin');
});

test('la ruta sigue los ejes y sale del borde de las piezas', () => {
  const r = ruta(pieza('a', 0, 0), pieza('b', 3, 2));
  assert.equal(r.length, 3);
  assert.notDeepEqual(r[0], iso([0, 0]));
  assert.notDeepEqual(r[2], iso([3, 2]));
  assert.equal(ruta(pieza('a', 0, 0), pieza('b', 3, 0)).length, 2);
});

test('el encuadre contiene las piezas con margen', () => {
  const ps = [pieza('a', 0, 0), pieza('b', 5, 0), pieza('c', 0, 5)];
  const v = encuadre(ps);
  for (const p of ps) {
    const [x, y] = iso(p.en);
    assert.ok(x > v.x + 40 && x < v.x + v.w - 40 && y > v.y + 40 && y < v.y + v.h - 40, p.id);
  }
});

test('diferencia entre dos escenas', () => {
  const [a, b, c] = [pieza('a', 0, 0), pieza('b', 1, 0), pieza('c', 2, 0)];
  assert.deepEqual(diferencia([a, b], [b, c]), { entran: ['c'], salen: ['a'], quedan: ['b'] });
});

test('una flecha que llega por detrás termina fuera del bloque, que la taparía', () => {
  const llegada = ruta(pieza('a', 0, 0), pieza('b', 4, 0))[1]!;
  const borde = iso([4, 0])[0] - TAMANO.servidor.radio * 2 * (Math.sqrt(3) / 2) * CELDA;
  assert.ok(llegada[0] < borde, `${llegada[0]} < ${borde}`);
});
