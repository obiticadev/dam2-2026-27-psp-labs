import type { Enlace, Mensaje, Paso, Pieza, Punto } from '../ejercicios/tipos.ts';
import { ALTO_FICHA, CELDA, TAMANO, ancho, anchoTarjeta, iso, ruta } from './geometria.ts';

const escapar = (s: string) => s.replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;');
const n = (v: number) => Math.round(v * 10) / 10;
const pts = (ps: Punto[]) => ps.map(([x, y]) => `${n(x)},${n(y)}`).join(' ');

/** Polígono con las esquinas redondeadas `r` píxeles. */
function redondo(ps: Punto[], r: number): string {
  const hacia = (a: Punto, b: Punto): Punto => {
    const d = Math.hypot(b[0] - a[0], b[1] - a[1]);
    const k = Math.min(r, d / 2) / d;
    return [a[0] + (b[0] - a[0]) * k, a[1] + (b[1] - a[1]) * k];
  };
  return ps.map((p, i) => {
    const antes = hacia(p, ps.at(i - 1)!);
    const luego = hacia(p, ps[(i + 1) % ps.length]!);
    return `${i ? 'L' : 'M'}${n(antes[0])} ${n(antes[1])}Q${n(p[0])} ${n(p[1])} ${n(luego[0])} ${n(luego[1])}`;
  }).join('') + 'Z';
}

/** Bloque isométrico apoyado en `base`, con tres caras y contorno. */
function bloque(radio: number, alto: number, tono: string, base = 0, r = 12): string {
  const e = (x: number, y: number, z: number) => iso([x * radio, y * radio], z + base);
  const arriba = alto;
  const contorno = [e(-1, -1, arriba), e(1, -1, arriba), e(1, -1, 0), e(1, 1, 0), e(-1, 1, 0), e(-1, 1, arriba)];
  return `<g class="tono-${tono}">
    <path class="cara-izq" d="${redondo(contorno, r)}"/>
    <path class="cara-der" d="${redondo([e(1, 1, arriba), e(1, -1, arriba), e(1, -1, 0), e(1, 1, 0)], r * 0.7)}"/>
    <path class="cara-top" d="${redondo([e(-1, -1, arriba), e(1, -1, arriba), e(1, 1, arriba), e(-1, 1, arriba)], r)}"/>
    <path class="contorno" d="${redondo(contorno, r)}"/></g>`;
}

export function pastilla(x: number, y: number, texto: string, clase = ''): string {
  const w = ancho(texto);
  return `<g class="etiqueta ${clase}" transform="translate(${n(x)} ${n(y)})"><rect class="sombra" x="${n(-w / 2 + 1.5)}" y="-10" width="${n(w)}" height="25" rx="12.5"/><rect x="${n(-w / 2)}" y="-13" width="${n(w)}" height="25" rx="12.5"/><text y="4">${escapar(texto)}</text></g>`;
}

function tarjeta(x: number, y: number, titulo: string, lineas: string[]): string {
  const w = anchoTarjeta(titulo, lineas);
  const cabecera = titulo ? 30 : 8;
  const h = cabecera + 8 + lineas.length * 20;
  const filas = lineas.map((l, i) => {
    const alto = cabecera + i * 20;
    const activa = l.startsWith('▶');
    return `${activa ? `<rect class="fila-activa" x="6" y="${alto}" width="${n(w - 12)}" height="20" rx="5"/>` : ''}<text x="14" y="${alto + 14}">${escapar(l)}</text>`;
  }).join('');
  return `<g class="etiqueta tarjeta" transform="translate(${n(x)} ${n(y)})"><rect class="sombra" x="2" y="3" width="${n(w)}" height="${h}" rx="9"/><rect width="${n(w)}" height="${h}" rx="9"/>${titulo ? `<text class="tarjeta-titulo" x="14" y="19">${escapar(titulo)}</text><path class="raya" d="M10 27H${n(w - 10)}"/>` : ''}${filas}</g>`;
}

/** Título repartido en dos líneas si no cabe en la cara del bloque. */
function rotulo(texto: string, y: number): string {
  if (texto.length <= 13 || !texto.includes(' ')) return `<text class="rotulo" y="${y + 4}">${escapar(texto)}</text>`;
  const palabras = texto.split(' ');
  let corte = 1;
  while (corte < palabras.length - 1 && palabras.slice(0, corte + 1).join(' ').length <= texto.length / 2 + 1) corte++;
  return `<text class="rotulo" y="${y - 4}">${escapar(palabras.slice(0, corte).join(' '))}</text><text class="rotulo" y="${y + 12}">${escapar(palabras.slice(corte).join(' '))}</text>`;
}

