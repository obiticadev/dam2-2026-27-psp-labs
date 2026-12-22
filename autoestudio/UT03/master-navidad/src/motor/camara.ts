import type { Paso, Punto } from '../ejercicios/tipos.ts';
import { type Caja, anchoEtiqueta, cajaEtiqueta, cajas, ruta, tamanoPanel } from './geometria.ts';

/** Tamaño del escenario en píxeles y franjas reservadas a controles y leyenda. */
export interface Marco { w: number; h: number; arriba: number; abajo: number }
export interface Vista { x: number; y: number; w: number; h: number }
export interface Plan {
  vista: Vista;
  zoom: number;
  /** Las etiquetas crecen cuando la escena se ve muy pequeña. */
  escalaTexto: number;
  /** Paneles en píxeles de pantalla. */
  paneles: { id: string; caja: Caja; escala: number }[];
}

/** Tope de zoom: crece con el escenario para que en pantallas grandes la escena no quede perdida. */
const zoomMax = (w: number) => Math.min(1.8, Math.max(1.35, w / 600));
const ZOOM_MIN = 0.3;
const AIRE = 14;
/** Una toma se alarga a los pasos siguientes mientras ninguno pierda más de este zoom. */
const tolerancia = (w: number) => (w < ESTRECHO ? 0.62 : 0.75);
const ESTRECHO = 560;

export const chocan = (a: Caja, b: Caja) => a.x0 < b.x1 && a.x1 > b.x0 && a.y0 < b.y1 && a.y1 > b.y0;
const solape = (a: Caja, b: Caja) =>
  Math.max(0, Math.min(a.x1, b.x1) - Math.max(a.x0, b.x0)) * Math.max(0, Math.min(a.y1, b.y1) - Math.max(a.y0, b.y0));
const union = (cs: Caja[]): Caja => ({
  x0: Math.min(...cs.map((c) => c.x0)), y0: Math.min(...cs.map((c) => c.y0)),
  x1: Math.max(...cs.map((c) => c.x1)), y1: Math.max(...cs.map((c) => c.y1)),
});

/** Punto a una fracción `t` de una línea quebrada, con la pendiente de su tramo. */
function enCamino(ps: Punto[], t: number) {
  const largos = ps.slice(1).map((p, i) => Math.hypot(p[0] - ps[i]![0], p[1] - ps[i]![1]));
  let resto = t * largos.reduce((a, b) => a + b, 0);
  let i = 0;
  while (i < largos.length - 1 && resto > largos[i]!) resto -= largos[i++]!;
  const [a, b] = [ps[i]!, ps[i + 1]!];
  const k = largos[i] ? resto / largos[i]! : 0;
  return { x: a[0] + (b[0] - a[0]) * k, y: a[1] + (b[1] - a[1]) * k, baja: (b[1] - a[1]) * (b[0] - a[0]) > 0 };
}
/** Trocitos del enlace, para que ninguna etiqueta lo pise. */
const trozos = (ps: Punto[]): Caja[] => Array.from({ length: 25 }, (_, i) => {
  const { x, y } = enCamino(ps, i / 24);
  return { x0: x - 5, x1: x + 5, y0: y - 4, y1: y + 4 };
});

export interface Rotulo { x: number; y: number; lado: 1 | -1 }

/** Coloca las etiquetas de los mensajes junto a su enlace y devuelve todo lo que ocupa sitio en la escena. */
export function componer(paso: Paso, k = 1): { cajas: Caja[]; rotulos: Map<string, Rotulo> } {
  const ocupado = paso.piezas.filter((p) => p.tipo !== 'panel').flatMap((p) => cajas(p, k));
  const rutas = new Map(paso.enlaces.map((e) => [e.id, ruta(paso.piezas.find((p) => p.id === e.de)!, paso.piezas.find((p) => p.id === e.a)!, e.codo)]));
  const lineas = [...rutas.values()].flatMap(trozos);
  const rotulos = new Map<string, Rotulo>();
  for (const [id, camino] of rutas) {
    const textos = paso.mensajes.filter((m) => m.enlace === id && m.etiqueta).map((m) => m.etiqueta!);
    if (!textos.length) continue;
    const texto = textos.reduce((a, b) => (b.length > a.length ? b : a));
    const w = anchoEtiqueta(texto) * k;
    let mejor = { coste: Infinity, x: 0, y: 0, lado: 1 as 1 | -1, caja: ocupado[0]! };
    for (const [i, t] of [0.5, 0.4, 0.6, 0.3, 0.7, 0.2, 0.8].entries())
      for (const [lado, lejos] of [[1, 0], [-1, 0], [1, 14], [-1, 14], [1, 28], [-1, 28]] as const) {
        const p = enCamino(camino, t);
        // `lado` 1 es por debajo de la línea; la pastilla se aparta hacia donde la línea se aleja.
        const x = p.x + (w / 2) * lado * (p.baja ? -1 : 1);
        const y = p.y + (19 + lejos) * k * lado;
        const caja = cajaEtiqueta({ x, y, texto }, k);
        const coste = i * 3 + lejos + (lado < 0 ? 1 : 0) + ocupado.reduce((s, c) => s + solape(c, caja), 0) + lineas.reduce((s, c) => s + solape(c, caja), 0) * 2;
        if (coste < mejor.coste) mejor = { coste, x: p.x, y, lado: (lado * (p.baja ? -1 : 1)) as 1 | -1, caja };
      }
    rotulos.set(id, { x: mejor.x, y: mejor.y, lado: mejor.lado });
    ocupado.push(mejor.caja);
  }
  return { cajas: [...ocupado, ...lineas], rotulos };
}

