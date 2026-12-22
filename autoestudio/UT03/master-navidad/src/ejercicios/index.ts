import { recepcion } from './01-recepcion.ts';
import { taquillas } from './02-taquillas.ts';
import { biblioteca1 } from './03-biblioteca-1.ts';
import { biblioteca2 } from './04-biblioteca-2.ts';
import { biblioteca3 } from './05-biblioteca-3.ts';
import { biblioteca4 } from './06-biblioteca-4.ts';
import type { Leccion } from './tipos.ts';

export const LECCIONES: Leccion[] = [recepcion, taquillas, biblioteca1, biblioteca2, biblioteca3, biblioteca4];
