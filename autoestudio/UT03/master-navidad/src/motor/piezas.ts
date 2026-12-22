import type { Mensaje, Paso, Pieza } from '../ejercicios/tipos.ts';
import type { Plan, Vista } from './camara.ts';
import { ICONOS, bloque, candado, escapar, linea, n, portatil, rack, rombo, silueta, sombra } from './dibujo.ts';
import { ALTO, ALTO_FICHA, ANCHO, type Etiqueta, MEDIA, TAMANO, anchoEtiqueta, cajaLista, etiquetas, iso, ruta, tamanoPanel } from './geometria.ts';

export function pastilla(e: Etiqueta, k = 1): string {
  const w = anchoEtiqueta(e.texto, e.icono);
  const izq = -w / 2;
  return `<g class="etiqueta ${e.clase}" data-clave="${e.clase}" transform="translate(${n(e.x)} ${n(e.y)}) scale(${k})"><rect class="canto" x="${n(izq)}" y="${-MEDIA + 2.4}" width="${n(w)}" height="${2 * MEDIA}" rx="${MEDIA}"/><rect class="fondo" x="${n(izq)}" y="${-MEDIA}" width="${n(w)}" height="${2 * MEDIA}" rx="${MEDIA}"/><g class="contenido">${e.icono ? `<g class="icono" transform="translate(${n(izq + 15)} 0)">${ICONOS[e.icono]}</g>` : ''}<text x="${e.icono ? 7.5 : 0}" y="3.700">${escapar(e.texto)}</text></g></g>`;
}

export const filas = (lineas: string[], y0: number, w: number, antes: string[] = lineas): string => lineas.map((l, i) => {
  const y = y0 + i * 19;
  const nueva = !antes.includes(l);
  return `<g class="fila${nueva ? ' fila--nueva' : ''}">${l.startsWith('▶') ? `<rect class="fila-activa" x="6" y="${y}" width="${n(w - 12)}" height="18" rx="5"/>` : ''}<text x="14" y="${y + 13}">${escapar(l)}</text></g>`;
}).join('');

/** Título repartido en dos líneas si no cabe en la cara del bloque. */
function rotulo(texto: string, y: number): string {
  if (texto.length <= 12 || !texto.includes(' ')) return `<text class="rotulo" y="${y + 4}">${escapar(texto)}</text>`;
  const palabras = texto.split(' ');
  let corte = 1;
  while (corte < palabras.length - 1 && palabras.slice(0, corte + 1).join(' ').length <= texto.length / 2 + 1) corte++;
  return `<text class="rotulo" y="${y - 3}">${escapar(palabras.slice(0, corte).join(' '))}</text><text class="rotulo" y="${y + 11}">${escapar(palabras.slice(corte).join(' '))}</text>`;
}

const ficha = (texto: string, i: number, clase = '') => {
  const z = TAMANO.pila.alto + i * ALTO_FICHA;
  return `<g class="ficha ${clase}" data-ficha="${escapar(texto)}">${bloque(0.36, ALTO_FICHA - 3, 'amarillo', z, 6)}<text class="ficha-texto" y="${n(-z + 0.36 * 2 * ALTO - (ALTO_FICHA - 3) / 2 - 1)}">${escapar(texto)}</text></g>`;
};