const bajar = (z: number) => Math.floor(z * 20 + 1e-6) / 20;

/** Una sola toma válida para todos los pasos dados. */
function toma(pasos: Paso[], m: Marco): Omit<Plan, 'paneles'> & { hueco: (id: string, w: number, h: number) => Plan['paneles'][number] } {
  const paneles = pasos.flatMap((p) => p.piezas.filter((x) => x.tipo === 'panel').map((x) => tamanoPanel(x.titulo, x.lineas ?? [])));
  const panel = paneles.length ? { w: Math.max(...paneles.map((p) => p.w)), h: Math.max(...paneles.map((p) => p.h)) } : null;
  const estrecho = m.w < ESTRECHO;
  // En pantallas estrechas el panel va debajo de la escena; en anchas, en una esquina libre.
  const escala = panel ? Math.min(1, (m.w - 20) / panel.w) : 1;
  const abajo = m.abajo + (panel && estrecho ? panel.h * escala + 12 : 0);
  const util = { w: m.w - 2 * AIRE, h: m.h - m.arriba - abajo - 2 * AIRE };

  const probar = (k: number) => {
    const cs = pasos.flatMap((p) => componer(p, k).cajas);
    const b = union(cs);
    const tope = Math.max(ZOOM_MIN, bajar(Math.min(zoomMax(m.w), Math.min(util.w / (b.x1 - b.x0), util.h / (b.y1 - b.y0)))));
    const poner = (z: number, ax: number, ay: number): Vista => {
      const libre = { x: util.w - (b.x1 - b.x0) * z, y: util.h - (b.y1 - b.y0) * z };
      return { x: b.x0 - (AIRE + libre.x * ax) / z, y: b.y0 - (m.arriba + AIRE + libre.y * ay) / z, w: m.w / z, h: m.h / z };
    };
    if (!panel || estrecho) return { zoom: tope, vista: poner(tope, 0.5, 0.5), esquina: 'bl' };
    for (let z = tope; z >= ZOOM_MIN; z = Math.round((z - 0.05) * 100) / 100)
      for (const [ax, ay] of [[0.5, 0.5], [0.5, 0], [0.5, 1], [0, 0.5], [1, 0.5], [0, 0], [1, 0], [0, 1], [1, 1]] as const) {
        const vista = poner(z, ax, ay);
        for (const esquina of ['bl', 'br', 'tr', 'tl']) {
          const s = sitio(esquina, panel.w, panel.h);
          const mundo = { x0: vista.x + (s.x0 - 10) / z, x1: vista.x + (s.x1 + 10) / z, y0: vista.y + (s.y0 - 10) / z, y1: vista.y + (s.y1 + 10) / z };
          if (!cs.some((c) => chocan(c, mundo))) return { zoom: z, vista, esquina };
        }
      }
    return { zoom: ZOOM_MIN, vista: poner(ZOOM_MIN, 0.5, 0.5), esquina: 'bl' };
  };
  const sitio = (esquina: string, w: number, h: number): Caja => {
    const x0 = estrecho ? (m.w - w * escala) / 2 : esquina[1] === 'l' ? 12 : m.w - 12 - w * escala;
    const y0 = esquina[0] === 't' ? m.arriba + 4 : m.h - m.abajo - 4 - h * escala;
    return { x0, y0, x1: x0 + w * escala, y1: y0 + h * escala };
  };

  let k = 1;
  let r = probar(k);
  if (r.zoom < 0.95) {
    k = Math.min(1.55, Math.round((0.95 / r.zoom) * 20) / 20);
    r = probar(k);
  }
  return { ...r, escalaTexto: k, hueco: (id, w, h) => ({ id, caja: sitio(r.esquina, w, h), escala }) };
}

/** Encuadre de cada paso. La lección se divide en tomas largas: dentro de una, la cámara no se mueve. */
export function planificar(pasos: Paso[], m: Marco): Plan[] {
  const propios = pasos.map((p) => toma([p], m).zoom);
  const planes: Plan[] = [];
  for (let i = 0; i < pasos.length;) {
    let j = i + 1;
    let actual = toma(pasos.slice(i, j), m);
    while (j < pasos.length) {
      const larga = toma(pasos.slice(i, j + 1), m);
      if (larga.zoom < tolerancia(m.w) * Math.max(...propios.slice(i, j + 1))) break;
      actual = larga;
      j++;
    }
    for (; i < j; i++) {
      planes.push({
        vista: actual.vista, zoom: actual.zoom, escalaTexto: actual.escalaTexto,
        paneles: pasos[i]!.piezas.filter((p) => p.tipo === 'panel').map((p) => {
          const { w, h } = tamanoPanel(p.titulo, p.lineas ?? []);
          return actual.hueco(p.id, w, h);
        }),
      });
    }
  }
  return planes;
}
