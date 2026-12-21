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

document.getElementById('tema')!.addEventListener('click', () => {
  const raiz = document.documentElement;
  raiz.dataset.tema = raiz.dataset.tema === 'oscuro' ? 'claro' : 'oscuro';
  try { localStorage.setItem('navidad-psp:tema', raiz.dataset.tema); } catch { /* sin almacenamiento */ }
});
