import { panel } from './biblioteca.ts';
import { SEMANA } from './semana.ts';
import { enPapel } from './simulacro.ts';
import type { Enlace, Indicador, Leccion, Pieza } from './tipos.ts';

const FILA = 3;
const cliente = (mas: Partial<Pieza> = {}): Pieza => ({ id: 'cli', tipo: 'cliente', en: [0, FILA + 4.4], titulo: 'Cliente', ...mas });
const recepcion = (mas: Partial<Pieza> = {}): Pieza => ({ id: 'rec', tipo: 'servidor', en: [0, FILA], titulo: 'Recepción', puerto: 7201, ...mas });
/** Estación 0 a 2, con las citas que lleva. */
const estacion = (i: number, citas: number, mas: Partial<Pieza> = {}): Pieza => ({ id: `est-${i}`, tipo: 'servidor', tono: 'naranja', en: [4.8, i * FILA], titulo: 'Estación', puerto: 8200 + i, etiqueta: `${citas} de 3`, ...mas });
const estaciones = (citas: [number, number, number], mas: (i: number) => Partial<Pieza> = () => ({})) => [0, 1, 2].map((i) => estacion(i, citas[i]!, mas(i)));
const cliRec: Enlace = { id: 'cli-rec', de: 'cli', a: 'rec' };
const aEstacion = (i: number, mas: Partial<Enlace> = {}): Enlace => ({ id: `rec-${i}`, de: 'rec', a: `est-${i}`, codo: 1.6, ...mas });
const estado = (orden: string, respuesta: string, n: string, nivel?: Indicador['nivel']): Indicador[] => [
  { nombre: 'Prueba', valor: orden },
  { nombre: 'Respuesta', valor: respuesta, nivel },
  { nombre: 'Citas', valor: n },
];

