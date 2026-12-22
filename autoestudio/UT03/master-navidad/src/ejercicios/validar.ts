import { VIAJE } from '../motor/tiempo.ts';
import { SEMANA } from './semana.ts';
import type { Leccion } from './tipos.ts';

export function validarLeccion(l: Leccion, anclas: Set<string>): string[] {
  const errores: string[] = [];
  if (!anclas.has(l.ancla)) errores.push(`${l.slug}: el ancla «${l.ancla}» no está en la chuleta`);

  l.pasos.forEach((p, i) => {
    const mal = (texto: string) => errores.push(`${l.slug}, paso ${i + 1}: ${texto}`);
    if (p.piezas.filter((x) => x.tipo === 'panel').length > 1) mal('más de un panel: comparten esquina');
    const piezas = new Set<string>();
    for (const { id } of p.piezas) {
      if (piezas.has(id)) mal(`pieza repetida «${id}»`);
      piezas.add(id);
    }
    for (const e of p.enlaces)
      for (const extremo of [e.de, e.a]) if (!piezas.has(extremo)) mal(`el enlace «${e.id}» usa la pieza ausente «${extremo}»`);

    const enlaces = new Set(p.enlaces.map((e) => e.id));
    for (const m of p.mensajes) {
      if (!enlaces.has(m.enlace)) mal(`mensaje por el enlace ausente «${m.enlace}»`);
      if (m.inicio + VIAJE + (m.retener ?? 0) > p.ciclo) mal(`el mensaje de «${m.enlace}» no termina antes del ciclo`);
    }
    if (!p.descripcion.trim()) mal('descripcion vacía');
    if (p.pista) {
      if (!anclas.has(p.pista.plantilla)) mal(`la plantilla «${p.pista.plantilla}» no está en la chuleta`);
      if (/<pre|<code>[^<]*\n/.test(p.pista.texto)) mal('la pista tiene más de una línea de código');
    }
  });
  return errores;
}

export function validarCurso(ls: Leccion[], anclas: Set<string>): string[] {
  const hechas = new Set(ls.map((l) => l.slug));
  const faltan = SEMANA.filter((e) => !hechas.has(e.slug)).map((e) => e.slug);
  return [
    ...(faltan.length ? [`faltan lecciones: ${faltan.join(', ')}`] : []),
    ...ls.flatMap((l) => validarLeccion(l, anclas)),
  ];
}
