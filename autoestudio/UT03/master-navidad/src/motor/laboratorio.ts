import type { Paso } from '../ejercicios/tipos.ts';
const comun = { titulo: '', corto: '', etiqueta: 'Técnica', texto: [], indicadores: [], descripcion: 'x' } as const;
export const pasos: Paso[] = [
  { ...comun, texto: [], indicadores: [], ciclo: 5,
    piezas: [{ id: 'cli', tipo: 'cliente', en: [0, 0], titulo: 'Cliente' }, { id: 'srv', tipo: 'servidor', en: [5, 0], titulo: 'Servidor recepción', puerto: 2100, estado: 'espera' }],
    enlaces: [{ id: 'a', de: 'cli', a: 'srv' }],
    mensajes: [{ enlace: 'a', sentido: 'ida', tipo: 'conexion', inicio: 0.2, retener: 1, etiqueta: 'new Socket(…)' }, { enlace: 'a', sentido: 'vuelta', tipo: 'respuesta', inicio: 2.6, etiqueta: 'writeUTF("Hola")' }] },
  { ...comun, texto: [], indicadores: [], ciclo: 5,
    piezas: [{ id: 'cli', tipo: 'cliente', en: [0, 2], titulo: 'Cliente' }, { id: 'srv', tipo: 'servidor', en: [4, 0], titulo: 'Recepción', puerto: 5000, estado: 'activo' }, { id: 'h', tipo: 'hilo', en: [6.5, 0], titulo: 'RecepcionHilo-1' }, { id: 'pila', tipo: 'pila', en: [0, -2.6], titulo: 'Almacen', lineas: ['3100', '3101', '3102'] }],
    enlaces: [{ id: 'a', de: 'cli', a: 'srv' }, { id: 'b', de: 'srv', a: 'h', estilo: 'punteado' }],
    mensajes: [{ enlace: 'a', sentido: 'ida', tipo: 'peticion', inicio: 0, etiqueta: 'S12345' }] },
  { ...comun, texto: [], indicadores: [], ciclo: 6,
    piezas: [{ id: 'cli', tipo: 'cliente', en: [0, 2], titulo: 'Cliente' }, { id: 'srv', tipo: 'servidor', en: [4, 0], titulo: 'Catálogo', tono: 'naranja', puerto: 6000, estado: 'error', etiqueta: 'caído' }, { id: 'reg', tipo: 'registro', en: [7, 0], titulo: 'Registro', candado: 'cerrado', lineas: ['1 · S12345', '2 · S20001'], estado: 'espera' }, { id: 'pan', tipo: 'panel', en: [5, 4.4], titulo: 'Tabla de turnos', lineas: ['1 writeUTF → readUTF', '▶ 2 readUTF ← writeUTF'] }],
    enlaces: [{ id: 'a', de: 'cli', a: 'srv' }, { id: 'c', de: 'srv', a: 'reg' }],
    mensajes: [{ enlace: 'a', sentido: 'ida', tipo: 'error', inicio: 0, etiqueta: 'rehusada', falla: true }, { enlace: 'c', sentido: 'ida', tipo: 'peticion', inicio: 1.5, retener: 1.5, etiqueta: 'put(…)' }] },
];
