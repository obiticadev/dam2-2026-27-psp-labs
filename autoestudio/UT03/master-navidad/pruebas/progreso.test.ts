import assert from 'node:assert/strict';
import { test } from 'node:test';
import { guardarProgreso, hecha, leerProgreso, pasoDeHash } from '../src/lib/progreso.ts';

test('hash', () => {
  assert.equal(pasoDeHash('#paso-4', 9), 3);
  for (const h of ['', '#paso-0', '#paso-99', '#paso-x', '#otro']) assert.equal(pasoDeHash(h, 9), 0);
});
test('progreso corrupto o bloqueado', () => {
  const con = (v: string) => ({ getItem: () => v }) as unknown as Storage;
  for (const v of ['{', 'null', '[]', '{"marcas":3}', '{"marcas":{"x":1}}']) assert.deepEqual(leerProgreso(con(v)), { marcas: {} }, v);
  const roto = { getItem() { throw new Error(); }, setItem() { throw new Error(); } } as unknown as Storage;
  assert.deepEqual(leerProgreso(roto), { marcas: {} });
  assert.doesNotThrow(() => guardarProgreso({ marcas: {} }, roto));
});
test('lo guardado se recupera', () => {
  let dato: string | null = null;
  const almacen = { getItem: () => dato, setItem: (_: string, v: string) => { dato = v; } } as unknown as Storage;
  const p = { marcas: { recepcion: ['a'] }, ultimo: { slug: 'recepcion', paso: 2 } };
  guardarProgreso(p, almacen);
  assert.deepEqual(leerProgreso(almacen), p);
});
test('hecha exige todas las comprobaciones actuales', () => {
  assert.equal(hecha({ marcas: { x: ['a'] } }, 'x', ['a', 'b']), false);
  assert.equal(hecha({ marcas: { x: ['a', 'b', 'vieja'] } }, 'x', ['a', 'b']), true);
  assert.equal(hecha({ marcas: {} }, 'x', []), false);
});
