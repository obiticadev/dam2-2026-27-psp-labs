import type { Enlace, Pieza, Punto } from './tipos.ts';

/** Escena común de los pasos 2, 3 y 4: cliente → recepción → catálogo → registro, en rombo. */
const LADO = 4.6;
export const SITIO: Record<'cliente' | 'recepcion' | 'catalogo' | 'registro', Punto> = {
  cliente: [0, 0], recepcion: [LADO, 0], catalogo: [LADO, LADO], registro: [0, LADO],
};
export const cliente = (mas: Partial<Pieza> = {}): Pieza => ({ id: 'cli', tipo: 'cliente', en: SITIO.cliente, titulo: 'Cliente', ...mas });
export const recepcion = (mas: Partial<Pieza> = {}, puerto = 5002): Pieza => ({ id: `rec-${puerto}`, tipo: 'servidor', en: SITIO.recepcion, titulo: 'Recepción', puerto, ...mas });
export const catalogo = (mas: Partial<Pieza> = {}, puerto = 6001): Pieza => ({ id: `cat-${puerto}`, tipo: 'servidor', tono: 'naranja', en: SITIO.catalogo, titulo: 'Catálogo', puerto, ...mas });
export const registro = (mas: Partial<Pieza> = {}): Pieza => ({ id: 'reg', tipo: 'registro', en: SITIO.registro, titulo: 'Registro', candado: 'abierto', ...mas });
export const panel = (titulo: string, ...lineas: string[]): Pieza => ({ id: 'panel', tipo: 'panel', en: [0, 0], titulo, lineas });

export const aRecepcion = (mas: Partial<Enlace> = {}): Enlace => ({ id: 'cli-rec', de: 'cli', a: 'rec-5002', ...mas });
export const aCatalogo = (mas: Partial<Enlace> = {}): Enlace => ({ id: 'rec-cat', de: 'rec-5002', a: 'cat-6001', ...mas });
export const aRegistro = (mas: Partial<Enlace> = {}): Enlace => ({ id: 'cat-reg', de: 'cat-6001', a: 'reg', ...mas });
