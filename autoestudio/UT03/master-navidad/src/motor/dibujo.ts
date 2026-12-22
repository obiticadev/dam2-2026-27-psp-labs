import type { Punto } from '../ejercicios/tipos.ts';
import { iso } from './geometria.ts';

export const n = (v: number) => Math.round(v * 100) / 100;
export const escapar = (s: string) => s.replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;').replaceAll('"', '&quot;');

/** Línea quebrada con los codos redondeados. */
export function linea(ps: Punto[], r: number): string {
  return ps.map((p, i) => {
    if (!i || i === ps.length - 1) return `${i ? 'L' : 'M'}${n(p[0])} ${n(p[1])}`;
    const [a, b] = [hacia(p, ps[i - 1]!, r), hacia(p, ps[i + 1]!, r)];
    return `L${n(a[0])} ${n(a[1])}Q${n(p[0])} ${n(p[1])} ${n(b[0])} ${n(b[1])}`;
  }).join('');
}
function hacia(a: Punto, b: Punto, r: number): Punto {
  const d = Math.hypot(b[0] - a[0], b[1] - a[1]) || 1;
  const k = Math.min(r, d / 2) / d;
  return [a[0] + (b[0] - a[0]) * k, a[1] + (b[1] - a[1]) * k];
}
/** Polígono con las esquinas redondeadas `r` píxeles. */
export const redondo = (ps: Punto[], r: number): string => ps.map((p, i) => {
  const a = hacia(p, ps.at(i - 1)!, r);
  const b = hacia(p, ps[(i + 1) % ps.length]!, r);
  return `${i ? 'L' : 'M'}${n(a[0])} ${n(a[1])}Q${n(p[0])} ${n(p[1])} ${n(b[0])} ${n(b[1])}`;
}).join('') + 'Z';
const recto = (ps: Punto[]) => `M${ps.map((p) => `${n(p[0])} ${n(p[1])}`).join('L')}Z`;

/** Esquinas de un prisma centrado, entre las alturas z0 y z1. */
function prisma(rx: number, ry: number, z0: number, z1: number, cx = 0, cy = 0) {
  const e = (x: number, y: number, z: number) => iso([cx + x * rx, cy + y * ry], z);
  return {
    tapa: [e(-1, -1, z1), e(1, -1, z1), e(1, 1, z1), e(-1, 1, z1)] as Punto[],
    derecha: [e(1, 1, z1), e(1, -1, z1), e(1, -1, z0), e(1, 1, z0)] as Punto[],
    silueta: [e(-1, -1, z1), e(1, -1, z1), e(1, -1, z0), e(1, 1, z0), e(-1, 1, z0), e(-1, 1, z1)] as Punto[],
    canto: [e(-0.8, 1, z1), e(1, 1, z1), e(1, -0.8, z1)] as Punto[],
  };
}

/** Bloque con luz: cara lateral, sombra propia, tapa, brillo y filo iluminado. */
export function bloque(radio: number, alto: number, tono: string, base = 0, r = 9): string {
  const c = prisma(radio, radio, base, base + alto);
  const silueta = redondo(c.silueta, r);
  const brillo = prisma(radio * 0.8, radio * 0.8, 0, base + alto).tapa;
  const filo = linea(c.canto, r);
  return `<path class="cara" d="${silueta}" fill="url(#g-${tono}-lado)"/>
    <path class="umbria" d="${redondo(c.derecha, r * 0.8)}"/>
    <path class="cara" d="${redondo(c.tapa, r)}" fill="url(#g-${tono}-tapa)"/>
    <path class="brillo" d="${redondo(brillo, r)}"/>
    <path class="filo" d="${filo}" transform="translate(0 1.3)"/>
    <path class="contorno" d="${silueta}"/>`;
}
export const sombra = (radio: number, alto: number) =>
  `<path class="sombra-suelo" d="${redondo(prisma(radio, radio, 0, alto * 0.5).silueta, 9)}" transform="translate(0 9)"/>`;
