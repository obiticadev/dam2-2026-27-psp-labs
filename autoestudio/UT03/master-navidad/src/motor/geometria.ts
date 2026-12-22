import type { Pieza, Punto } from '../ejercicios/tipos.ts';

/** Media celda en pantalla: perspectiva 2:1. */
export const ANCHO = 54;
export const ALTO = 27;

export const iso = ([x, y]: Punto, z = 0): Punto => [(x - y) * ANCHO, (x + y) * ALTO - z];

/** Mitad del lado que ocupa cada pieza en el suelo (en celdas) y altura (en píxeles). */
export const TAMANO: Record<Pieza['tipo'], { radio: number; alto: number }> = {
  cliente: { radio: 0.8, alto: 14 },
  servidor: { radio: 0.56, alto: 44 },
  hilo: { radio: 0.36, alto: 22 },
  registro: { radio: 0.38, alto: 48 },
  pila: { radio: 0.46, alto: 10 },
  panel: { radio: 0, alto: 0 },
};
export const ALTO_FICHA = 19;

export interface Caja { x0: number; y0: number; x1: number; y1: number }
export type Icono = 'usuario' | 'enchufe' | 'reloj' | 'alerta' | 'hebra' | 'pila' | 'datos' | 'ok';
export interface Etiqueta { x: number; y: number; texto: string; clase: string; icono?: Icono }

const LETRA = 6.35;
export const MEDIA = 10.5;
export const anchoEtiqueta = (texto: string, icono?: Icono) => texto.length * LETRA + 19 + (icono ? 15 : 0);
export const cajaEtiqueta = (e: Pick<Etiqueta, 'x' | 'y' | 'texto' | 'icono'>, k = 1): Caja => {
  const w = (anchoEtiqueta(e.texto, e.icono) / 2) * k;
  return { x0: e.x - w, x1: e.x + w, y0: e.y - MEDIA * k, y1: e.y + (MEDIA + 3) * k };
};

export const LETRA_PANEL = 6.95;
export const tamanoPanel = (titulo: string, lineas: string[]) => ({
  w: Math.max(titulo.length, ...lineas.map((l) => l.length)) * LETRA_PANEL + 30,
  h: (titulo ? 32 : 9) + lineas.length * 19 + 8,
});

const alturaTotal = (p: Pieza) => TAMANO[p.tipo].alto + (p.tipo === 'pila' ? (p.lineas?.length ?? 0) * ALTO_FICHA : 0);

/** Pastillas de una pieza, respecto a su centro en el suelo. */
export function etiquetas(p: Pieza, k = 1): Etiqueta[] {
  const { radio } = TAMANO[p.tipo];
  const suelo = radio * 2 * ALTO;
  const cima = { cliente: 74, servidor: 32, hilo: 4, registro: 4, pila: 4, panel: 0 }[p.tipo] + alturaTotal(p) + (p.tipo === 'cliente' || p.tipo === 'servidor' ? 0 : suelo);
  const arriba = -cima - (MEDIA + 5) * k;
  const lista: Etiqueta[] = [];
  const estado: Icono | undefined = p.estado === 'espera' ? 'reloj' : p.estado === 'error' ? 'alerta' : undefined;
  if (p.puerto) lista.push({ x: 0, y: arriba, texto: `:${p.puerto}`, clase: 'puerto', icono: 'enchufe' });
  if (p.etiqueta) lista.push({ x: 0, y: arriba - (p.puerto ? 26 * k : 0), texto: p.etiqueta, clase: 'nota', icono: estado });
  if (p.tipo !== 'servidor') {
    const icono = ({ cliente: 'usuario', hilo: 'hebra', registro: 'datos', pila: 'pila' } as const)[p.tipo as 'cliente'];
    lista.push({ x: 0, y: suelo + (MEDIA + 9) * k, texto: p.titulo, clase: 'nombre', icono });
  }
  return lista;
}

/** Cajas en pantalla que ocupa una pieza: cuerpo, etiquetas y, en un registro, su lista. */
export function cajas(p: Pieza, k = 1): Caja[] {
  const [x, y] = iso(p.en);
  const { radio } = TAMANO[p.tipo];
  const suelo = radio * 2 * ALTO;
  const extra = { cliente: 60, servidor: 28 }[p.tipo as 'cliente'] ?? 0;
  const cuerpo = { x0: -radio * 2 * ANCHO, x1: radio * 2 * ANCHO, y0: -Math.max(suelo, extra) - alturaTotal(p), y1: suelo };
  const lista = [cuerpo, ...etiquetas(p, k).map((e) => cajaEtiqueta(e, k))];
  if (p.tipo === 'registro' && p.lineas?.length) lista.push(cajaLista(p, k));
  return lista.map((c) => ({ x0: c.x0 + x, x1: c.x1 + x, y0: c.y0 + y, y1: c.y1 + y }));
}
export function cajaLista(p: Pieza, k = 1): Caja {
  const { w, h } = tamanoPanel('', p.lineas!);
  const x0 = TAMANO.registro.radio * 2 * ANCHO + 12;
  const y0 = -TAMANO.registro.alto - 14;
  return { x0, x1: x0 + w * k, y0, y1: y0 + (h + 3) * k };
}

/** Distancia al centro a la que el enlace queda a la vista. Por detrás (lado negativo), la altura de la pieza lo tapa antes. */
function margen(p: Pieza, lado: number): number {
  const { radio } = TAMANO[p.tipo];
  return (lado > 0 ? radio : Math.min(2 * radio, radio + alturaTotal(p) / (2 * ALTO))) + 0.24;
}

/** Camino por el suelo, en celdas: primero el eje x y después el eje y, recortado en el borde de las piezas. */
export function ruta(de: Pieza, a: Pieza, codo?: number): Punto[] {
  const [x0, y0] = de.en;
  const [x1, y1] = a.en;
  const sx = Math.sign(x1 - x0);
  const sy = Math.sign(y1 - y0);
  const sale = margen(de, sx || sy);
  const llega = margen(a, -(sy || sx));
  if (!sy) return [iso([x0 + sx * sale, y0]), iso([x1 - sx * llega, y1])];
  if (codo !== undefined && sx && sy)
    return [iso([x0 + Math.sign(codo - x0) * margen(de, Math.sign(codo - x0)), y0]), iso([codo, y0]), iso([codo, y1]), iso([x1 - Math.sign(x1 - codo) * margen(a, -Math.sign(x1 - codo)), y1])];
  if (!sx) return [iso([x0, y0 + sy * sale]), iso([x1, y1 - sy * llega])];
  return [iso([x0 + sx * sale, y0]), iso([x1, y0]), iso([x1, y1 - sy * llega])];
}
