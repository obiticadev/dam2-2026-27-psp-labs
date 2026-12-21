import type { Paso } from '../ejercicios/tipos.ts';
import { guardarProgreso, leerProgreso, pasoDeHash } from '../lib/progreso.ts';
import { Escenario } from '../motor/escenario.ts';
import { pintarProgreso } from './marco.ts';

const $ = <T extends Element = HTMLElement>(s: string) => document.querySelector<T>(s)!;
const slug = $('[data-leccion]').dataset.leccion!;
const pasos: Paso[] = JSON.parse($('#datos-pasos').textContent!);
const svg = $<SVGSVGElement>('.escena');
const escenario = new Escenario(svg, { reducido: matchMedia('(prefers-reduced-motion: reduce)').matches });
let actual = -1;

function pausar(si: boolean) {
  escenario.pausar(si);
  $('#pausa').setAttribute('aria-pressed', String(si));
  $('#pausa span').textContent = si ? 'Seguir' : 'Pausa';
}

function indicadores(paso: Paso, antes?: Paso) {
  $('#indicadores').replaceChildren(...paso.indicadores.map((i) => {
    const e = document.createElement('div');
    e.className = `indicador ${i.nivel ?? 'normal'}`;
    if (antes && antes.indicadores.find((a) => a.nombre === i.nombre)?.valor !== i.valor) e.classList.add('cambia');
    e.append(Object.assign(document.createElement('span'), { textContent: i.nombre }), Object.assign(document.createElement('strong'), { textContent: i.valor }));
    return e;
  }));
}

function ir(n: number, animar = true) {
  if (n < 0 || n >= pasos.length || n === actual) return;
  const paso = pasos[n]!;
  indicadores(paso, pasos[actual]);
  actual = n;
  pausar(false);
  escenario.ir(paso, animar);
  svg.setAttribute('aria-label', paso.descripcion);

  document.querySelectorAll<HTMLElement>('[data-paso]').forEach((a) => a.classList.toggle('actual', Number(a.dataset.paso) === n));
  $('.panel-textos').scrollTop = 0;
  document.querySelectorAll<HTMLElement>('[data-ir]').forEach((a) => {
    const i = Number(a.dataset.ir);
    a.classList.toggle('visto', i < n);
    if (i === n) a.setAttribute('aria-current', 'step');
    else a.removeAttribute('aria-current');
  });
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
  if (ev.ctrlKey || ev.metaKey || ev.altKey || ev.shiftKey || dialogo.open) return;
  const foco = ev.target instanceof Element ? ev.target : document.body;
  // El control con foco manda: las teclas solo actúan sobre el escenario fuera de él.
  if (foco.closest('input, summary, a') || (ev.key === ' ' && foco.closest('button'))) return;
  if (ev.key === 'ArrowRight') ir(actual + 1);
  else if (ev.key === 'ArrowLeft') ir(actual - 1);
  else if (ev.key.toLowerCase() === 'r') { pausar(false); escenario.repetir(); }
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
