import { hecha, leerProgreso } from '../lib/progreso.ts';

const claves: Record<string, string[]> = JSON.parse(document.getElementById('claves')!.textContent!);

/** Pinta lecciones hechas y contadores de la semana. */
export function pintarProgreso() {
  const p = leerProgreso();
  const hechas = new Set(Object.keys(claves).filter((slug) => hecha(p, slug, claves[slug]!)));
  document.querySelectorAll<HTMLElement>('[data-slug]').forEach((e) => {
    const si = hechas.has(e.dataset.slug!);
    e.classList.toggle('hecha', si);
    const aviso = e.querySelector('.estado');
    if (aviso) aviso.textContent = si ? 'hecha' : '';
  });
  document.querySelectorAll<HTMLElement>('[data-cuenta]').forEach((e) => {
    const slugs = e.dataset.cuenta!.split(' ');
    e.textContent = `${slugs.filter((s) => hechas.has(s)).length}/${slugs.length}`;
  });
}
pintarProgreso();

document.getElementById('tema')!.addEventListener('click', (ev) => {
  const raiz = document.documentElement;
  const tema = raiz.dataset.tema === 'oscuro' ? 'claro' : 'oscuro';
  // Se guarda ya: la transición aplica el cambio un poco después.
  try { localStorage.setItem('navidad-psp:tema', tema); } catch { /* sin almacenamiento */ }
  const cambiar = () => { raiz.dataset.tema = tema; };
  if (!document.startViewTransition || matchMedia('(prefers-reduced-motion: reduce)').matches) return cambiar();
  // El tema nuevo se abre en círculo desde el botón.
  const b = (ev.currentTarget as Element).getBoundingClientRect();
  const [x, y] = [b.left + b.width / 2, b.top + b.height / 2];
  const r = Math.hypot(Math.max(x, innerWidth - x), Math.max(y, innerHeight - y));
  document.startViewTransition(cambiar).ready.then(() =>
    raiz.animate({ clipPath: [`circle(0 at ${x}px ${y}px)`, `circle(${r}px at ${x}px ${y}px)`] }, { duration: 480, easing: 'cubic-bezier(.65,0,.35,1)', pseudoElement: '::view-transition-new(root)' }), () => {});
});