function portatil(z: number): string {
  const p = (x: number, y: number, h = 0) => iso([x, y], z + h);
  const pantalla = (m: number): Punto[] => [p(-0.36 + m, -0.24 - m * 0.3, 4 + m * 60), p(0.36 - m, -0.24 - m * 0.3, 4 + m * 60), p(0.36 - m, -0.42 + m * 0.3, 52 - m * 60), p(-0.36 + m, -0.42 + m * 0.3, 52 - m * 60)];
  const [cx, cy] = p(-0.08, -0.33, 30);
  return `<g class="portatil">
    <path class="metal-canto" d="${redondo([p(-0.36, -0.24, 4), p(0.36, -0.24, 4), p(0.36, -0.24), p(0.36, 0.3), p(-0.36, 0.3), p(-0.36, 0.3, 4)], 4)}"/>
    <path class="metal" d="${redondo([p(-0.36, -0.24, 4), p(0.36, -0.24, 4), p(0.36, 0.3, 4), p(-0.36, 0.3, 4)], 4)}"/>
    <polygon class="teclas" points="${pts([p(-0.28, -0.17, 4), p(0.28, -0.17, 4), p(0.28, 0.08, 4), p(-0.28, 0.08, 4)])}"/>
    <polygon class="tactil" points="${pts([p(-0.1, 0.13, 4), p(0.1, 0.13, 4), p(0.1, 0.25, 4), p(-0.1, 0.25, 4)])}"/>
    <path class="metal" d="${redondo(pantalla(0), 5)}"/>
    <path class="pantalla" d="${redondo(pantalla(0.05), 3)}"/>
    <path class="cursor" d="M${n(cx - 8)} ${n(cy - 5)}l7 8l-7 1m11 5l10 5.5"/></g>`;
}

function rack(z: number): string {
  const piso = (h: number) => {
    const [x, y] = iso([-0.12, 0.27], z + h + 5);
    return `<g class="rack">${bloque(0.27, 11, 'rack', z + h, 4)}</g>` + [0, 1, 2].map((i) => `<circle class="led led--${i}" cx="${n(x + i * 6)}" cy="${n(y + i * 3.5)}" r="1.7"/>`).join('');
  };
  return piso(0) + piso(15);
}

function candado(x: number, y: number, cerrado: boolean): string {
  return `<g class="candado ${cerrado ? 'candado--cerrado' : 'candado--abierto'}" transform="translate(${n(x)} ${n(y)})"><path class="arco" d="${cerrado ? 'M-6 -2V-8a6 6 0 0 1 12 0V-2' : 'M-6 -2V-12a6 6 0 0 1 12 0'}"/><rect x="-10" y="-3" width="20" height="15" rx="3.5"/><path class="ojo" d="M0 2.5V6.5"/></g>`;
}

function interior(p: Pieza): string {
  const { radio, alto } = TAMANO[p.tipo];
  const suelo = radio * CELDA;
  const lineas = p.lineas ?? [];
  const debajo = pastilla(0, suelo + 22, p.titulo, 'nombre');
  const encima = (y: number) => {
    const texto = p.puerto ? `:${p.puerto}${p.etiqueta ? ` · ${p.etiqueta}` : ''}` : p.etiqueta;
    return texto ? pastilla(0, y, texto, p.puerto ? 'puerto' : 'nota') : '';
  };
  const sombra = `<ellipse class="sombra-suelo" cy="${n(suelo * 0.35)}" rx="${n(suelo * 2)}" ry="${n(suelo * 1.05)}"/>`;

  switch (p.tipo) {
    case 'cliente':
      return sombra + bloque(radio, alto, 'crema') + portatil(alto) + debajo + encima(-alto - 84);
    case 'servidor':
      return sombra + bloque(radio, alto, p.tono ?? 'azul') + rack(alto) + rotulo(p.titulo, -alto / 2 + 22) + encima(-alto - suelo - 18);
    case 'hilo': {
      const [x, y] = iso([0, 0], alto);
      return sombra + bloque(radio, alto, 'verde', 0, 8) + `<path class="hebra" d="M${x - 17} ${y}q4.5 -9 9 0t9 0t9 0t9 0"/>` + debajo + encima(-alto - suelo - 18);
    }
    case 'registro': {
      const rx = suelo * 1.35;
      const ry = suelo * 0.68;
      return `${sombra}<g class="tono-violeta"><path class="cara-izq" d="M${-rx} ${-alto}V0a${rx} ${ry} 0 0 0 ${2 * rx} 0V${-alto}z"/><path class="contorno" d="M${-rx} ${-alto}V0a${rx} ${ry} 0 0 0 ${2 * rx} 0V${-alto}"/><ellipse class="cara-top borde" cy="${-alto}" rx="${rx}" ry="${ry}"/></g>`
        + candado(0, -alto / 2 + 14, p.candado === 'cerrado') + debajo + encima(-alto - ry - 20)
        + (lineas.length ? tarjeta(radio * 2 * 0.866 * CELDA + 8, -alto - 10, '', lineas) : '');
    }
    case 'pila':
      return sombra + bloque(radio, alto, 'crema', 0, 8) + lineas.map((l, i) => {
        const z = alto + i * ALTO_FICHA;
        const [x, y] = iso([0, 0.36], z + 8);
        return `${bloque(0.36, ALTO_FICHA - 4, 'amarillo', z, 6)}<text class="ficha-texto" x="${n(x + 22)}" y="${n(y + 7)}">${escapar(l)}</text>`;
      }).join('') + debajo + encima(-alto - lineas.length * ALTO_FICHA - suelo - 12);
    case 'panel': {
      const h = 38 + lineas.length * 20;
      return tarjeta(-anchoTarjeta(p.titulo, lineas) / 2, -h / 2, p.titulo, lineas);
    }
  }
}

