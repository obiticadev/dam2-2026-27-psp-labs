import type { Enlace, Mensaje, Paso, Pieza, Punto } from '../ejercicios/tipos.ts';
import { type Marco, type Plan, type Vista, componer, planificar } from './camara.ts';
import { diferencia } from './diferencia.ts';
import { rombo } from './dibujo.ts';
import { TAMANO, anchoEtiqueta, iso } from './geometria.ts';
import { ajusteFoco, ajusteHud, clasePieza, cuerpo, dibujarPanel, dibujarPieza, dibujarPunto, dibujarSobre, enOrden, panel, pastilla, sobre, trazo } from './piezas.ts';
import { type Fase, faseMensaje } from './tiempo.ts';

/** Coreografía de un cambio de paso, en segundos: salir → moverse → caer → trazar → tráfico. */
const SALE = 0.33;
const MUEVE = 0.7;
const ENTRA = 0.57;
const TURNO = 0.095;
const TRAZA = 0.48;
const AJUSTE = 0.36;

const limitar = (v: number, a = 0, b = 1) => Math.max(a, Math.min(b, v));
const mezcla = (a: number, b: number, k: number) => a + (b - a) * k;
const suave = (k: number) => (k < 0.5 ? 4 * k ** 3 : 1 - (-2 * k + 2) ** 3 / 2);
const frena = (k: number) => 1 - (1 - k) ** 3;
/** Se pasa un poco del destino y vuelve. */
const rebota = (k: number) => 1 + 2.3 * (k - 1) ** 3 + 1.3 * (k - 1) ** 2;

interface Estado { en: Punto; alza: number; opacidad: number }
interface Actor { p: Pieza; g: SVGGElement; s: SVGGElement; ahora: Estado; cambio?: { de: Estado; a: Estado; inicio: number; dura: number; modo: 'entra' | 'mueve' | 'sale' } | undefined }
interface Lazo { e: Enlace; path: SVGPathElement; trazo: number; opacidad: number; inicio: number; sale: boolean; d: string; largo: number }
interface Viajero { m: Mensaje; g: SVGGElement; fase: Fase['fase'] }

export interface Zona { arriba: number; abajo: number }

export class Escenario {
  /** Avisa cuando la persona acerca la escena o vuelve al encuadre normal. */
  alAcercar: (acercado: boolean) => void = () => {};
  #svg: SVGSVGElement;
  #pasos: Paso[];
  #zona: () => Zona;
  #reducido: boolean;
  #planes: Plan[] = [];
  #actual = -1;
  #reloj = 0;
  #ultimo = 0;
  #pausado = false;
  #actores = new Map<string, Actor>();
  #lazos = new Map<string, Lazo>();
  #viajeros: Viajero[] = [];
  #rotulos = new Map<string, { g: SVGGElement; clave: string }>();
  /** Momento en que la escena queda quieta y empieza el tráfico. */
  #calma = 0;
  #t = -1;
  #destacar: string[] = [];
  #base: Vista = { x: 0, y: 0, w: 1, h: 1 };
  #toma: { de: Vista; a: Vista; inicio: number; dura: number } | null = null;
  #lupa: { k: number; cx: number; cy: number } | null = null;
  #visible: Vista = this.#base;

