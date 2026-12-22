import assert from 'node:assert/strict';
import { test } from 'node:test';
import { LECCIONES } from '../src/ejercicios/index.ts';
import { SEMANA } from '../src/ejercicios/semana.ts';
import { validarCurso, validarLeccion } from '../src/ejercicios/validar.ts';
import { anclas, leerChuleta } from '../src/lib/chuleta.ts';

const ANCLAS = anclas(leerChuleta());

test('el curso está completo y sin errores', () => assert.deepEqual(validarCurso(LECCIONES, ANCLAS), []));
for (const l of LECCIONES) {
  test(`${l.slug}: contenido válido`, () => {
    assert.deepEqual(validarLeccion(l, ANCLAS), []);
    const { resumen, pasos, ...entrada } = l;
    assert.deepEqual(entrada, SEMANA.find((e) => e.slug === l.slug));
    assert.ok(resumen && pasos.length >= 7);
  });
}
