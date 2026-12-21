import type { Mensaje, Paso } from '../ejercicios/tipos.ts';
import { diferencia } from './diferencia.ts';
import { encuadre } from './geometria.ts';
import { clasePieza, dentro, dibujarEnlace, dibujarPieza, dibujarPunto, enOrden, pastilla, posicion } from './piezas.ts';
import { type Fase, faseMensaje } from './tiempo.ts';

type Vista = ReturnType<typeof encuadre>;
interface Punto { m: Mensaje; g: SVGGElement; camino: SVGPathElement; largo: number; fase: Fase['fase'] }

const CAMARA = 0.6;
const curva = (k: number) => (k < 0.5 ? 4 * k ** 3 : 1 - (-2 * k + 2) ** 3 / 2);

export class Escenario {
  #svg: SVGSVGElement;
  #reducido: boolean;
  #paso: Paso | null = null;
  #puntos: Punto[] = [];
  #t = 0;
  #antes = 0;
  #pausado = false;
  #vista: Vista | null = null;
  #camara: { de: Vista; a: Vista; t: number } | null = null;

  /** `svg` ya contiene la escena de dibujarEscena(). */
  constructor(svg: SVGSVGElement, { reducido }: { reducido: boolean }) {
    this.#svg = svg;
    this.#reducido = reducido;
    svg.classList.toggle('es-reducido', reducido);
    const bucle = (ahora: number) => {
      // Tras una pestaña oculta, el reloj no salta.
      const dt = Math.min(0.05, Math.max(0, (ahora - this.#antes) / 1000));
      this.#antes = ahora;
      this.#avanzar(dt);
      requestAnimationFrame(bucle);
    };
    requestAnimationFrame(bucle);
  }

  get pausado() { return this.#pausado; }

  pausar(si: boolean) {
    this.#pausado = si;
    this.#svg.classList.toggle('es-pausa', si);
  }

  repetir() {
    this.pausar(false);
    if (this.#paso) this.#trafico(this.#paso);
  }

  ir(paso: Paso, animar: boolean) {
    animar &&= !this.#reducido;
    const capa = this.#capa('piezas');
    capa.querySelectorAll('.sale').forEach((g) => g.remove());

    const antes = this.#paso?.piezas ?? [];
    const { entran, salen } = diferencia(antes, paso.piezas);
    const buscar = (id: string) => [...capa.children].find((g) => (g as SVGElement).dataset.pieza === id) as SVGGElement | undefined;
    if (!this.#paso) capa.replaceChildren();

    for (const id of salen) {
      const g = buscar(id);
      if (!animar) g?.remove();
      else if (g) {
        g.classList.add('sale');
        delete g.dataset.pieza;
        setTimeout(() => g.remove(), 300);
      }
    }
    this.#svg.classList.toggle('sin-transicion', !animar);
    const nuevas = new Set(entran);
    let previa: Element | null = null;
    for (const p of enOrden(paso.piezas)) {
      let g = buscar(p.id);
      if (!g) {
        g = this.#crear(dibujarPieza(p));
        if (animar && nuevas.has(p.id)) g.classList.add('entra');
      } else {
        const contenido = dentro(p);
        if (g.dataset.dibujo !== contenido) g.innerHTML = contenido;
        g.setAttribute('class', clasePieza(p));
        g.setAttribute('style', posicion(p));
      }
      g.dataset.dibujo = dentro(p);
      const sitio: Element | null = previa ? previa.nextElementSibling : capa.firstElementChild;
      if (sitio !== g) capa.insertBefore(g, sitio);
      previa = g;
    }

    const viejos = new Set(this.#paso?.enlaces.map((e) => e.id));
    this.#capa('enlaces').innerHTML = paso.enlaces.map((e) => dibujarEnlace(e, paso.piezas)).join('');
    if (animar) for (const e of this.#capa('enlaces').children) e.classList.toggle('entra', !viejos.has((e as SVGElement).dataset.enlace!));

    const destino = encuadre(paso.piezas);
    if (animar && this.#vista) this.#camara = { de: this.#vista, a: destino, t: 0 };
    else {
      this.#camara = null;
      this.#ver(destino);
    }
    this.#paso = paso;
    this.#trafico(paso);
  }

  #capa(nombre: string) { return this.#svg.querySelector(`.capa-${nombre}`)!; }

  #crear(svg: string): SVGGElement {
    const g = document.createElementNS('http://www.w3.org/2000/svg', 'g');
    g.innerHTML = svg;
    return g.firstElementChild as SVGGElement;
  }

  #ver(v: Vista) {
    this.#vista = v;
    this.#svg.setAttribute('viewBox', `${v.x} ${v.y} ${v.w} ${v.h}`);
  }

  #trafico(paso: Paso) {
    const capa = this.#capa('mensajes');
    capa.replaceChildren();
    this.#t = 0;
    const camino = (m: Mensaje) => [...this.#capa('enlaces').children].find((e) => (e as SVGElement).dataset.enlace === m.enlace) as SVGPathElement;

    if (this.#reducido) {
      this.#puntos = [];
      const usados = new Map<string, number>();
      paso.mensajes.toSorted((a, b) => a.inicio - b.inicio).forEach((m, i) => {
        const c = camino(m);
        const fila = usados.get(m.enlace) ?? 0;
        usados.set(m.enlace, fila + 1);
        const { x, y } = c.getPointAtLength(c.getTotalLength() / 2);
        const flecha = m.falla ? '×' : m.sentido === 'ida' ? '→' : '←';
        capa.append(this.#crear(pastilla(x, y + fila * 28, `${i + 1} ${flecha} ${m.etiqueta ?? m.tipo}`, `dato punto--${m.tipo}`)));
      });
      return;
    }
    this.#puntos = paso.mensajes.map((m) => {
      const g = this.#crear(dibujarPunto(m));
      g.style.display = 'none';
      capa.append(g);
      const c = camino(m);
      return { m, g, camino: c, largo: c.getTotalLength(), fase: 'oculto' };
    });
  }

  #avanzar(dt: number) {
    if (this.#camara) {
      const c = this.#camara;
      c.t += dt;
      const k = curva(Math.min(1, c.t / CAMARA));
      const entre = (campo: keyof Vista) => c.de[campo] + (c.a[campo] - c.de[campo]) * k;
      this.#ver({ x: entre('x'), y: entre('y'), w: entre('w'), h: entre('h') });
      if (c.t >= CAMARA) this.#camara = null;
    }
    if (this.#pausado || !this.#paso) return;
    this.#t += dt;
    for (const p of this.#puntos) {
      const { fase, avance } = faseMensaje(p.m, this.#t, this.#paso.ciclo);
      const visible = fase === 'viaja' || fase === 'retenido';
      const k = p.m.sentido === 'ida' ? avance : 1 - avance;
      const { x, y } = p.camino.getPointAtLength(p.largo * k);
      p.g.style.display = visible ? '' : 'none';
      p.g.setAttribute('transform', `translate(${x.toFixed(1)} ${y.toFixed(1)})`);
      p.g.classList.toggle('espera', fase === 'retenido');
      if (p.fase === 'viaja' && fase !== 'viaja') this.#efecto(x, y, p.m.falla ? 'fallo' : 'llega');
      p.fase = fase;
    }
  }

  #efecto(x: number, y: number, clase: 'fallo' | 'llega') {
    const g = this.#crear(`<g transform="translate(${x} ${y})"><g class="efecto efecto--${clase}"><circle r="9"/>${clase === 'fallo' ? '<path d="M-4 -4L4 4M4 -4L-4 4"/>' : ''}</g></g>`);
    this.#capa('mensajes').append(g);
    g.addEventListener('animationend', () => g.remove());
  }
}