  constructor(svg: SVGSVGElement, pasos: Paso[], opciones: { reducido: boolean; zona: () => Zona }) {
    this.#svg = svg;
    this.#pasos = pasos;
    this.#reducido = opciones.reducido;
    this.#zona = opciones.zona;
    svg.classList.toggle('es-reducido', opciones.reducido);
    for (const c of ['piezas', 'sobre', 'enlaces', 'mensajes', 'hud']) this.#capa(c).replaceChildren();
    this.#planificar();
    let medida = `${svg.clientWidth}x${svg.clientHeight}`;
    new ResizeObserver(() => {
      const m = `${svg.clientWidth}x${svg.clientHeight}`;
      if (m === medida || !svg.clientWidth) return;
      medida = m;
      this.#planificar();
      if (this.#actual >= 0) this.ir(this.#actual, false);
    }).observe(svg);
    const bucle = (ahora: number) => {
      // Tras una pestaña oculta, el reloj no salta.
      const dt = limitar((ahora - this.#ultimo) / 1000, 0, 0.05);
      this.#ultimo = ahora;
      this.#avanzar(dt);
      requestAnimationFrame(bucle);
    };
    requestAnimationFrame(bucle);
  }

  get pausado() { return this.#pausado; }
  get acercado() { return !!this.#lupa; }

  pausar(si: boolean) {
    this.#pausado = si;
    this.#svg.classList.toggle('es-pausa', si);
  }

  repetir() {
    this.pausar(false);
    if (this.#actual < 0) return;
    this.#trafico(this.#reloj + 0.15);
    this.#destacar = this.#pasos[this.#actual]!.piezas.filter((p) => p.estado === 'activo').map((p) => p.id);
  }

  ir(indice: number, animar: boolean) {
    const paso = this.#pasos[indice]!;
    const plan = this.#planes[indice]!;
    const antes = this.#actual < 0 ? undefined : this.#pasos[this.#actual]!;
    animar &&= !this.#reducido && !!antes;
    const ahora = this.#reloj;
    const k = plan.escalaTexto;

    const vivas = [...this.#actores.values()].filter((a) => a.cambio?.modo !== 'sale').map((a) => a.p);
    const destino = enOrden(paso.piezas);
    const { entran, salen, quedan } = diferencia(vivas, destino);
    const mueven = quedan.filter((id) => {
      const [a, b] = [this.#actores.get(id)!.ahora.en, destino.find((p) => p.id === id)!.en];
      return a[0] !== b[0] || a[1] !== b[1];
    });
    const esperaMover = salen.length ? SALE * 0.55 : 0;
    const esperaEntrar = mueven.length ? esperaMover + MUEVE * 0.75 : salen.length ? SALE * 0.7 : 0;
    const listo = new Map<string, number>();
    this.#destacar = [];

    for (const id of salen) {
      const a = this.#actores.get(id)!;
      if (!animar) this.#quitar(id);
      else a.cambio = { de: { ...a.ahora }, a: { ...a.ahora, alza: a.ahora.alza + 18, opacidad: 0 }, inicio: ahora, dura: SALE, modo: 'sale' };
    }
    let turno = 0;
    for (const p of destino) {
      const final: Estado = { en: p.en, alza: 0, opacidad: 1 };
      let a = this.#actores.get(p.id);
      const vuelve = a?.cambio?.modo === 'sale';
      if (!a) {
        a = { p, g: this.#crear(dibujarPieza(p)), s: this.#crear(dibujarSobre(p, k)), ahora: { en: p.en, alza: p.tipo === 'cliente' ? 44 : 96, opacidad: 0 } };
        this.#actores.set(p.id, a);
      } else this.#actualizar(a, p, k, animar);

      if (!animar) {
        a.ahora = final;
        a.cambio = undefined;
      } else if (entran.includes(p.id)) {
        const inicio = ahora + (vuelve ? 0 : esperaEntrar + turno++ * TURNO);
        a.cambio = { de: { ...a.ahora }, a: final, inicio, dura: ENTRA, modo: 'entra' };
        listo.set(p.id, inicio + ENTRA * 0.8);
        this.#destacar.push(p.id);
      } else if (mueven.includes(p.id)) {
        a.cambio = { de: { ...a.ahora }, a: final, inicio: ahora + esperaMover, dura: MUEVE, modo: 'mueve' };
        listo.set(p.id, ahora + esperaMover + MUEVE);
      } else if (a.cambio) listo.set(p.id, a.cambio.inicio + a.cambio.dura * 0.8);
      this.#colocar(a);
    }
    this.#ordenar(destino);

    for (const [id, l] of this.#lazos) if (!paso.enlaces.some((e) => e.id === id)) {
      if (animar) Object.assign(l, { sale: true, inicio: ahora });
      else { l.path.remove(); this.#lazos.delete(id); }
    }
    let nuevos = 0;
    for (const e of paso.enlaces) {
      let l = this.#lazos.get(e.id);
      const mismo = l && !l.sale && (l.e.estilo ?? 'solido') === (e.estilo ?? 'solido') && l.e.de === e.de && l.e.a === e.a;
      if (!mismo) {
        l?.path.remove();
        const path = this.#crear('<path/>') as unknown as SVGPathElement;
        path.dataset.enlace = e.id;
        path.setAttribute('class', `enlace enlace--${e.estilo ?? 'solido'}`);
        this.#capa('enlaces').append(path);
        const inicio = Math.max(listo.get(e.de) ?? ahora, listo.get(e.a) ?? ahora) + 0.06 + nuevos++ * 0.09;
        l = { e, path, trazo: animar ? 0 : 1, opacidad: 1, inicio: animar ? inicio : -1, sale: false, d: '', largo: 0 };
        this.#lazos.set(e.id, l);
      } else l!.e = e;
    }

    this.#paneles(paso, plan, antes, animar);

    const finales = [...listo.values(), ...[...this.#lazos.values()].filter((l) => l.trazo < 1 && !l.sale).map((l) => l.inicio + TRAZA)];
    this.#encuadrar(plan.vista, animar ? ahora + (salen.length ? SALE * 0.4 : 0) : -1);
    if (animar && antes)
      for (const p of destino) if (quedan.includes(p.id) && (p.estado ?? 'normal') !== 'normal' && JSON.stringify(p) !== JSON.stringify(antes.piezas.find((x) => x.id === p.id))) this.#destacar.push(p.id);
    this.#actual = indice;
    this.#rotular(paso, k);
    this.#trafico(animar ? Math.max(ahora + 0.35, ...finales) + 0.1 : ahora + 0.35);
    this.#pintar();
  }

  /** Acerca `factor` veces alrededor de un punto del escenario, en fracciones 0–1. */
  acercar(fx: number, fy: number, factor: number, animar = false) {
    const v = this.#visible;
    const k = limitar((this.#lupa?.k ?? 1) * factor, 1, 4);
    const [w, h] = [this.#base.w / k, this.#base.h / k];
    this.#mirar(k <= 1.001 ? null : { k, cx: v.x + fx * v.w - fx * w + w / 2, cy: v.y + fy * v.h - fy * h + h / 2 }, animar);
  }
  alternarLupa(fx: number, fy: number) { this.#lupa ? this.ajustar() : this.acercar(fx, fy, 2, true); }
  mover(dx: number, dy: number) {
    if (this.#lupa) this.#mirar({ ...this.#lupa, cx: this.#lupa.cx - dx * this.#visible.w, cy: this.#lupa.cy - dy * this.#visible.h }, false);
  }
  ajustar() { if (this.#lupa) this.#mirar(null, true); }

  #mirar(lupa: { k: number; cx: number; cy: number } | null, animar: boolean) {
    const b = this.#base;
    if (lupa) {
      const [w, h] = [b.w / lupa.k / 2, b.h / lupa.k / 2];
      lupa = { k: lupa.k, cx: limitar(lupa.cx, b.x + w, b.x + b.w - w), cy: limitar(lupa.cy, b.y + h, b.y + b.h - h) };
    }
    const cambia = !!lupa !== !!this.#lupa;
    this.#lupa = lupa;
    const a = this.#conLupa();
    this.#toma = animar && !this.#reducido ? { de: this.#visible, a, inicio: this.#reloj, dura: AJUSTE } : null;
    if (!this.#toma) this.#ver(a);
    if (cambia) this.alAcercar(!!lupa);
  }
  #conLupa(): Vista {
    const l = this.#lupa;
    if (!l) return this.#base;
    const [w, h] = [this.#base.w / l.k, this.#base.h / l.k];
    return { x: l.cx - w / 2, y: l.cy - h / 2, w, h };
  }

  #capa(nombre: string) { return this.#svg.querySelector(`.capa-${nombre}`)!; }
  #crear(svg: string): SVGGElement {
    const g = document.createElementNS('http://www.w3.org/2000/svg', 'g');
    g.innerHTML = svg;
    return g.firstElementChild as SVGGElement;
  }

  #planificar() {
    const m: Marco = { w: this.#svg.clientWidth || 812, h: this.#svg.clientHeight || 585, ...this.#zona() };
    this.#planes = planificar(this.#pasos, m);
  }

  #encuadrar(vista: Vista, inicio: number) {
    const habia = this.#lupa;
    this.#lupa = null;
    if (habia) this.alAcercar(false);
    this.#base = vista;
    const igual = (Object.keys(vista) as (keyof Vista)[]).every((c) => vista[c] === this.#visible[c]);
    this.#toma = inicio < 0 || igual ? null : { de: this.#visible, a: vista, inicio, dura: MUEVE };
    if (!this.#toma) this.#ver(vista);
  }
  #ver(v: Vista) {
    this.#visible = v;
    this.#svg.setAttribute('viewBox', `${v.x.toFixed(2)} ${v.y.toFixed(2)} ${v.w.toFixed(2)} ${v.h.toFixed(2)}`);
    this.#capa('hud').setAttribute('transform', ajusteHud(v, (this.#svg.clientWidth || v.w) / v.w));
    this.#svg.querySelector('.foco')!.setAttribute('transform', ajusteFoco(v));
  }

  /** Cambia solo lo que es distinto, para que color, etiquetas y filas tengan su propia transición. */
  #actualizar(a: Actor, p: Pieza, k: number, animar: boolean) {
    const [viejo, nuevo] = [cuerpo(a.p), cuerpo(p)];
    if (viejo !== nuevo || a.g.querySelector('.ficha--sale')) a.g.querySelector('.cuerpo')!.innerHTML = animar ? cuerpo(p, a.p) : nuevo;
    a.g.setAttribute('class', clasePieza(p));
    a.s.setAttribute('class', `es-${p.estado ?? 'normal'}`);
    const previas = new Map([...a.s.children].map((e) => [(e as SVGElement).dataset.clave ?? 'lista', e.textContent]));
    const html = sobre(p, k, animar ? a.p : undefined);
    if (html !== sobre(a.p, k) || a.s.dataset.k !== String(k)) {
      a.s.innerHTML = html;
      if (animar) for (const e of a.s.children) {
        const clave = (e as SVGElement).dataset.clave ?? 'lista';
        if (clave !== 'lista' && previas.get(clave) !== e.textContent) e.classList.add('cambia');
        if (clave === 'lista' && !previas.has('lista')) e.classList.add('cambia');
      }
    }
    a.s.dataset.k = String(k);
    a.p = p;
  }

  #quitar(id: string) {
    const a = this.#actores.get(id)!;
    a.g.remove();
    a.s.remove();
    this.#actores.delete(id);
  }

  #ordenar(destino: Pieza[]) {
    const salen = [...this.#actores.values()].filter((a) => !destino.includes(a.p)).map((a) => a.p);
    const orden = enOrden([...destino, ...salen]).map((p) => this.#actores.get(p.id)!);
    for (const [capa, clave] of [['piezas', 'g'], ['sobre', 's']] as const) {
      const c = this.#capa(capa);
      orden.forEach((a, i) => { if (c.children[i] !== a[clave]) c.insertBefore(a[clave], c.children[i] ?? null); });
    }
  }

  #colocar(a: Actor) {
    const [x, y] = iso(a.ahora.en);
    const o = a.ahora.opacidad;
    a.g.setAttribute('transform', `translate(${x.toFixed(2)} ${y.toFixed(2)})`);
    a.g.style.opacity = o >= 1 ? '' : String(o);
    (a.g.querySelector('.cuerpo') as SVGGElement).setAttribute('transform', a.ahora.alza ? `translate(0 ${(-a.ahora.alza).toFixed(2)})` : '');
    a.s.setAttribute('transform', `translate(${x.toFixed(2)} ${(y - a.ahora.alza * 0.5).toFixed(2)})`);
    // Las etiquetas aparecen cuando la pieza casi ha aterrizado.
    a.s.style.opacity = o >= 1 && !a.cambio ? '' : String(a.cambio?.modo === 'entra' ? limitar((o - 0.7) / 0.3) : o);
  }

  #paneles(paso: Paso, plan: Plan, antes: Paso | undefined, animar: boolean) {
    const capa = this.#capa('hud');
    const sitios = new Map(plan.paneles.map((s) => [s.id, s]));
    for (const g of [...capa.children] as SVGGElement[]) if (!sitios.has(g.dataset.panel!)) {
      if (!animar) g.remove();
      else {
        delete g.dataset.panel;
        g.classList.add('panel--sale');
        setTimeout(() => g.remove(), 260);
      }
    }
    for (const s of plan.paneles) {
      const p = paso.piezas.find((x) => x.id === s.id)!;
      const previo = antes?.piezas.find((x) => x.id === s.id);
      let g = [...capa.children].find((x) => (x as SVGElement).dataset.panel === s.id) as SVGGElement | undefined;
      const nuevo = dibujarPanel(p, s);
      if (!g) {
        g = this.#crear(nuevo);
        if (animar) g.classList.add('panel--entra');
        capa.append(g);
        continue;
      }
      g.classList.toggle('sin-transicion', !animar);
      if (!previo || JSON.stringify(previo) !== JSON.stringify(p)) {
        const medidas = (r: Element) => ({ width: `${r.getAttribute('width')}px`, height: `${r.getAttribute('height')}px` });
        const viejas = [...g.querySelectorAll('rect.canto, rect.fondo')].map(medidas);
        g.innerHTML = panel(p, animar ? previo : undefined);
        if (animar) g.querySelectorAll('rect.canto, rect.fondo').forEach((r, i) =>
          r.animate([viejas[i]!, medidas(r)], { duration: 500, easing: 'cubic-bezier(.65,0,.35,1)' }));
      }
      g.setAttribute('style', this.#crear(nuevo).getAttribute('style')!);
    }
  }

  #rotular(paso: Paso, k: number) {
    for (const { g } of this.#rotulos.values()) g.remove();
    this.#rotulos.clear();
    this.#capa('sobre').querySelectorAll('.rotulo-enlace').forEach((g) => g.remove());
    const { rotulos } = componer(paso, k);
    const orden = paso.mensajes.toSorted((a, b) => a.inicio - b.inicio);
    for (const [id, r] of rotulos) {
      const g = this.#crear('<g class="rotulo-enlace"/>');
      this.#capa('sobre').append(g);
      const poner = (m: Mensaje, texto: string, dy = 0) =>
        pastilla({ x: r.x + (anchoEtiqueta(texto) / 2) * k * r.lado, y: r.y + dy, texto, clase: `dato dato--${m.tipo}` }, k);
      const mios = orden.filter((m) => m.enlace === id && m.etiqueta);
      if (this.#reducido)
        g.innerHTML = mios.map((m, i) => poner(m, `${orden.indexOf(m) + 1} ${m.falla ? '×' : m.sentido === 'ida' ? '→' : '←'} ${m.etiqueta}`, i * 26 * k)).join('');
      else {
        g.style.opacity = '0';
        this.#rotulos.set(id, { g, clave: '' });
        (g as SVGGElement & { poner?: (m: Mensaje) => void }).poner = (m) => { g.innerHTML = poner(m, m.etiqueta!); };
      }
    }
  }

  #trafico(inicio: number) {
    for (const g of this.#capa('mensajes').children) g.classList.add('se-va'), g.animate([{ opacity: 1 }, { opacity: 0 }], { duration: this.#reducido ? 0 : 260, fill: 'forwards' }).onfinish = () => g.remove();
    this.#calma = inicio;
    this.#t = -1;
    this.#viajeros = this.#reducido ? [] : this.#pasos[this.#actual]!.mensajes.map((m) => {
      const g = this.#crear(dibujarPunto(m));
      g.style.display = 'none';
      this.#capa('mensajes').append(g);
      return { m, g, fase: 'oculto' };
    });
  }

  #avanzar(dt: number) {
    if (this.#actual < 0) return;
    this.#reloj += dt;
    const ahora = this.#reloj;
    for (const [id, a] of this.#actores) {
      const c = a.cambio;
      if (!c || ahora < c.inicio) continue;
      const k = limitar((ahora - c.inicio) / c.dura);
      const e = c.modo === 'entra' ? frena(k) : suave(k);
      a.ahora = {
        en: [mezcla(c.de.en[0], c.a.en[0], e), mezcla(c.de.en[1], c.a.en[1], e)],
        alza: mezcla(c.de.alza, c.a.alza, c.modo === 'entra' ? rebota(k) : e),
        opacidad: mezcla(c.de.opacidad, c.a.opacidad, c.modo === 'entra' ? limitar(k * 1.6) : e),
      };
      if (k >= 1) {
        if (c.modo === 'sale') { this.#quitar(id); continue; }
        a.ahora = c.a;
        a.cambio = undefined;
      }
      this.#colocar(a);
    }
    if (this.#toma && ahora >= this.#toma.inicio) {
      const { de, a, inicio, dura } = this.#toma;
      const k = suave(limitar((ahora - inicio) / dura));
      this.#ver(k >= 1 ? a : { x: mezcla(de.x, a.x, k), y: mezcla(de.y, a.y, k), w: mezcla(de.w, a.w, k), h: mezcla(de.h, a.h, k) });
      if (k >= 1) this.#toma = null;
    }
    this.#pintar();
    if (ahora < this.#calma) return;
    if (this.#destacar.length) {
      for (const id of this.#destacar) this.#anillo(id);
      this.#destacar = [];
    }
    if (!this.#pausado) this.#t = this.#t < 0 ? 0 : this.#t + dt;
    this.#mensajes();
  }

  #pintar() {
    for (const [id, l] of this.#lazos) {
      if (l.sale) {
        l.opacidad = 1 - limitar((this.#reloj - l.inicio) / 0.3);
        l.path.style.opacity = String(l.opacidad);
        if (!l.opacidad) { l.path.remove(); this.#lazos.delete(id); }
        continue;
      }
      const [de, a] = [this.#actores.get(l.e.de), this.#actores.get(l.e.a)];
      if (!de || !a) continue;
      const d = trazo({ ...de.p, en: de.ahora.en }, { ...a.p, en: a.ahora.en }, l.e.codo);
      if (d !== l.d) {
        l.d = d;
        l.path.setAttribute('d', d);
        l.largo = l.path.getTotalLength();
      }
      const solido = l.e.estilo !== 'punteado';
      if (l.inicio >= 0) l.trazo = suave(limitar((this.#reloj - l.inicio) / TRAZA));
      const entero = l.trazo > 0.97;
      l.path.style.strokeDasharray = solido && !entero ? `${l.largo} ${l.largo}` : '';
      l.path.style.strokeDashoffset = solido && !entero ? String(l.largo * (1 - l.trazo)) : '';
      l.path.style.opacity = solido ? (l.trazo > 0 ? '' : '0') : String(l.trazo);
      const punta = entero ? `url(#punta${solido ? '' : '-tenue'})` : '';
      l.path.setAttribute('marker-start', punta);
      l.path.setAttribute('marker-end', punta);
      if (entero) l.inicio = -1, l.trazo = 1;
    }
  }

  #mensajes() {
    const { ciclo } = this.#pasos[this.#actual]!;
    const visibles = new Map<string, Mensaje>();
    for (const v of this.#viajeros) {
      const { fase, avance } = faseMensaje(v.m, Math.max(0, this.#t), ciclo);
      const l = this.#lazos.get(v.m.enlace);
      if (!l) continue;
      // La etiqueta es la del último mensaje que ha salido; antes del primero, la suya.
      if (v.m.etiqueta && (fase !== 'oculto' || !visibles.has(v.m.enlace))) visibles.set(v.m.enlace, v.m);
      // Los puntos salen y llegan al borde de la punta de flecha.
      const util = Math.max(0, l.largo - 18);
      const { x, y } = l.path.getPointAtLength(9 + util * (v.m.sentido === 'ida' ? avance : 1 - avance));
      v.g.style.display = fase === 'viaja' || fase === 'retenido' ? '' : 'none';
      v.g.setAttribute('transform', `translate(${x.toFixed(2)} ${y.toFixed(2)})`);
      v.g.classList.toggle('espera', fase === 'retenido');
      if (v.fase === 'viaja' && fase !== 'viaja') this.#efecto(x, y, v.m.falla ? 'fallo' : 'llega');
      v.fase = fase;
    }
    for (const [id, r] of this.#rotulos) {
      const m = visibles.get(id);
      if (!m) continue;
      const clave = `${m.tipo}|${m.etiqueta}`;
      if (clave === r.clave) continue;
      r.clave = clave;
      (r.g as SVGGElement & { poner?: (m: Mensaje) => void }).poner!(m);
      r.g.style.opacity = '';
      r.g.animate([{ opacity: 0 }, { opacity: 1 }], { duration: 320, easing: 'ease-out' });
    }
  }

  /** Rombo que se abre en el suelo bajo lo que acaba de cambiar. */
  #anillo(id: string) {
    const a = this.#actores.get(id);
    if (!a || this.#reducido) return;
    const [x, y] = iso(a.p.en);
    const g = this.#crear(`<g transform="translate(${x} ${y})"><path class="anillo${a.p.estado === 'error' ? ' anillo--error' : ''}" d="${rombo(TAMANO[a.p.tipo].radio + 0.3)}"/></g>`);
    this.#capa('suelo').append(g);
    g.addEventListener('animationend', () => g.remove());
  }

  #efecto(x: number, y: number, clase: 'fallo' | 'llega') {
    const g = this.#crear(`<g transform="translate(${x} ${y})"><g class="efecto efecto--${clase}"><circle r="${clase === 'fallo' ? 7 : 5}"/>${clase === 'fallo' ? '<path d="M-3-3L3 3M3-3L-3 3"/>' : ''}</g></g>`);
    this.#capa('mensajes').append(g);
    g.addEventListener('animationend', () => g.remove());
  }
}
