import assert from 'node:assert/strict';
import { test } from 'node:test';
import type { Pieza } from '../src/ejercicios/tipos.ts';
import { diferencia } from '../src/motor/diferencia.ts';
import { ANCHO, ALTO, TAMANO, iso, ruta } from '../src/motor/geometria.ts';
import { VIAJE, faseMensaje } from '../src/motor/tiempo.ts';

const pieza = (id: string, x: number, y: number): Pieza => ({ id, tipo: 'servidor', en: [x, y], titulo: id });

test('iso', () => {
  assert.deepEqual(iso([0, 0]), [0, 0]);
  assert.equal(iso([1, 1])[0], 0);
  assert.equal(iso([1, 1])[1], ALTO * 2);
  assert.equal(iso([1, 1], 10)[1], ALTO * 2 - 10);
  assert.equal(ANCHO, ALTO * 2, 'perspectiva 2:1');
});

test('un mensaje viaja, espera y termina', () => {
  const m = { enlace: 'e', sentido: 'ida', tipo: 'peticion', inicio: 1, retener: 0.5 } as const;
  assert.equal(faseMensaje(m, 0.5, 4).fase, 'oculto');
  const medio = 1 + VIAJE / 2;
  assert.equal(faseMensaje(m, medio, 5).fase, 'viaja');
  assert.ok(Math.abs(faseMensaje(m, medio, 5).avance - 0.5) < 0.01);
  assert.equal(faseMensaje(m, 1 + VIAJE + 0.2, 5).fase, 'retenido');
  assert.equal(faseMensaje(m, 1 + VIAJE + 0.6, 5).fase, 'fin');
  assert.equal(faseMensaje(m, 5 + medio, 5).fase, 'viaja');
  assert.equal(faseMensaje({ ...m, unaVez: true }, 5 + medio, 5).fase, 'fin');
});

test('la ruta sigue los ejes y sale del borde de las piezas', () => {
  const r = ruta(pieza('a', 0, 0), pieza('b', 3, 2));
  assert.equal(r.length, 3);
  assert.notDeepEqual(r[0], iso([0, 0]));
  assert.notDeepEqual(r[2], iso([3, 2]));
  assert.equal(ruta(pieza('a', 0, 0), pieza('b', 3, 0)).length, 2);
});

test('diferencia entre dos escenas', () => {
  const [a, b, c] = [pieza('a', 0, 0), pieza('b', 1, 0), pieza('c', 2, 0)];
  assert.deepEqual(diferencia([a, b], [b, c]), { entran: ['c'], salen: ['a'], quedan: ['b'] });
});

test('una flecha que llega por detrás termina fuera del bloque, que la taparía', () => {
  const llegada = ruta(pieza('a', 0, 0), pieza('b', 4, 0))[1]!;
  const borde = iso([4, 0])[0] - TAMANO.servidor.radio * 2 * ANCHO;
  assert.ok(llegada[0] < borde, `${llegada[0]} < ${borde}`);
});

test('un enlace con codo cambia de carril a mitad de camino, sin seguir la columna de los servidores', () => {
  const p = (id: string, x: number, y: number) => ({ id, tipo: 'servidor' as const, en: [x, y] as [number, number], titulo: id });
  const r = ruta(p('a', 6, 0), p('b', 0, 4), 3);
  assert.equal(r.length, 4);
  assert.deepEqual([r[1], r[2]], [iso([3, 0]), iso([3, 4])]);
  assert.equal(ruta(p('a', 6, 0), p('b', 0, 0), 3).length, 2, 'en el mismo carril va recto');
});
