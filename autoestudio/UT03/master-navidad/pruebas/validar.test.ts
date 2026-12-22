import assert from 'node:assert/strict';
import { test } from 'node:test';
import { SEMANA } from '../src/ejercicios/semana.ts';
import type { Leccion } from '../src/ejercicios/tipos.ts';
import { validarCurso, validarLeccion } from '../src/ejercicios/validar.ts';

const ANCLAS = new Set(['servidor-concurrente', ...SEMANA.map((e) => e.ancla)]);

const base = (): Leccion => ({
  ...SEMANA[0]!,
  resumen: 'Resumen',
  pasos: [{
    titulo: 'Paso', corto: 'Paso', etiqueta: 'Técnica', texto: ['Texto'], indicadores: [],
    piezas: [
      { id: 'cli', tipo: 'cliente', en: [0, 0], titulo: 'Cliente' },
      { id: 'srv', tipo: 'servidor', en: [4, 0], titulo: 'Servidor', puerto: 2100 },
    ],
    enlaces: [{ id: 'cli-srv', de: 'cli', a: 'srv' }],
    mensajes: [{ enlace: 'cli-srv', sentido: 'ida', tipo: 'peticion', inicio: 0 }],
    ciclo: 3,
    pista: { texto: 'Mira <code>accept()</code>', plantilla: 'servidor-concurrente', nombre: 'Servidor concurrente' },
    descripcion: 'Un cliente y un servidor',
  }],
});

function unError(cambio: (l: Leccion) => void, culpable: RegExp) {
  const l = base();
  cambio(l);
  const errores = validarLeccion(l, ANCLAS);
  assert.equal(errores.length, 1, errores.join('\n'));
  assert.match(errores[0]!, culpable);
}

test('una lección correcta no da errores', () => assert.deepEqual(validarLeccion(base(), ANCLAS), []));
test('plantilla inexistente', () => unError((l) => { l.pasos[0]!.pista!.plantilla = 'no-existe'; }, /no-existe/));
test('mensaje por un enlace ausente', () => unError((l) => { l.pasos[0]!.mensajes[0]!.enlace = 'fantasma'; }, /fantasma/));
test('enlace hacia una pieza ausente', () => unError((l) => { l.pasos[0]!.enlaces[0]!.a = 'nadie'; }, /nadie/));
test('pieza repetida', () => unError((l) => { l.pasos[0]!.piezas.push({ id: 'cli', tipo: 'cliente', en: [9, 9], titulo: 'Otro' }); }, /cli/));
test('dos paneles en la misma esquina', () => unError((l) => { for (const id of ['p', 'q']) l.pasos[0]!.piezas.push({ id, tipo: 'panel', en: [0, 0], titulo: id }); }, /panel/));
test('mensaje que no cabe en el ciclo', () => unError((l) => { l.pasos[0]!.mensajes[0]!.retener = 2; }, /cli-srv/));
test('descripción vacía', () => unError((l) => { l.pasos[0]!.descripcion = ' '; }, /descripcion/));
test('pista con código de varias líneas', () => {
  unError((l) => { l.pasos[0]!.pista!.texto = '<code>a();\nb();</code>'; }, /pista/);
  unError((l) => { l.pasos[0]!.pista!.texto = '<pre>a();</pre>'; }, /pista/);
});

test('la semana reparte nueve lecciones en siete días', () => {
  assert.deepEqual(SEMANA.map((e) => e.dia), [1, 1, 2, 2, 3, 4, 5, 6, 7]);
  assert.deepEqual(SEMANA.map((e) => e.numero), [1, 2, 3, 4, 5, 6, 7, 8, 9]);
});
test('un curso incompleto dice qué falta', () => {
  const curso = SEMANA.map((e) => ({ ...base(), ...e }));
  assert.deepEqual(validarCurso(curso, ANCLAS), []);
  assert.deepEqual(validarCurso(curso.slice(0, 8), ANCLAS), ['faltan lecciones: itv']);
});
