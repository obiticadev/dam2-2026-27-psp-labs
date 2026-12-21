export interface Progreso {
  /** Texto plano de cada comprobación marcada: si cambia en la chuleta, vuelve a salir sin marcar. */
  marcas: Record<string, string[]>;
  ultimo?: { slug: string; paso: number };
}

const CLAVE = 'navidad-psp:progreso';

export function leerProgreso(almacen?: Storage): Progreso {
  try {
    const p = JSON.parse((almacen ?? localStorage).getItem(CLAVE) ?? '');
    if (!p?.marcas || typeof p.marcas !== 'object' || !Object.values(p.marcas).every(Array.isArray)) return { marcas: {} };
    const ok = typeof p.ultimo?.slug === 'string' && Number.isInteger(p.ultimo.paso);
    return ok ? { marcas: p.marcas, ultimo: p.ultimo } : { marcas: p.marcas };
  } catch {
    return { marcas: {} };
  }
}

export function guardarProgreso(p: Progreso, almacen?: Storage): void {
  try {
    (almacen ?? localStorage).setItem(CLAVE, JSON.stringify(p));
  } catch { /* sin almacenamiento, la web funciona sin recordar */ }
}

export const hecha = (p: Progreso, slug: string, comprobaciones: string[]): boolean =>
  comprobaciones.length > 0 && comprobaciones.every((c) => p.marcas[slug]?.includes(c));

/** Índice del paso que pide la dirección; el primero si no es válido. */
export function pasoDeHash(hash: string, total: number): number {
  const paso = Number(/^#paso-(\d+)$/.exec(hash)?.[1]);
  return paso >= 1 && paso <= total ? paso - 1 : 0;
}
