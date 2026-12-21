import assert from 'node:assert/strict';
import { test } from 'node:test';
import { anclas, extraerEjercicio, leerChuleta } from '../src/lib/chuleta.ts';

const html = leerChuleta();
const ANCLAS = ['ejp-recepcion', 'ejp-taquillas', 'ejp-biblio-1', 'ejp-biblio-2', 'ejp-biblio-3', 'ejp-biblio-4', 'ejp-pistas', 'ejp-votacion', 'ejp-itv'];

test('los nueve ejercicios tienen sus tres textos', () => {
  for (const a of ANCLAS) {
    const e = extraerEjercicio(html, a);
    assert.ok(e.enunciado && e.cuidado && e.comprueba.length, a);
    assert.ok(!e.enunciado.includes('Para resolverlo'), a);
  }
});

test('cada caso de la lista es una comprobación', () => {
  assert.equal(extraerEjercicio(html, 'ejp-biblio-4').comprueba.length, 3);
  assert.equal(extraerEjercicio(html, 'ejp-recepcion').comprueba.length, 1);
});

test('los enlaces internos apuntan a la chuleta publicada', () => {
  for (const a of ANCLAS) assert.doesNotMatch(JSON.stringify(extraerEjercicio(html, a)), /href=\\"#/);
  assert.match(extraerEjercicio(html, 'ejp-biblio-2').cuidado, /href="\/chuleta\.html#/);
});

test('un ancla inexistente falla con su nombre', () => {
  assert.throws(() => extraerEjercicio(html, 'ejp-nada'), /ejp-nada/);
});

test('anclas reúne los id de la chuleta', () => {
  const todas = anclas(html);
  for (const a of [...ANCLAS, 'servidor-concurrente', 'patron-enviar-a-todos']) assert.ok(todas.has(a), a);
  assert.ok(!todas.has('ejp-nada'));
});
