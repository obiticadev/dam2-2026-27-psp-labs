/** Celdas de la cuadrícula isométrica: x baja hacia la derecha, y hacia la izquierda. */
export type Punto = [number, number];

export interface Pieza {
  id: string;
  tipo: 'cliente' | 'servidor' | 'hilo' | 'registro' | 'pila' | 'panel';
  en: Punto;
  titulo: string;
  /** Distingue dos familias de servidores en la misma escena. */
  tono?: 'azul' | 'naranja';
  puerto?: number;
  etiqueta?: string;
  estado?: 'normal' | 'activo' | 'espera' | 'error' | 'apagado';
  /** Solo en registros. */
  candado?: 'abierto' | 'cerrado';
  /** Filas de un panel, fichas de una pila o entradas de un registro. */
  lineas?: string[];
}

export interface Enlace {
  id: string;
  de: string;
  a: string;
  estilo?: 'solido' | 'punteado';
  /** Columna (eje x) por la que cambia de carril, para no pasar por encima de otras piezas. */
  codo?: number;
}

export interface Mensaje {
  enlace: string;
  sentido: 'ida' | 'vuelta';
  tipo: 'conexion' | 'peticion' | 'respuesta' | 'error';
  /** Segundos desde el comienzo del paso. */
  inicio: number;
  etiqueta?: string;
  /** Segundos que espera al llegar, mientras algo bloquea. */
  retener?: number;
  falla?: boolean;
  unaVez?: boolean;
}

export interface Indicador {
  nombre: string;
  valor: string;
  nivel?: 'normal' | 'aviso' | 'mal';
}

/** Cada paso declara la escena completa, no solo lo que cambia. Los textos admiten HTML en línea. */
export interface Paso {
  titulo: string;
  corto: string;
  etiqueta: 'Problema' | 'Técnica' | 'Cuidado' | 'Resumen';
  texto: string[];
  idea?: string;
  aviso?: string;
  cambios?: { signo: '+' | '-' | '~'; texto: string }[];
  indicadores: Indicador[];
  piezas: Pieza[];
  enlaces: Enlace[];
  mensajes: Mensaje[];
  /** Segundos hasta repetir el tráfico. */
  ciclo: number;
  pista?: { texto: string; plantilla: string; nombre: string };
  /** Alternativa textual de la escena. */
  descripcion: string;
}

export interface Entrada {
  numero: number;
  dia: number;
  slug: string;
  ancla: string;
  titulo: string;
  corto: string;
}

export interface Leccion extends Entrada {
  resumen: string;
  pasos: Paso[];
}
