import type { Paso } from '../ejercicios/tipos.ts';
import { guardarProgreso, leerProgreso, pasoDeHash } from '../lib/progreso.ts';
import { Escenario } from '../motor/escenario.ts';
import { conectarGestos } from '../motor/gestos.ts';
import { pintarProgreso } from './marco.ts';

const $ = <T extends Element = HTMLElement>(s: string) => document.querySelector<T>(s)!;
const slug = $('[data-leccion]').dataset.leccion!;
const pasos: Paso[] = JSON.parse($('#datos-pasos').textContent!);
const svg = $<SVGSVGElement>('.escena');
const reducido = matchMedia('(prefers-reduced-motion: reduce)').matches;
/** Franja que tapan los controles cuando flotan sobre la escena. */
const franja = (e: HTMLElement) => (getComputedStyle(e).position === 'absolute' ? e.offsetHeight + 14 : 8);
let actual = -1;

function pausar(si: boolean) {
  escenario.pausar(si);
  $('#pausa').setAttribute('aria-pressed', String(si));
  $('#pausa span').textContent = si ? 'Seguir' : 'Pausa';
}

const cuentas = new WeakMap<Element, number>();
/** Cambia un valor; si solo cambia su primer número, lo cuenta hasta el nuevo. */
function cambiarValor(e: Element, valor: string, animar: boolean) {
  const antes = e.textContent!;
  cancelAnimationFrame(cuentas.get(e) ?? 0);
  const [a, b] = [antes, valor].map((v) => /^(\d+)(.*)$/.exec(v));
  if (!animar || !a || !b || a[2] !== b[2]) {
    e.textContent = valor;
    if (animar) e.animate([{ opacity: 0, transform: 'translateY(4px)' }, { opacity: 1, transform: 'none' }], { duration: 420, easing: 'cubic-bezier(.2,.7,.2,1)' });
    return;
  }
  const t0 = performance.now();
  const tic = (t: number) => {
    const k = Math.min(1, Math.max(0, (t - t0) / 600));
    e.textContent = k < 1 ? `${Math.round(Number(a[1]) + (Number(b[1]) - Number(a[1])) * (1 - (1 - k) ** 3))}${b[2]}` : valor;
    if (k < 1) cuentas.set(e, requestAnimationFrame(tic));
  };
  tic(t0);
}

function indicadores(paso: Paso, animar: boolean) {
  const caja = $('#indicadores');
  paso.indicadores.forEach((i, n) => {
    let e = caja.children[n];
    if (!e) {
      e = document.createElement('div');
      e.append(document.createElement('span'), document.createElement('strong'));
      caja.append(e);
    }
    const [nombre, valor] = [e.firstElementChild!, e.lastElementChild!];
    nombre.textContent = i.nombre;
    const cambia = (valor as HTMLElement).dataset.valor !== i.valor;
    e.className = `indicador ${i.nivel ?? 'normal'}`;
    if (!cambia) return;
    (valor as HTMLElement).dataset.valor = i.valor;
    cambiarValor(valor, i.valor, animar);
    if (animar) {
      void (e as HTMLElement).offsetWidth; // reinicia el destello
      e.classList.add('cambia');
    }
  });
  while (caja.children.length > paso.indicadores.length) caja.lastElementChild!.remove();
}

indicadores(pasos[0]!, false);
const escenario = new Escenario(svg, pasos, { reducido, zona: () => ({ arriba: franja($('#indicadores')), abajo: franja($('.leyenda')) }) });
escenario.alAcercar = (si) => {
  $('#ajustar').hidden = !si;
  $('.escenario').classList.toggle('acercado', si);
};
conectarGestos($('.escenario'), escenario, (dir) => ir(actual + dir));