/** Cuerpo de la pieza, sin etiquetas y centrado en su punto del suelo. */
export function cuerpo(p: Pieza, antes?: Pieza): string {
  const { radio, alto } = TAMANO[p.tipo];
  const lineas = p.lineas ?? [];
  const tinte = `<path class="tinte" d="${silueta(radio, alto)}"/>`;
  switch (p.tipo) {
    case 'cliente':
      return sombra(radio, alto) + bloque(radio, alto, 'crema') + tinte + portatil(alto);
    case 'servidor':
      return sombra(radio, alto) + bloque(radio, alto, p.tono ?? 'azul') + tinte + rack(alto) + rotulo(p.titulo, -alto / 2 + 17);
    case 'hilo':
      return sombra(radio, alto) + bloque(radio, alto, 'verde', 0, 7) + tinte + `<path class="hebra" d="M-15 ${-alto}q3.750-7 7.500 0t7.500 0t7.500 0t7.500 0"/>`;
    case 'registro': {
      const rx = radio * 2 * ANCHO * 0.94;
      const ry = rx / 2;
      const lado = `M${n(-rx)} ${-alto}V0a${n(rx)} ${n(ry)} 0 0 0 ${n(2 * rx)} 0V${-alto}`;
      return `<ellipse class="sombra-suelo" cy="9" rx="${n(rx)}" ry="${n(ry)}"/><path d="${lado}z" fill="url(#g-cilindro)"/><ellipse class="cara" cy="${-alto}" rx="${n(rx)}" ry="${n(ry)}" fill="url(#g-violeta-tapa)"/><path class="filo" d="M${n(-rx)} ${-alto}a${n(rx)} ${n(ry)} 0 0 0 ${n(2 * rx)} 0" transform="translate(0 1.4)"/><path class="contorno" d="${lado}"/><ellipse class="contorno" cy="${-alto}" rx="${n(rx)}" ry="${n(ry)}"/>`
        + candado(0, -alto / 2 + 11, p.candado === 'cerrado');
    }
    case 'pila': {
      const previas = antes?.lineas ?? lineas;
      const salen = previas.map((l, i) => ({ l, i })).filter(({ l }) => !lineas.includes(l));
      return sombra(radio, alto) + bloque(radio, alto, 'crema', 0, 8)
        + lineas.map((l, i) => ficha(l, i, previas.includes(l) ? '' : 'ficha--entra')).join('')
        + salen.map(({ l, i }) => ficha(l, i, 'ficha--sale')).join('');
    }
    case 'panel':
      return '';
  }
}

/** Etiquetas de la pieza; van en una capa superior para que ningún bloque las tape. */
export function sobre(p: Pieza, k = 1, antes?: Pieza): string {
  const lista = p.tipo === 'registro' && p.lineas?.length
    ? (() => {
        const { x0, y0 } = cajaLista(p);
        const { w, h } = tamanoPanel('', p.lineas);
        return `<g class="etiqueta tarjeta" transform="translate(${n(x0)} ${y0}) scale(${k})"><rect class="canto" y="2.500" width="${n(w)}" height="${h}" rx="8"/><rect class="fondo" width="${n(w)}" height="${h}" rx="8"/>${filas(p.lineas, 8, w, antes?.lineas)}</g>`;
      })()
    : '';
  return etiquetas(p, k).map((e) => pastilla(e, k)).join('') + lista;
}

export function panel(p: Pieza, antes?: Pieza): string {
  const { w, h } = tamanoPanel(p.titulo, p.lineas ?? []);
  return `<rect class="canto" y="3" width="${n(w)}" height="${h}" rx="9"/><rect class="fondo" width="${n(w)}" height="${h}" rx="9"/><text class="tarjeta-titulo" x="14" y="19">${escapar(p.titulo)}</text><path class="raya" d="M12 27H${n(w - 12)}"/>${filas(p.lineas ?? [], 32, w, antes?.lineas)}`;
}

export const clasePieza = (p: Pieza) => `pieza pieza--${p.tipo} es-${p.estado ?? 'normal'}`;
export const halo = (p: Pieza) => (p.tipo === 'panel' ? '' : `<path class="halo" d="${rombo(TAMANO[p.tipo].radio + 0.17)}"/>`);
export const dibujarPieza = (p: Pieza): string => {
  const [x, y] = iso(p.en);
  return `<g data-pieza="${escapar(p.id)}" class="${clasePieza(p)}" transform="translate(${n(x)} ${n(y)})">${halo(p)}<g class="cuerpo">${cuerpo(p)}</g></g>`;
};
export const dibujarSobre = (p: Pieza, k = 1): string => {
  const [x, y] = iso(p.en);
  return `<g data-sobre="${escapar(p.id)}" class="es-${p.estado ?? 'normal'}" transform="translate(${n(x)} ${n(y)})">${sobre(p, k)}</g>`;
};
export const dibujarPanel = (p: Pieza, s: Plan['paneles'][number]): string =>
  `<g data-panel="${escapar(p.id)}" class="etiqueta tarjeta" style="transform:translate(${n(s.caja.x0)}px,${n(s.caja.y0)}px) scale(${n(s.escala)})">${panel(p)}</g>`;

/** De atrás hacia delante. */
export const enOrden = (ps: Pieza[]) =>
  ps.filter((p) => p.tipo !== 'panel').toSorted((a, b) => a.en[0] + a.en[1] - b.en[0] - b.en[1] || a.en[0] - b.en[0]);

