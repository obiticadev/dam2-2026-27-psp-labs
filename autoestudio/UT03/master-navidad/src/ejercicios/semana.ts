import type { Entrada } from './tipos.ts';

export const SEMANA: readonly Entrada[] = [
  { numero: 1, dia: 1, slug: 'recepcion', ancla: 'ejp-recepcion', titulo: 'Recepción con datos del socket', corto: 'Recepción' },
  { numero: 2, dia: 1, slug: 'taquillas', ancla: 'ejp-taquillas', titulo: 'Taquillas con puertos de una pila', corto: 'Taquillas' },
  { numero: 3, dia: 2, slug: 'biblioteca-1', ancla: 'ejp-biblio-1', titulo: 'Biblioteca, paso 1: recepción concurrente', corto: 'Biblioteca 1 · Concurrencia' },
  { numero: 4, dia: 2, slug: 'biblioteca-2', ancla: 'ejp-biblio-2', titulo: 'Biblioteca, paso 2: recepciones y catálogos', corto: 'Biblioteca 2 · Catálogos' },
  { numero: 5, dia: 3, slug: 'biblioteca-3', ancla: 'ejp-biblio-3', titulo: 'Biblioteca, paso 3: diálogo de ida y vuelta', corto: 'Biblioteca 3 · Diálogo' },
  { numero: 6, dia: 4, slug: 'biblioteca-4', ancla: 'ejp-biblio-4', titulo: 'Biblioteca, paso 4: préstamos validados', corto: 'Biblioteca 4 · Préstamos' },
  { numero: 7, dia: 5, slug: 'pistas', ancla: 'ejp-pistas', titulo: 'Simulacro: reserva de pistas', corto: 'Simulacro · Pistas' },
  { numero: 8, dia: 6, slug: 'votacion', ancla: 'ejp-votacion', titulo: 'Simulacro: votación con recuento', corto: 'Simulacro · Votación' },
  { numero: 9, dia: 7, slug: 'itv', ancla: 'ejp-itv', titulo: 'Simulacro: cita de la ITV con reintento', corto: 'Simulacro · ITV' },
];