export const posicion = (p: Pieza) => {
  const [x, y] = iso(p.en);
  return `transform:translate(${n(x)}px,${n(y)}px)`;
};
export const clasePieza = (p: Pieza) => `pieza pieza--${p.tipo} es-${p.estado ?? 'normal'}`;
export const dentro = (p: Pieza) => `<g class="cuerpo">${interior(p)}</g>`;

export const dibujarPieza = (p: Pieza): string =>
  `<g data-pieza="${escapar(p.id)}" class="${clasePieza(p)}" style="${posicion(p)}">${dentro(p)}</g>`;

/** De atrás hacia delante; los paneles, siempre encima. */
export const enOrden = (ps: Pieza[]) =>
  ps.toSorted((a, b) => Number(a.tipo === 'panel') - Number(b.tipo === 'panel') || a.en[0] + a.en[1] - b.en[0] - b.en[1]);

export function dibujarEnlace(e: Enlace, piezas: Pieza[]): string {
  const de = piezas.find((p) => p.id === e.de)!;
  const a = piezas.find((p) => p.id === e.a)!;
  const camino = ruta(de, a);
  const d = camino.length === 3
    ? (() => {
        const [p, q, r] = camino as [Punto, Punto, Punto];
        const cerca = (o: Punto): Punto => {
          const l = Math.hypot(o[0] - q[0], o[1] - q[1]) || 1;
          const k = Math.min(14, l / 2) / l;
          return [q[0] + (o[0] - q[0]) * k, q[1] + (o[1] - q[1]) * k];
        };
        const [s, t] = [cerca(p), cerca(r)];
        return `M${n(p[0])} ${n(p[1])}L${n(s[0])} ${n(s[1])}Q${n(q[0])} ${n(q[1])} ${n(t[0])} ${n(t[1])}L${n(r[0])} ${n(r[1])}`;
      })()
    : `M${n(camino[0]![0])} ${n(camino[0]![1])}L${n(camino[1]![0])} ${n(camino[1]![1])}`;
  return `<path data-enlace="${escapar(e.id)}" class="enlace enlace--${e.estilo ?? 'solido'}" d="${d}" marker-start="url(#punta)" marker-end="url(#punta)"/>`;
}

export const dibujarPunto = (m: Mensaje): string =>
  `<g class="punto punto--${m.tipo}"><circle r="6.5"/>${m.tipo === 'error' ? '<path d="M-2.6 -2.6L2.6 2.6M2.6 -2.6L-2.6 2.6"/>' : ''}${m.etiqueta ? pastilla(0, -24, m.etiqueta, 'dato') : ''}</g>`;

const cara = (tono: string) => ['top', 'izq', 'der'].map((c) =>
  `<linearGradient id="g-${tono}-${c}" x1="0" y1="0" x2="${c === 'top' ? 0.4 : 0}" y2="1"><stop offset="0" style="stop-color:var(--${tono}-${c}-1)"/><stop offset="1" style="stop-color:var(--${tono}-${c}-2)"/></linearGradient>`).join('');

const DEFS = `<defs>${['crema', 'azul', 'naranja', 'verde', 'violeta', 'amarillo', 'rack'].map(cara).join('')}
  <marker id="punta" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse"><path d="M0 1L9 5L0 9z" class="punta"/></marker>
  <pattern id="rejilla" width="${CELDA / 2}" height="${CELDA / 2}" patternUnits="userSpaceOnUse" patternTransform="matrix(.866 .5 -.866 .5 0 0)"><path d="M${CELDA / 2} 0H0V${CELDA / 2}" class="rejilla"/></pattern></defs>`;

/** Interior del <svg>: suelo, enlaces, piezas y capa de mensajes. */
export const dibujarEscena = (p: Paso): string => `${DEFS}
  <rect class="suelo" x="-3000" y="-3000" width="6000" height="6000" fill="url(#rejilla)"/>
  <g class="capa-enlaces">${p.enlaces.map((e) => dibujarEnlace(e, p.piezas)).join('')}</g>
  <g class="capa-piezas">${enOrden(p.piezas).map(dibujarPieza).join('')}</g>
  <g class="capa-mensajes"></g>`;

