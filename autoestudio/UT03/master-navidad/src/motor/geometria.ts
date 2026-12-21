import type { Pieza, Punto } from '../ejercicios/tipos.ts';

export const CELDA = 64;
const COS30 = Math.sqrt(3) / 2;

export const iso = ([x, y]: Punto, z = 0): Punto => [(x - y) * COS30 * CELDA, (x + y) * 0.5 * CELDA - z];

/** Mitad del lado que ocupa cada pieza en el suelo (en celdas) y altura (en píxeles). */
export const TAMANO: Record<Pieza['tipo'], { radio: number; alto: number }> = {
  cliente: { radio: 0.72, alto: 14 },
  servidor: { radio: 0.62, alto: 58 },
  hilo: { radio: 0.36, alto: 30 },
  registro: { radio: 0.5, alto: 64 },
  pila: { radio: 0.5, alto: 14 },
  panel: { radio: 0, alto: 0 },
};

export const ALTO_FICHA = 20;
export const LETRA = 7.3;
export const ancho = (texto: string) => texto.length * LETRA + 22;
export const anchoTarjeta = (titulo: string, lineas: string[]) =>
  Math.max(titulo.length, ...lineas.map((l) => l.length)) * LETRA + 30;

/** Caja que ocupa la pieza en pantalla, con etiquetas, respecto a su centro en el suelo. */
export function caja(p: Pieza): { x0: number; y0: number; x1: number; y1: number } {
  const lineas = p.lineas ?? [];
  if (p.tipo === 'panel') {
    const w = anchoTarjeta(p.titulo, lineas);
    const h = 38 + lineas.length * 20;
    return { x0: -w / 2, x1: w / 2, y0: -h / 2, y1: h / 2 };
  }
  const { radio, alto } = TAMANO[p.tipo];
  const mitad = radio * 2 * COS30 * CELDA;
  const altura = p.tipo === 'pila' ? alto + lineas.length * ALTO_FICHA : alto + (p.tipo === 'cliente' ? 66 : 14);
  const etiquetas = Math.max(ancho(p.titulo), ancho(p.etiqueta ?? '')) / 2;
  const tarjeta = p.tipo === 'registro' && lineas.length ? mitad + 12 + anchoTarjeta('', lineas) : 0;
  return {
    x0: -Math.max(mitad, etiquetas),
    x1: Math.max(mitad, etiquetas, tarjeta),
    y0: -radio * CELDA - altura - 34,
    y1: Math.max(radio * CELDA + 40, tarjeta ? lineas.length * 20 - 30 : 0),
  };
}

const MINIMO = { w: 640, h: 440 };
const MARGEN = 36;

export function encuadre(ps: Pieza[]) {
  let [x0, y0, x1, y1] = [Infinity, Infinity, -Infinity, -Infinity];
  for (const p of ps) {
    const [x, y] = iso(p.en);
    const c = caja(p);
    x0 = Math.min(x0, x + c.x0);
    y0 = Math.min(y0, y + c.y0);
    x1 = Math.max(x1, x + c.x1);
    y1 = Math.max(y1, y + c.y1);
  }
  const w = Math.max(x1 - x0 + 2 * MARGEN, MINIMO.w);
  const h = Math.max(y1 - y0 + 2 * MARGEN, MINIMO.h);
  return { x: (x0 + x1 - w) / 2, y: (y0 + y1 - h) / 2, w, h };
}

/** Distancia al centro a la que el enlace queda a la vista. Por detrás (lado negativo), la altura de la pieza lo tapa antes. */
function margen(p: Pieza, lado: number): number {
  const { radio, alto } = TAMANO[p.tipo];
  const altura = alto + (p.tipo === 'pila' ? (p.lineas?.length ?? 0) * ALTO_FICHA : 0);
  return (lado > 0 ? radio : Math.min(2 * radio, radio + altura / CELDA)) + 0.14;
}

/** Camino por el suelo: primero el eje x y después el eje y, recortado en el borde de las piezas. */
export function ruta(de: Pieza, a: Pieza): Punto[] {
  const [x0, y0] = de.en;
  const [x1, y1] = a.en;
  const sx = Math.sign(x1 - x0);
  const sy = Math.sign(y1 - y0);
  const sale = margen(de, sx || sy);
  const llega = margen(a, -(sy || sx));
  if (!sy) return [iso([x0 + sx * sale, y0]), iso([x1 - sx * llega, y1])];
  if (!sx) return [iso([x0, y0 + sy * sale]), iso([x1, y1 - sy * llega])];
  return [iso([x0 + sx * sale, y0]), iso([x1, y0]), iso([x1, y1 - sy * llega])];
}
