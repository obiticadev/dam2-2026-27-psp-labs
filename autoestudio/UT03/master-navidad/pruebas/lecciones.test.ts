import assert from 'node:assert/strict';
import { test } from 'node:test';
import { LECCIONES } from '../src/ejercicios/index.ts';
import { SEMANA } from '../src/ejercicios/semana.ts';
import { validarLeccion } from '../src/ejercicios/validar.ts';
import { anclas, leerChuleta } from '../src/lib/chuleta.ts';

const ANCLAS = anclas(leerChuleta());

test('hay lecciones', () => assert.ok(LECCIONES.length > 0));
for (const l of LECCIONES) {
  test(`${l.slug}: contenido válido`, () => {
    assert.deepEqual(validarLeccion(l, ANCLAS), []);
    const { resumen, pasos, ...entrada } = l;
    assert.deepEqual(entrada, SEMANA.find((e) => e.slug === l.slug));
    assert.ok(resumen && pasos.length >= 7);
  });
}