function ir(n: number, animar = true) {
  if (n < 0 || n >= pasos.length || n === actual) return;
  const paso = pasos[n]!;
  animar &&= !reducido && actual >= 0;
  const dir = n > actual ? 1 : -1;
  indicadores(paso, animar);
  actual = n;
  pausar(false);
  escenario.ir(n, animar);
  svg.setAttribute('aria-label', paso.descripcion);

  const textos = $('.panel-textos');
  const viejo = $('.panel article.actual');
  textos.style.setProperty('--dir', String(dir));
  document.querySelectorAll('.fantasma').forEach((f) => f.remove());
  if (animar) {
    const copia = viejo.cloneNode(true) as HTMLElement;
    copia.className = 'fantasma';
    copia.removeAttribute('data-paso');
    copia.setAttribute('aria-hidden', 'true');
    copia.inert = true;
    copia.style.top = `${-textos.scrollTop}px`;
    copia.addEventListener('animationend', () => copia.remove());
    textos.append(copia);
  }
  document.querySelectorAll<HTMLElement>('[data-paso]').forEach((a) => a.classList.toggle('actual', Number(a.dataset.paso) === n));
  $('.panel-textos').scrollTop = 0;
  document.querySelectorAll<HTMLElement>('[data-ir]').forEach((a) => {
    const i = Number(a.dataset.ir);
    a.classList.toggle('visto', i < n);
    if (i === n) a.setAttribute('aria-current', 'step');
    else a.removeAttribute('aria-current');
  });
  $('.pasos ol').style.setProperty('--hecho', String(n));
  $('#paso-n').textContent = `Paso ${n + 1} de ${pasos.length}`;
  $<HTMLButtonElement>('#atras').disabled = n === 0;
  const siguiente = $<HTMLButtonElement>('#siguiente');
  siguiente.disabled = n === pasos.length - 1;
  siguiente.firstElementChild!.textContent = siguiente.disabled ? 'Ahora, tu Java' : `Siguiente: ${pasos[n + 1]!.corto}`;

  history.replaceState(null, '', `#paso-${n + 1}`);
  guardarProgreso({ ...leerProgreso(), ultimo: { slug, paso: n } });
}

$('#atras').addEventListener('click', () => ir(actual - 1));
$('#siguiente').addEventListener('click', () => ir(actual + 1));
$('#pausa').addEventListener('click', () => pausar(!escenario.pausado));
$('#ajustar').addEventListener('click', () => escenario.ajustar());
$('#repetir').addEventListener('click', () => { pausar(false); escenario.repetir(); });
$('.pasos').addEventListener('click', (ev) => {
  const a = (ev.target as Element).closest<HTMLElement>('[data-ir]');
  if (!a) return;
  ev.preventDefault();
  ir(Number(a.dataset.ir));
});
addEventListener('hashchange', () => ir(pasoDeHash(location.hash, pasos.length)));

const dialogo = $<HTMLDialogElement>('#enunciado');
$('#ver-enunciado').addEventListener('click', () => dialogo.showModal());
dialogo.addEventListener('click', (ev) => { if (ev.target === dialogo) dialogo.close(); });

addEventListener('keydown', (ev) => {
  if (ev.ctrlKey || ev.metaKey || ev.altKey || (ev.shiftKey && ev.key !== '+') || dialogo.open) return;
  const foco = ev.target instanceof Element ? ev.target : document.body;
  // El control con foco manda: las teclas solo actúan sobre el escenario fuera de él.
  if (foco.closest('input, summary, a') || (ev.key === ' ' && foco.closest('button'))) return;
  if (ev.key === 'ArrowRight') ir(actual + 1);
  else if (ev.key === 'ArrowLeft') ir(actual - 1);
  else if (ev.key.toLowerCase() === 'r') { pausar(false); escenario.repetir(); }
  else if (ev.key === '+') escenario.acercar(0.5, 0.5, 1.4, true);
  else if (ev.key === '-') escenario.acercar(0.5, 0.5, 1 / 1.4, true);
  else if (ev.key === '0' || (ev.key === 'Escape' && escenario.acercado)) escenario.ajustar();
  else if (ev.key === ' ') pausar(!escenario.pausado);
  else return;
  ev.preventDefault();
});

const casillas = [...document.querySelectorAll<HTMLInputElement>('.comprueba input')];
const marcadas = leerProgreso().marcas[slug] ?? [];
for (const c of casillas) {
  c.checked = marcadas.includes(c.value);
  c.addEventListener('change', () => {
    const p = leerProgreso();
    p.marcas[slug] = casillas.filter((x) => x.checked).map((x) => x.value);
    guardarProgreso(p);
    pintarProgreso();
  });
}

ir(pasoDeHash(location.hash, pasos.length), false);
