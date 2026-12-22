import type { Mensaje } from '../ejercicios/tipos.ts';

/** Segundos que tarda un mensaje en recorrer su enlace. */
export const VIAJE = 1.5;

export type Fase = { fase: 'oculto' | 'viaja' | 'retenido' | 'fin'; avance: number };

/** Estado de un mensaje `t` segundos después de empezar el paso. */
export function faseMensaje(m: Mensaje, t: number, ciclo: number): Fase {
  const local = (m.unaVez ? t : t % ciclo) - m.inicio;
  if (local < 0) return { fase: 'oculto', avance: 0 };
  if (local < VIAJE) return { fase: 'viaja', avance: local / VIAJE };
  return { fase: local < VIAJE + (m.retener ?? 0) ? 'retenido' : 'fin', avance: 1 };
}