export const trazo = (de: Pieza, a: Pieza, codo?: number) => linea(ruta(de, a, codo), 11);

export const dibujarPunto = (m: Mensaje): string =>
  `<g class="punto punto--${m.tipo}"><circle r="${m.tipo === 'conexion' ? 4 : 4.7}"/>${m.tipo === 'error' ? '<path d="M-1.900-1.900L1.900 1.900M1.900-1.900L-1.900 1.900"/>' : ''}</g>`;

const parada = (v: string, o: number) => `<stop offset="${o}" style="stop-color:var(--${v})"/>`;
const DEFS = `<defs>${['crema', 'azul', 'naranja', 'verde', 'violeta', 'amarillo', 'metal'].map((t) => `<linearGradient id="g-${t}-tapa" x1="0" y1="0" x2=".35" y2="1">${parada(`${t}-1`, 0)}${parada(`${t}-2`, 1)}</linearGradient><linearGradient id="g-${t}-lado" x1="0" y1="0" x2="0" y2="1">${parada(`${t}-3`, 0)}${parada(`${t}-4`, 1)}</linearGradient>`).join('')}
  <linearGradient id="g-cilindro">${parada('violeta-3', 0)}${parada('violeta-2', 0.28)}${parada('violeta-3', 0.6)}${parada('violeta-4', 1)}</linearGradient>
  <linearGradient id="g-pantalla" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#1c3a6b"/><stop offset="1" stop-color="#0f2145"/></linearGradient>
  <marker id="punta" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="10" markerHeight="10" markerUnits="userSpaceOnUse" orient="auto-start-reverse"><path d="M0 .800L9.500 5L0 9.200z" class="punta"/></marker>
  <marker id="punta-tenue" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="10" markerHeight="10" markerUnits="userSpaceOnUse" orient="auto-start-reverse"><path d="M0 .800L9.500 5L0 9.200z" class="punta punta--tenue"/></marker>
  <pattern id="rejilla" width="${ANCHO / 2}" height="${ALTO / 2}" patternUnits="userSpaceOnUse"><path d="M0 ${ALTO / 4}L${ANCHO / 4} 0L${ANCHO / 2} ${ALTO / 4}L${ANCHO / 4} ${ALTO / 2}Z" class="rejilla"/></pattern>
  <radialGradient id="g-foco"><stop offset=".35" stop-color="#fff"/><stop offset=".75" stop-color="#fff" stop-opacity=".35"/><stop offset="1" stop-color="#fff" stop-opacity="0"/></radialGradient>
  <mask id="foco" maskUnits="userSpaceOnUse" x="-6000" y="-6000" width="12000" height="12000"><ellipse class="foco" rx="1" ry="1" fill="url(#g-foco)"/></mask></defs>`;

export const ajusteHud = (v: Vista, zoom: number) => `translate(${n(v.x)} ${n(v.y)}) scale(${(1 / zoom).toFixed(5)})`;
export const ajusteFoco = (v: Vista) => `translate(${n(v.x + v.w / 2)} ${n(v.y + v.h / 2)}) scale(${n(v.w * 0.62)} ${n(Math.max(v.h * 0.62, v.w * 0.36))})`;

/** Interior del <svg> de un paso, ya colocado. */
export function dibujarEscena(p: Paso, plan: Plan): string {
  const pieza = (id: string) => p.piezas.find((x) => x.id === id)!;
  const orden = enOrden(p.piezas);
  return `${DEFS}
  <rect x="-6000" y="-6000" width="12000" height="12000" fill="url(#rejilla)" mask="url(#foco)"/>
  <g class="capa-suelo"></g>
  <g class="capa-enlaces">${p.enlaces.map((e) => `<path data-enlace="${escapar(e.id)}" class="enlace enlace--${e.estilo ?? 'solido'}" d="${trazo(pieza(e.de), pieza(e.a), e.codo)}"/>`).join('')}</g>
  <g class="capa-mensajes"></g>
  <g class="capa-piezas">${orden.map(dibujarPieza).join('')}</g>
  <g class="capa-sobre">${orden.map((x) => dibujarSobre(x, plan.escalaTexto)).join('')}</g>
  <g class="capa-hud" transform="${ajusteHud(plan.vista, plan.zoom)}">${plan.paneles.map((s) => dibujarPanel(pieza(s.id), s)).join('')}</g>`;
}