export const rombo = (radio: number) => redondo(prisma(radio, radio, 0, 0).tapa, 7);
export const silueta = (radio: number, alto: number) => redondo(prisma(radio, radio, 0, alto).silueta, 9);

/** Portátil con teclado, bisagra y una consola encendida. */
export function portatil(z: number): string {
  const p = (x: number, y: number, h = 0) => iso([x, y], z + h);
  const G = 4.5;
  const base = prisma(0.4, 0.29, z, z + G, 0, 0.04);
  // Punto de la pantalla: u de izquierda a derecha, v de abajo arriba; se inclina hacia atrás.
  const s = (u: number, v: number): Punto => p(-0.39 + u * 0.78, -0.24 - v * 0.13, G + 1 + v * 47);
  const cuadro = (u0: number, u1: number, v0: number, v1: number) => [s(u0, v1), s(u1, v1), s(u1, v0), s(u0, v0)];
  let teclas = '';
  for (let f = 0; f < 4; f++) for (let c = 0; c < 9; c++) {
    const x = -0.325 + c * 0.0735;
    const y = -0.15 + f * 0.072;
    teclas += recto([p(x, y, G), p(x + 0.058, y, G), p(x + 0.058, y + 0.053, G), p(x, y + 0.053, G)]);
  }
  const renglon = (u0: number, u1: number, v: number, clase: string) => `<path class="${clase}" d="${recto(cuadro(u0, u1, v, v + 0.055))}"/>`;
  return `<path class="objeto-sombra" d="${redondo(prisma(0.44, 0.33, z, z, 0.02, 0.07).tapa, 8)}"/>
    <path d="${redondo(base.silueta, 5)}" fill="url(#g-metal-lado)"/>
    <path d="${redondo(base.tapa, 5)}" fill="url(#g-metal-tapa)"/>
    <path class="hueco" d="${redondo([p(-0.35, -0.175, G), p(0.35, -0.175, G), p(0.35, 0.14, G), p(-0.35, 0.14, G)], 2)}"/>
    <path class="teclas" d="${teclas}"/>
    <path class="tactil" d="${redondo([p(-0.12, 0.175, G), p(0.12, 0.175, G), p(0.12, 0.29, G), p(-0.12, 0.29, G)], 2)}"/>
    <path class="filo filo--fino" d="${linea(base.canto, 5)}" transform="translate(0 .7)"/>
    <path class="borde-metal" d="${redondo(base.silueta, 5)}"/>
    <path d="${redondo(cuadro(0, 1, 0, 1).map(([x, y]) => [x + 2.6, y + 0.6] as Punto), 5)}" fill="url(#g-metal-lado)"/>
    <path d="${redondo(cuadro(0, 1, 0, 1), 5)}" fill="url(#g-metal-tapa)"/>
    <path class="borde-metal" d="${redondo(cuadro(0, 1, 0, 1), 5)}"/>
    <path d="${redondo(cuadro(0.05, 0.95, 0.08, 0.94), 3)}" fill="url(#g-pantalla)"/>
    ${renglon(0.13, 0.2, 0.76, 'texto-a')}${renglon(0.25, 0.62, 0.76, 'texto-b')}${renglon(0.13, 0.2, 0.61, 'texto-a')}${renglon(0.25, 0.8, 0.61, 'texto-c')}${renglon(0.13, 0.2, 0.46, 'texto-a')}${renglon(0.25, 0.33, 0.46, 'texto-b parpadeo')}
    <path class="reflejo" d="${recto([s(0.62, 0.94), s(0.95, 0.94), s(0.95, 0.45)])}"/>`;
}

