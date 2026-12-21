import type { Pieza } from '../ejercicios/tipos.ts';

export function diferencia(antes: Pieza[], ahora: Pieza[]) {
  const a = new Set(antes.map((p) => p.id));
  const b = new Set(ahora.map((p) => p.id));
  return {
    entran: [...b].filter((id) => !a.has(id)),
    salen: [...a].filter((id) => !b.has(id)),
    quedan: [...b].filter((id) => a.has(id)),
  };
}