export const itv: Leccion = {
  ...SEMANA[8]!,
  resumen: 'Cada estación tiene su propio límite. Si una está llena o caída, la recepción prueba la siguiente en círculo.',
  pasos: [
    enPapel('Hay dos novedades: el límite es <strong>por estación</strong> y la recepción reintenta. Decide dónde vive cada registro y quién lleva el bucle.', estado('—', '—', '0 / 9')),
    {
      titulo: 'Las cajas y sus puertos', corto: 'Cajas', etiqueta: 'Técnica',
      texto: [
        'Tres recepciones, en 7200–7202, y tres estaciones, en 8200–8202. Aquí ves una sola recepción, la 7201, porque el reintento es cosa suya.',
        'El cliente envía dos datos y lee una respuesta. No sabe a cuántas estaciones se ha llamado.',
      ],
      idea: 'El reintento queda escondido en la recepción: la tabla de turnos del cliente no cambia.',
      cambios: [{ signo: '+', texto: 'Recepciones 7200–7202' }, { signo: '+', texto: 'Estaciones 8200–8202' }],
      indicadores: estado('—', '—', '0 / 9'),
      piezas: [cliente(), recepcion({ estado: 'activo' }), ...estaciones([0, 0, 0], () => ({ estado: 'activo' }))],
      enlaces: [cliRec, ...[0, 1, 2].map((i) => aEstacion(i, { estilo: 'punteado' }))],
      mensajes: [{ enlace: 'cli-rec', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: 'matrícula y correo' }], ciclo: 3.4,
      descripcion: 'Un cliente, la recepción 7201 y las estaciones 8200, 8201 y 8202, sin citas.',
    },
    {
      titulo: 'Validar matrícula y correo', corto: 'Validar', etiqueta: 'Técnica',
      texto: [
        'La matrícula son cuatro cifras y tres consonantes. No vale <code>[A-Z]</code>: <code>1234ABC</code> debe fallar, porque la A es vocal.',
        'El correo tiene un nombre, una arroba, un dominio, un punto y al menos dos letras. El punto real se escribe con barra delante; sin ella, vale cualquier carácter.',
      ],
      cambios: [{ signo: '+', texto: 'Dos validaciones en la recepción' }],
      indicadores: estado('ninguna', 'FORMATO INCORRECTO', '0 / 9', 'mal'),
      piezas: [cliente({ estado: 'error', etiqueta: '1234ABC' }), recepcion({ estado: 'activo' }), ...estaciones([0, 0, 0]), panel('Validación', '1234BCD        pasa', '1234ABC        no', 'ana@correo.es  pasa', 'ana@correo     no')],
      enlaces: [cliRec],
      mensajes: [
        { enlace: 'cli-rec', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: '1234ABC' },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'error', inicio: 2.3, etiqueta: 'FORMATO INCORRECTO' },
      ], ciclo: 5,
      pista: { texto: 'Escribe las consonantes una a una entre corchetes: son todas menos las cinco vocales. La expresión del ejercicio, en la chuleta, no incluye ni la Ñ ni la Q.', plantilla: 'validar-datos', nombre: 'Validar datos' },
      descripcion: 'La recepción rechaza la matrícula 1234ABC sin llamar a ninguna estación.',
    },
    {
      titulo: 'Un registro para cada estación', corto: 'Registros', etiqueta: 'Técnica',
      texto: [
        'En los ejercicios anteriores todos compartían un registro <code>static</code>. Aquí eso daría tres citas en total, no tres por estación.',
        'Crea un objeto registro por puerto y pásalo por el constructor a los hilos de ese puerto. Sus datos y su candado ya no son <code>static</code>.',
      ],
      idea: 'Antes de escribir <code>static</code>, pregúntate quién debe compartir el dato: ¿todos o solo los de un puerto?',
      cambios: [{ signo: '~', texto: 'Un registro común → uno por estación' }],
      indicadores: estado('—', '—', '0 / 9'),
      piezas: [cliente(), recepcion(), ...estaciones([0, 0, 0], () => ({ estado: 'activo' })), panel('Tres objetos', '8200  su registro', '8201  su registro', '8202  su registro')],
      enlaces: [cliRec, ...[0, 1, 2].map((i) => aEstacion(i, { estilo: 'punteado' }))], mensajes: [], ciclo: 4,
      descripcion: 'Cada estación lleva su propio registro, con un límite de tres citas.',
    },
    {
      titulo: 'La primera, al azar', corto: 'Al azar', etiqueta: 'Técnica',
      texto: [
        'La recepción sortea <code>primero</code> entre 0 y 2. Sale 1: llama a la 8201, que tiene sitio.',
        'La estación guarda la cita y el cliente recibe <code>CITA EN ESTACIÓN 8201</code>.',
      ],
      cambios: [{ signo: '~', texto: 'Citas en la 8201: 0 → 1' }],
      indicadores: estado('8201', 'CITA EN 8201', '1 / 9'),
      piezas: [cliente({ estado: 'activo' }), recepcion({ estado: 'activo' }), ...estaciones([0, 1, 0], (i) => ({ estado: i === 1 ? 'activo' : 'normal' }))],
      enlaces: [cliRec, aEstacion(1)],
      mensajes: [
        { enlace: 'rec-1', sentido: 'ida', tipo: 'peticion', inicio: 0.2 },
        { enlace: 'rec-1', sentido: 'vuelta', tipo: 'respuesta', inicio: 1.9 },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'respuesta', inicio: 3.6, etiqueta: 'CITA EN ESTACIÓN 8201' },
      ], ciclo: 6,
      descripcion: 'La recepción elige al azar la estación 8201, que guarda la cita.',
    },
    {
      titulo: 'SIN HUECO: a la siguiente', corto: 'Sin hueco', etiqueta: 'Técnica',
      texto: [
        'Más tarde vuelve a salir la 8201, que ya tiene tres citas y responde <code>SIN HUECO</code>. La recepción no se lo cuenta al cliente: prueba la 8202.',
        'Cada intento es una conexión nueva, que se abre y se cierra dentro del bucle.',
      ],
      idea: '<code>SIN HUECO</code> es un mensaje entre servidores. El cliente solo ve el resultado final.',
      cambios: [{ signo: '~', texto: 'La 8201 está llena' }, { signo: '~', texto: 'Segundo intento: 8202' }],
      indicadores: estado('8201, 8202', 'CITA EN 8202', '6 / 9'),
      piezas: [cliente({ estado: 'activo' }), recepcion({ estado: 'activo' }), ...estaciones([1, 3, 2], (i) => (i === 1 ? { estado: 'error' } : i === 2 ? { estado: 'activo' } : {}))],
      enlaces: [cliRec, aEstacion(1), aEstacion(2)],
      mensajes: [
        { enlace: 'rec-1', sentido: 'ida', tipo: 'peticion', inicio: 0.2 },
        { enlace: 'rec-1', sentido: 'vuelta', tipo: 'error', inicio: 1.9 },
        { enlace: 'rec-2', sentido: 'ida', tipo: 'peticion', inicio: 3.6 },
        { enlace: 'rec-2', sentido: 'vuelta', tipo: 'respuesta', inicio: 5.3 },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'respuesta', inicio: 7, etiqueta: 'CITA EN ESTACIÓN 8202' },
      ], ciclo: 9.4,
      pista: { texto: 'El bucle de la plantilla para cuando consigue enviar. El tuyo para cuando consigue <strong>cita</strong>: la condición cambia.', plantilla: 'patron-servidor-azar', nombre: 'Elegir servidor al azar' },
      descripcion: 'La estación 8201 responde SIN HUECO y la recepción consigue la cita en la 8202.',
    },
    {
      titulo: 'Estación caída: también a la siguiente', corto: 'Caída', etiqueta: 'Técnica',
      texto: [
        'Ahora la 8200 está apagada y <code>new Socket</code> lanza <code>ConnectException</code>. No hay respuesta que leer, pero la decisión es la misma: probar otra.',
        'Son dos fallos distintos en dos sitios distintos: uno llega como texto y el otro como excepción.',
      ],
      aviso: 'El <code>try</code> de la conexión va <strong>dentro</strong> del bucle. Si está fuera, la primera estación caída termina con todos los intentos.',
      cambios: [{ signo: '-', texto: 'Estación 8200, apagada' }, { signo: '~', texto: 'Segundo intento: 8201' }],
      indicadores: estado('8200, 8201', 'CITA EN 8201', '1 / 6', 'aviso'),
      piezas: [cliente({ estado: 'activo' }), recepcion({ estado: 'activo' }), estacion(0, 0, { estado: 'apagado', etiqueta: 'parada' }), estacion(1, 1, { estado: 'activo' }), estacion(2, 0)],
      enlaces: [cliRec, aEstacion(0, { estilo: 'punteado' }), aEstacion(1)],
      mensajes: [
        { enlace: 'rec-0', sentido: 'ida', tipo: 'error', inicio: 0.2, falla: true },
        { enlace: 'rec-1', sentido: 'ida', tipo: 'peticion', inicio: 2.3 },
        { enlace: 'rec-1', sentido: 'vuelta', tipo: 'respuesta', inicio: 4 },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'respuesta', inicio: 5.7, etiqueta: 'CITA EN ESTACIÓN 8201' },
      ], ciclo: 8,
      pista: { texto: 'En «Enviar a todos», un servidor caído no detiene el recorrido. Mira dónde está su <code>catch</code>.', plantilla: 'patron-enviar-a-todos', nombre: 'Enviar a todos los servidores' },
      descripcion: 'La estación 8200 está parada. La recepción recibe ConnectException y prueba la 8201.',
    },
    {
      titulo: 'En círculo, no desde el principio', corto: 'En círculo', etiqueta: 'Técnica',
      texto: [
        'El índice de cada intento es <code>(primero + i) % 3</code>. Si <code>primero</code> es 2, el orden es 8202, 8200 y 8201: tras la última, vuelve a la primera.',
        'El resto de dividir entre 3 siempre da 0, 1 o 2, así que el puerto nunca se sale del rango.',
      ],
      aviso: 'Si empiezas siempre por la 8200, funcionará, pero se llenará antes que las demás.',
      cambios: [{ signo: '~', texto: 'Orden según el sorteo' }],
      indicadores: estado('8202, 8200, 8201', '—', '—'),
      piezas: [cliente(), recepcion({ estado: 'activo', etiqueta: 'sale el 2' }), ...estaciones([0, 0, 0], (i) => ({ etiqueta: ['intento 2', 'intento 3', 'intento 1'][i], estado: 'activo' })), panel('(primero + i) % 3', 'sale 0: 0, 1, 2', 'sale 1: 1, 2, 0', '▶ sale 2: 2, 0, 1')],
      enlaces: [0, 1, 2].map((i) => aEstacion(i)),
      mensajes: [2, 0, 1].map((i, n) => ({ enlace: `rec-${i}`, sentido: 'ida', tipo: 'peticion', inicio: 0.2 + n * 1.6 })), ciclo: 5.6,
      descripcion: 'Si el sorteo da 2, la recepción prueba las estaciones 8202, 8200 y 8201, en ese orden.',
    },
    {
      titulo: 'La décima: COMPLETO', corto: 'Completo', etiqueta: 'Técnica',
      texto: [
        'Nueve citas llenan las tres estaciones. La décima recorre las tres, recibe tres veces <code>SIN HUECO</code> y sale del bucle sin cita.',
        'Solo entonces la recepción responde <code>COMPLETO</code>. Ninguna estación puede decirlo: cada una conoce solo lo suyo.',
      ],
      cambios: [{ signo: '~', texto: 'Citas: 9 de 9' }, { signo: '~', texto: 'Respuesta: COMPLETO' }],
      indicadores: estado('las tres', 'COMPLETO', '9 / 9', 'mal'),
      piezas: [cliente({ estado: 'activo' }), recepcion({ estado: 'activo' }), ...estaciones([3, 3, 3], () => ({ estado: 'error' }))],
      enlaces: [cliRec, ...[0, 1, 2].map((i) => aEstacion(i))],
      mensajes: [
        ...[1, 2, 0].map((i, n) => ({ enlace: `rec-${i}`, sentido: 'vuelta' as const, tipo: 'error' as const, inicio: 0.2 + n * 1.6 })),
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'error', inicio: 5, etiqueta: 'COMPLETO' },
      ], ciclo: 7.4,
      descripcion: 'Las tres estaciones están llenas y la décima petición recibe COMPLETO.',
    },
    {
      titulo: 'Con una parada, caben seis', corto: 'Caben seis', etiqueta: 'Cuidado',
      texto: [
        'Repite la prueba con la 8200 apagada desde el principio: caben seis citas y la séptima recibe <code>COMPLETO</code>.',
        'Es la mejor prueba del ejercicio, porque mezcla los dos fallos: una estación que no contesta y dos que no tienen hueco.',
      ],
      aviso: 'Si te caben menos de seis, sospecha del <code>catch</code>: seguramente sale del bucle en lugar de seguir.',
      cambios: [{ signo: '-', texto: 'Estación 8200' }, { signo: '~', texto: 'Límite real 9 → 6' }],
      indicadores: estado('las tres', 'COMPLETO', '6 / 6', 'mal'),
      piezas: [cliente({ estado: 'activo' }), recepcion({ estado: 'activo' }), estacion(0, 0, { estado: 'apagado', etiqueta: 'parada' }), estacion(1, 3, { estado: 'error' }), estacion(2, 3, { estado: 'error' })],
      enlaces: [cliRec, aEstacion(0, { estilo: 'punteado' }), aEstacion(1), aEstacion(2)],
      mensajes: [
        { enlace: 'rec-0', sentido: 'ida', tipo: 'error', inicio: 0.2, falla: true },
        { enlace: 'rec-1', sentido: 'vuelta', tipo: 'error', inicio: 2.3 },
        { enlace: 'rec-2', sentido: 'vuelta', tipo: 'error', inicio: 3.9 },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'error', inicio: 5.6, etiqueta: 'COMPLETO' },
      ], ciclo: 8,
      descripcion: 'Con la 8200 parada y las otras dos llenas, la séptima petición recibe COMPLETO.',
    },
    {
      titulo: 'El último, sin red', corto: 'Resumen', etiqueta: 'Resumen',
      texto: [
        'Este simulacro reúne todo lo de la semana y añade el reintento. Si lo escribes sin mirar, dominas la parte de TCP de la UT03.',
        'Prográmalo desde cero y pasa las tres comprobaciones, también la de la estación parada.',
      ],
      idea: 'El bucle termina por dos motivos: hay cita o no quedan estaciones.',
      indicadores: estado('en círculo', '3 posibles', '3 por estación'),
      piezas: [cliente(), recepcion({ estado: 'activo' }), ...estaciones([1, 2, 1], () => ({ estado: 'activo' })), panel('Cada intento', '1  abrir la conexión', '2  enviar los dos datos', '3  leer la respuesta', '4  ¿cita? terminar', '5  si no, la siguiente')],
      enlaces: [cliRec, ...[0, 1, 2].map((i) => aEstacion(i))],
      mensajes: [
        { enlace: 'cli-rec', sentido: 'ida', tipo: 'peticion', inicio: 0.2 },
        { enlace: 'rec-1', sentido: 'ida', tipo: 'peticion', inicio: 1.8 },
        { enlace: 'rec-1', sentido: 'vuelta', tipo: 'respuesta', inicio: 3.5 },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'respuesta', inicio: 5.1 },
      ], ciclo: 7.2,
      pista: { texto: 'Si solo puedes repasar una cosa antes de empezar, que sea este bucle.', plantilla: 'patron-servidor-azar', nombre: 'Elegir servidor al azar' },
      descripcion: 'Resumen: la recepción prueba estaciones en círculo hasta conseguir cita o quedarse sin estaciones.',
    },
  ],
};
