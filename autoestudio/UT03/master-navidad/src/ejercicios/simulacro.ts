import { SITIO, panel } from './biblioteca.ts';
import type { Enlace, Paso, Pieza } from './tipos.ts';

/** Escena de los simulacros: el mismo rombo que la biblioteca, con otros nombres y puertos. */
export const escena = (servidorTitulo: string) => ({
  cliente: (mas: Partial<Pieza> = {}): Pieza => ({ id: 'cli', tipo: 'cliente', en: SITIO.cliente, titulo: 'Cliente', ...mas }),
  recepcion: (puerto: number, mas: Partial<Pieza> = {}): Pieza => ({ id: 'rec', tipo: 'servidor', en: SITIO.recepcion, titulo: 'Recepción', puerto, ...mas }),
  servidor: (puerto: number, mas: Partial<Pieza> = {}): Pieza => ({ id: `srv-${puerto}`, tipo: 'servidor', tono: 'naranja', en: SITIO.catalogo, titulo: servidorTitulo, puerto, ...mas }),
  registro: (mas: Partial<Pieza> = {}): Pieza => ({ id: 'reg', tipo: 'registro', en: SITIO.registro, titulo: 'Registro', candado: 'abierto', ...mas }),
});
export const cliRec = (mas: Partial<Enlace> = {}): Enlace => ({ id: 'cli-rec', de: 'cli', a: 'rec', ...mas });
export const recSrv = (puerto: number, mas: Partial<Enlace> = {}): Enlace => ({ id: 'rec-srv', de: 'rec', a: `srv-${puerto}`, ...mas });
export const srvReg = (puerto: number, mas: Partial<Enlace> = {}): Enlace => ({ id: 'srv-reg', de: `srv-${puerto}`, a: 'reg', ...mas });

/** Primer paso de los tres simulacros: se resuelve en papel antes de ver nada. */
export const enPapel = (reto: string, indicadores: Paso['indicadores']): Paso => ({
  titulo: 'Primero, tú y un papel', corto: 'En papel', etiqueta: 'Problema',
  texto: [
    'Esto es un simulacro. Abre <strong>Enunciado</strong>, léelo entero y no pases al paso siguiente hasta tener tu propuesta en papel.',
    reto,
  ],
  idea: 'Si tu dibujo no coincide con el de los pasos siguientes, no tiene por qué estar mal. Busca la diferencia y decide si importa.',
  indicadores,
  piezas: [
    { id: 'cli', tipo: 'cliente', en: SITIO.cliente, titulo: 'Cliente' },
    { id: 'rec', tipo: 'servidor', en: SITIO.recepcion, titulo: '¿Quién?', estado: 'apagado' },
    { id: 'srv-x', tipo: 'servidor', en: SITIO.catalogo, titulo: '¿Quién?', estado: 'apagado' },
    { id: 'reg', tipo: 'registro', en: SITIO.registro, titulo: '¿Qué guarda?', estado: 'apagado' },
    panel('En tu papel', '1  cajas y puertos', '2  tablas de turnos', '3  qué se valida', '4  clave y límite', '5  respuestas'),
  ],
  enlaces: [], mensajes: [], ciclo: 4,
  pista: { texto: 'Responde en orden a las siete preguntas. Cada respuesta te lleva a uno o varios patrones.', plantilla: 'patrones-descomponer', nombre: 'Cómo descomponer un enunciado' },
  descripcion: 'Un cliente, dos servidores y un registro sin identificar. El panel lista lo que debes resolver en papel.',
});
