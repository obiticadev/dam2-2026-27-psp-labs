import { readFileSync } from 'node:fs';
import { resolve } from 'node:path';

export interface TextoEjercicio {
  enunciado: string;
  comprueba: string[];
  cuidado: string;
}

// process.cwd(): Astro cambia import.meta.url al compilar.
export const leerChuleta = (): string => readFileSync(resolve(process.cwd(), '../chuleta-psp.html'), 'utf8');

export const anclas = (html: string): Set<string> =>
  new Set([...html.matchAll(/<h[1-6][^>]*\bid="([^"]+)"/g)].map((m) => m[1]!));

export function extraerEjercicio(html: string, ancla: string): TextoEjercicio {
  const inicio = html.indexOf(`<h3 id="${ancla}"`);
  if (inicio < 0) throw new Error(`La chuleta no tiene el ejercicio «${ancla}»`);
  const resto = html.slice(html.indexOf('</h3>', inicio) + 5);
  const bloque = resto
    .slice(0, resto.search(/<h[23][ >]|<\/section>/))
    .replaceAll('href="#', 'href="/chuleta.html#');

  const enunciado = bloque.split('<div class="ficha">')[0]!.trim();
  const dato = (nombre: string) => bloque.split(`<dt>${nombre}</dt><dd>`)[1]?.split('</dd>')[0]?.trim() ?? '';
  const texto = dato('Comprueba');
  const casos = [...texto.matchAll(/<li>([\s\S]*?)<\/li>/g)].map((m) => m[1]!.trim());
  const comprueba = casos.length ? casos : [texto].filter(Boolean);
  const cuidado = dato('Cuidado');

  if (!enunciado || !comprueba.length || !cuidado) throw new Error(`Faltan textos en el ejercicio «${ancla}»`);
  return { enunciado, comprueba, cuidado };
}
