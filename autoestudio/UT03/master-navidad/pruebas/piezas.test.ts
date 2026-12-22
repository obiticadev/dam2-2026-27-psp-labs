import assert from 'node:assert/strict';
import { test } from 'node:test';
import type { Pieza } from '../src/ejercicios/tipos.ts';
import { cuerpo, dibujarPanel, dibujarPieza as pieza, dibujarSobre } from '../src/motor/piezas.ts';

const dibujarPieza = (p: Pieza) =>
  p.tipo === 'panel' ? dibujarPanel(p, { id: p.id, caja: { x0: 0, y0: 0, x1: 1, y1: 1 }, escala: 1 }) : pieza(p) + dibujarSobre(p);

const TIPOS: Pieza['tipo'][] = ['cliente', 'servidor', 'hilo', 'registro', 'pila', 'panel'];

test('cada pieza lleva su identificador y su título', () => {
  for (const tipo of TIPOS) {
    const svg = dibujarPieza({ id: `x-${tipo}`, tipo, en: [0, 0], titulo: 'Nombre' });
    assert.match(svg, new RegExp(`data-(pieza|panel)="x-${tipo}"`));
    assert.match(svg, />Nombre</);
  }
});
test('el texto sale escapado', () => {
  const svg = dibujarPieza({ id: 'r', tipo: 'registro', en: [0, 0], titulo: 'List<String>', lineas: ['a<b'] });
  assert.match(svg, /List&lt;String&gt;/);
  assert.match(svg, /a&lt;b/);
});
test('el servidor muestra su puerto', () => {
  assert.match(dibujarPieza({ id: 's', tipo: 'servidor', en: [0, 0], titulo: 'S', puerto: 2100 }), />:2100</);
});
test('el candado cambia de dibujo', () => {
  const con = (candado: 'abierto' | 'cerrado') => dibujarPieza({ id: 'r', tipo: 'registro', en: [0, 0], titulo: 'R', candado });
  assert.notEqual(con('abierto'), con('cerrado'));
});
test('las fichas que entran y salen de la pila se distinguen', () => {
  const pila = (...lineas: string[]): Pieza => ({ id: 'p', tipo: 'pila', en: [0, 0], titulo: 'P', lineas });
  const svg = cuerpo(pila('3100', '3102'), pila('3100', '3101'));
  assert.match(svg, /ficha--entra" data-ficha="3102"/);
  assert.match(svg, /ficha--sale" data-ficha="3101"/);
  assert.match(svg, /ficha " data-ficha="3100"/);
});
