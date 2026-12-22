import type { Escenario } from './escenario.ts';

/** Ctrl + rueda, pellizco y doble clic acercan; arrastrar mueve; deslizar en táctil cambia de paso. */
export function conectarGestos(caja: HTMLElement, e: Escenario, cambiarPaso: (dir: 1 | -1) => void) {
  const fraccion = (x: number, y: number) => {
    const r = caja.getBoundingClientRect();
    return [(x - r.left) / r.width, (y - r.top) / r.height, r.width, r.height] as const;
  };
  const dedos = new Map<number, { x: number; y: number }>();
  let inicio = { x: 0, y: 0, t: 0, varios: false };

  caja.addEventListener('wheel', (ev) => {
    const paso = ev.deltaMode === 1 ? 16 : 1;
    const [fx, fy, w, h] = fraccion(ev.clientX, ev.clientY);
    if (ev.ctrlKey || ev.metaKey) e.acercar(fx, fy, Math.exp(-ev.deltaY * paso * 0.005));
    else if (e.acercado) e.mover((-ev.deltaX * paso) / w, (-ev.deltaY * paso) / h);
    else return;
    ev.preventDefault();
  }, { passive: false });

  caja.addEventListener('dblclick', (ev) => {
    if ((ev.target as Element).closest('button')) return;
    const [fx, fy] = fraccion(ev.clientX, ev.clientY);
    e.alternarLupa(fx, fy);
  });

  caja.addEventListener('pointerdown', (ev) => {
    if (ev.button || (ev.target as Element).closest('button')) return;
    dedos.set(ev.pointerId, { x: ev.clientX, y: ev.clientY });
    if (dedos.size === 1) inicio = { x: ev.clientX, y: ev.clientY, t: ev.timeStamp, varios: false };
    else inicio.varios = true;
    if (e.acercado || dedos.size > 1) caja.setPointerCapture(ev.pointerId);
  });
  caja.addEventListener('pointermove', (ev) => {
    const antes = dedos.get(ev.pointerId);
    if (!antes) return;
    const ahora = { x: ev.clientX, y: ev.clientY };
    const [, , w, h] = fraccion(ahora.x, ahora.y);
    const otro = [...dedos].find(([id]) => id !== ev.pointerId)?.[1];
    if (otro) {
      const distancia = (p: { x: number; y: number }) => Math.hypot(p.x - otro.x, p.y - otro.y) || 1;
      const [cx, cy] = fraccion((ahora.x + otro.x) / 2, (ahora.y + otro.y) / 2);
      e.acercar(cx, cy, distancia(ahora) / distancia(antes));
      e.mover((ahora.x - antes.x) / 2 / w, (ahora.y - antes.y) / 2 / h);
    } else if (e.acercado) {
      caja.classList.add('arrastrando');
      e.mover((ahora.x - antes.x) / w, (ahora.y - antes.y) / h);
    }
    dedos.set(ev.pointerId, ahora);
  });
  const soltar = (ev: PointerEvent) => {
    if (!dedos.delete(ev.pointerId)) return;
    caja.classList.remove('arrastrando');
    const [dx, dy] = [ev.clientX - inicio.x, ev.clientY - inicio.y];
    if (ev.type === 'pointerup' && ev.pointerType === 'touch' && !inicio.varios && !e.acercado && ev.timeStamp - inicio.t < 700 && Math.abs(dx) > 50 && Math.abs(dy) < Math.abs(dx) * 0.6) cambiarPaso(dx < 0 ? 1 : -1);
  };
  caja.addEventListener('pointerup', soltar);
  caja.addEventListener('pointercancel', soltar);
}
