import { LECCIONES } from '../ejercicios/index.ts';
import { SEMANA } from '../ejercicios/semana.ts';
import { extraerEjercicio, leerChuleta } from './chuleta.ts';

const html = leerChuleta();
const plano = (s: string) => s.replace(/<[^>]+>/g, '').replace(/\s+/g, ' ').trim();

/** Las nueve entradas con los textos de la chuleta y, si está hecha, su lección. */
export const CURSO = SEMANA.map((e) => {
  const textos = extraerEjercicio(html, e.ancla);
  return { ...e, ...textos, claves: textos.comprueba.map(plano), leccion: LECCIONES.find((l) => l.slug === e.slug) };
});
export const DIAS = [1, 2, 3, 4, 5, 6, 7].map((dia) => ({ dia, entradas: CURSO.filter((e) => e.dia === dia) }));