/** Dos unidades de servidor apiladas, con frontal oscuro y luces. */
export function rack(z: number): string {
  const unidad = (h: number, i: number) => {
    const c = prisma(0.25, 0.25, z + h, z + h + 12);
    const f = (u: number, v: number) => iso([-0.25 + u * 0.5, 0.25], z + h + v * 12);
    const d = (u: number, v: number) => iso([0.25, 0.25 - u * 0.5], z + h + v * 12);
    return `<path d="${redondo(c.silueta, 4)}" fill="url(#g-metal-lado)"/><path class="umbria" d="${redondo(c.derecha, 3)}"/><path d="${redondo(c.tapa, 4)}" fill="url(#g-metal-tapa)"/>
      <path d="${redondo([f(0.08, 0.82), f(0.94, 0.82), f(0.94, 0.2), f(0.08, 0.2)], 1.6)}" fill="url(#g-pantalla)"/>
      ${[0.6, 0.72, 0.84].map((u, j) => { const [x, y] = f(u, 0.5); return `<circle class="led led--${(i + j) % 3}" cx="${n(x)}" cy="${n(y)}" r="1.25"/>`; }).join('')}
      <path class="rejillas" d="${[0.3, 0.45, 0.6].map((v) => `M${d(0.3, v).map(n).join(' ')}L${d(0.75, v).map(n).join(' ')}`).join('')}"/>
      <path class="filo filo--fino" d="${linea(c.canto, 4)}" transform="translate(0 .7)"/><path class="borde-metal" d="${redondo(c.silueta, 4)}"/>`;
  };
  return `<path class="objeto-sombra" d="${redondo(prisma(0.29, 0.29, z, z, 0.02, 0.02).tapa, 6)}"/>${unidad(0, 0)}${unidad(14, 1)}`;
}

export const candado = (x: number, y: number, cerrado: boolean): string =>
  `<g class="candado ${cerrado ? 'candado--cerrado' : 'candado--abierto'}" transform="translate(${n(x)} ${n(y)})"><path class="arco" d="M-5 -1V-6.500a5 5 0 0 1 10 0V${cerrado ? '-1' : '-5'}"${cerrado ? '' : ' transform="translate(0 -3)"'}/><rect x="-8.500" y="-2" width="17" height="13" rx="3"/><path class="filo filo--fino" d="M-6 -.6H6"/><path class="ojo" d="M0 3V6.200"/></g>`;

/** Iconos de 12×12 para las etiquetas, centrados en el origen. */
export const ICONOS = {
  usuario: '<circle cy="-2.600" r="2.500"/><path d="M-4.600 5.200V4a3.400 3.400 0 0 1 3.400-3.200h2.400A3.400 3.400 0 0 1 4.600 4v1.200z"/>',
  enchufe: '<path d="M-3.800-1.400h7.600v1.600a3.800 3.800 0 0 1-2.900 3.700V5.600h-1.800V3.900A3.800 3.800 0 0 1-3.800.2zM-2.700-5.200h1.500v3h-1.500zM1.200-5.200h1.500v3H1.200z"/>',
  reloj: '<path d="M-3.600-5.200h7.200v1.300C3.600-1.900 1.500-1 1 0c.5 1 2.600 1.900 2.600 3.900v1.300h-7.200V3.900C-3.600 1.900-1.500 1-1 0c-.5-1-2.600-1.900-2.600-3.900z"/>',
  alerta: '<path fill-rule="evenodd" d="M0-5.200L5.600 4.600H-5.600zM-.7-1.900V1.500H.7V-1.900zM-.7 2.300V3.600H.7V2.300z"/>',
  hebra: '<path class="i-linea" d="M-5 0q1.700-4.500 3.300 0t3.300 0t3.300 0"/>',
  pila: '<path d="M0-5L5.200-2.300L0 .4L-5.200-2.300zM-5.200.3L0 3L5.200.3V1.900L0 4.600L-5.200 1.900z"/>',
  datos: '<path d="M-4.300-3.400C-4.300-5.900 4.300-5.900 4.300-3.400V3.400C4.300 5.900-4.300 5.900-4.300 3.400zM-4.300-2.200v1.300C-4.300 1 4.300 1 4.300-.9V-2.200C4.300-.5-4.300-.5-4.300-2.200z"/>',
  ok: '<path class="i-linea" d="M-4 .4L-1.200 3.200L4.200-3"/>',
} as const;
