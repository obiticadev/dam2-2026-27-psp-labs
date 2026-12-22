import { aCatalogo, aRecepcion, aRegistro, catalogo, cliente, panel, recepcion, registro } from './biblioteca.ts';
import { SEMANA } from './semana.ts';
import type { Indicador, Leccion, Pieza } from './tipos.ts';

/** Las dos tablas de turnos, con el turno actual marcado. */
const turnos = (actual = 0): Pieza => panel('Tablas de turnos', ...[
  'Cliente ↔ recepción', [1, 'recepción pregunta'], [2, 'cliente responde'], [5, 'recepción contesta'],
  'Recepción ↔ catálogo', [3, 'recepción reenvía'], [4, 'catálogo contesta'],
].map((l) => (typeof l === 'string' ? l : `${l[0] === actual ? '▶ ' : '  '}${l[0]}  ${l[1]}`)));
const estado = (turno: string, habla: string, anotados: string, nivel?: Indicador['nivel']): Indicador[] => [
  { nombre: 'Turno', valor: turno },
  { nombre: 'Escribe', valor: habla, nivel },
  { nombre: 'Anotados', valor: anotados },
];

export const biblioteca3: Leccion = {
  ...SEMANA[4]!,
  resumen: 'El número de socio va del cliente al catálogo, y la respuesta hace todo el camino de vuelta.',
  pasos: [
    {
      titulo: 'Primero, las tablas de turnos', corto: 'Turnos', etiqueta: 'Problema',
      texto: [
        'Por cada conexión pasan varios mensajes en los dos sentidos. Antes de programar, escribe quién habla en cada turno.',
        'Hay dos conexiones, así que hay dos tablas. La recepción aparece en las dos: es quien une la conversación.',
      ],
      idea: 'Cada <code>writeUTF</code> de un lado tiene enfrente un <code>readUTF</code> en el otro, en el mismo orden.',
      indicadores: estado('0 / 5', '—', '0'),
      piezas: [cliente(), recepcion(), catalogo(), registro(), turnos()],
      enlaces: [aRecepcion({ estilo: 'punteado' }), aCatalogo({ estilo: 'punteado' })], mensajes: [], ciclo: 4,
      pista: { texto: 'Copia el formato de la tabla de tres turnos y haz una para cada conexión.', plantilla: 'tcp-dialogo', nombre: 'Diálogo por turnos' },
      descripcion: 'Cliente, recepción, catálogo y registro. Un panel muestra las dos tablas de turnos.',
    },
    {
      titulo: 'La recepción habla primero', corto: 'Pregunta', etiqueta: 'Técnica',
      texto: [
        'Al conectarse, el cliente no envía nada: lee. La recepción escribe <code>INDICA TU NÚMERO DE SOCIO</code>.',
        'Que el servidor empiece es una decisión del protocolo, no una regla de TCP. Lo importante es que los dos lo sepan.',
      ],
      cambios: [{ signo: '~', texto: 'Turno 1: la recepción escribe' }],
      indicadores: estado('1 / 5', 'recepción', '0'),
      piezas: [cliente({ estado: 'espera', etiqueta: 'readUTF()' }), recepcion({ estado: 'activo' }), catalogo(), registro(), turnos(1)],
      enlaces: [aRecepcion()],
      mensajes: [{ enlace: 'cli-rec', sentido: 'vuelta', tipo: 'respuesta', inicio: 0.2, etiqueta: 'INDICA TU NÚMERO…' }], ciclo: 3.4,
      descripcion: 'La recepción pregunta el número de socio y el cliente espera leyendo.',
    },
    {
      titulo: 'El cliente responde', corto: 'Responde', etiqueta: 'Técnica',
      texto: [
        'El cliente muestra la pregunta, lee el número por teclado y lo envía: <code>S12345</code>.',
        'Mientras la persona teclea, el hilo de la recepción espera en <code>readUTF()</code>. Los demás clientes no lo notan: tienen su propio hilo.',
      ],
      cambios: [{ signo: '~', texto: 'Turno 2: el cliente escribe' }],
      indicadores: estado('2 / 5', 'cliente', '0'),
      piezas: [cliente({ estado: 'activo' }), recepcion({ estado: 'espera', etiqueta: 'readUTF()' }), catalogo(), registro(), turnos(2)],
      enlaces: [aRecepcion()],
      mensajes: [{ enlace: 'cli-rec', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: 'S12345' }], ciclo: 3.4,
      pista: { texto: 'En la columna del cliente, cada turno es una línea. Son tres: leer, escribir y leer.', plantilla: 'tcp-dialogo', nombre: 'Diálogo por turnos' },
      descripcion: 'El cliente envía S12345 a la recepción.',
    },
    {
      titulo: 'La recepción lo reenvía', corto: 'Reenvía', etiqueta: 'Técnica',
      texto: [
        'La recepción abre la conexión con el catálogo elegido al azar, el 6001, y le escribe el mismo número.',
        'El cliente no sabe nada de esto. Sigue conectado a la 5002, esperando en <code>readUTF()</code>.',
      ],
      idea: 'La conexión con el cliente sigue abierta mientras la recepción consulta al catálogo.',
      cambios: [{ signo: '+', texto: 'Conexión 5002 → 6001' }, { signo: '~', texto: 'Turno 3: la recepción escribe' }],
      indicadores: estado('3 / 5', 'recepción', '0'),
      piezas: [cliente({ estado: 'espera', etiqueta: 'readUTF()' }), recepcion({ estado: 'activo' }), catalogo({ estado: 'activo' }), registro(), turnos(3)],
      enlaces: [aRecepcion(), aCatalogo()],
      mensajes: [{ enlace: 'rec-cat', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: 'S12345' }], ciclo: 3.4,
      pista: { texto: 'Necesitas flujos para los dos sockets: cuatro en total. Dales nombres que digan con quién hablan.', plantilla: 'ej-cadena', nombre: 'Ejemplo 8: cadena' },
      descripcion: 'La recepción reenvía S12345 al catálogo 6001 mientras el cliente espera.',
    },
    {
      titulo: 'El catálogo lo anota', corto: 'Anota', etiqueta: 'Técnica',
      texto: [
        'El catálogo lee el número y lo guarda en el <code>Registro</code> del paso 2, con su candado.',
        'Después prepara la respuesta con el número del socio y su propio puerto: así se sabrá qué catálogo ha contestado.',
      ],
      cambios: [{ signo: '~', texto: 'Anotados 0 → 1' }],
      indicadores: estado('3 / 5', 'nadie', '1'),
      piezas: [cliente({ estado: 'espera', etiqueta: 'readUTF()' }), recepcion({ estado: 'espera', etiqueta: 'readUTF()' }), catalogo({ estado: 'activo' }), registro({ candado: 'cerrado', estado: 'activo' }), turnos()],
      enlaces: [aRecepcion(), aCatalogo(), aRegistro()],
      mensajes: [{ enlace: 'cat-reg', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: 'S12345', retener: 0.8 }], ciclo: 3.8,
      descripcion: 'El catálogo guarda S12345 en el registro. El cliente y la recepción esperan la respuesta.',
    },
    {
      titulo: 'La respuesta vuelve a la recepción', corto: 'Vuelve', etiqueta: 'Técnica',
      texto: [
        'El catálogo escribe <code>Socio S12345 anotado en el catálogo 6001</code> y cierra su conexión.',
        'El proyecto del aula se queda a medias aquí: el cliente envía su dato, pero la respuesta no vuelve nunca.',
      ],
      cambios: [{ signo: '~', texto: 'Turno 4: el catálogo escribe' }],
      indicadores: estado('4 / 5', 'catálogo', '1'),
      piezas: [cliente({ estado: 'espera', etiqueta: 'readUTF()' }), recepcion({ estado: 'espera', etiqueta: 'readUTF()' }), catalogo({ estado: 'activo' }), registro(), turnos(4)],
      enlaces: [aRecepcion(), aCatalogo()],
      mensajes: [{ enlace: 'rec-cat', sentido: 'vuelta', tipo: 'respuesta', inicio: 0.2, etiqueta: 'Socio S12345…' }], ciclo: 3.4,
      descripcion: 'El catálogo responde a la recepción que el socio S12345 está anotado en el 6001.',
    },
    {
      titulo: 'Y de la recepción al cliente', corto: 'Al cliente', etiqueta: 'Técnica',
      texto: [
        'La recepción lee la respuesta y la escribe tal cual hacia el cliente, que por fin la muestra.',
        'Ejecútalo varias veces: el número de catálogo cambia entre 6000 y 6003 y nunca se queda colgado.',
      ],
      aviso: 'Cierra los dos sockets de la recepción. Si abres los dos con try-with-resources, se cierran solos, también cuando algo falla.',
      cambios: [{ signo: '-', texto: 'Conexión con el catálogo' }, { signo: '~', texto: 'Turno 5: la recepción escribe' }],
      indicadores: estado('5 / 5', 'recepción', '1'),
      piezas: [cliente({ estado: 'activo' }), recepcion({ estado: 'activo' }), catalogo(), registro(), turnos(5)],
      enlaces: [aRecepcion()],
      mensajes: [{ enlace: 'cli-rec', sentido: 'vuelta', tipo: 'respuesta', inicio: 0.2, etiqueta: 'Socio S12345…' }], ciclo: 3.4,
      pista: { texto: 'Compara el recorrido con el del ejemplo: cliente, intermedio, datos y vuelta.', plantilla: 'ej-cadena', nombre: 'Ejemplo 8: cadena' },
      descripcion: 'La recepción devuelve la respuesta al cliente, que la muestra.',
    },
    {
      titulo: 'Si los dos leen, nadie habla', corto: 'Bloqueo', etiqueta: 'Cuidado',
      texto: [
        'Quita la pregunta del turno 1. El cliente espera leerla y la recepción espera el número: los dos se quedan en <code>readUTF()</code>.',
        'No hay excepción ni mensaje de error. El programa simplemente no avanza.',
      ],
      aviso: 'Si se cuelga, no busques un error de Java: recorre las tablas y busca un <code>readUTF</code> sin su <code>writeUTF</code>.',
      cambios: [{ signo: '-', texto: 'El turno 1' }, { signo: '~', texto: 'Los dos esperan para siempre' }],
      indicadores: estado('atascado', 'nadie', '0', 'mal'),
      piezas: [cliente({ estado: 'espera', etiqueta: 'readUTF()' }), recepcion({ estado: 'espera', etiqueta: 'readUTF()' })],
      enlaces: [aRecepcion()], mensajes: [], ciclo: 4,
      pista: { texto: 'Busca «se quedan colgados» en la tabla de errores.', plantilla: 'errores-frecuentes', nombre: 'Errores frecuentes' },
      descripcion: 'El cliente y la recepción están los dos detenidos en readUTF(). No circula ningún mensaje.',
    },
    {
      titulo: 'Ahora, sin mirar', corto: 'Resumen', etiqueta: 'Resumen',
      texto: [
        'Cinco mensajes y dos conexiones. La recepción lee y escribe en las dos; el cliente y el catálogo, solo en la suya.',
        'Escribe las dos tablas en papel, sin mirar, y traduce cada fila a una línea de código en cada lado.',
      ],
      idea: 'Primero el protocolo, después el código.',
      indicadores: estado('5', 'por turnos', '1 por cliente'),
      piezas: [cliente(), recepcion({ estado: 'activo' }), catalogo(), registro(), turnos()],
      enlaces: [aRecepcion(), aCatalogo()],
      mensajes: [
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'respuesta', inicio: 0.2, etiqueta: '1 pregunta' },
        { enlace: 'cli-rec', sentido: 'ida', tipo: 'peticion', inicio: 1.9, etiqueta: '2 socio' },
        { enlace: 'rec-cat', sentido: 'ida', tipo: 'peticion', inicio: 3.6, etiqueta: '3 socio' },
        { enlace: 'rec-cat', sentido: 'vuelta', tipo: 'respuesta', inicio: 5.3, etiqueta: '4 anotado' },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'respuesta', inicio: 7, etiqueta: '5 anotado' },
      ], ciclo: 9.4,
      pista: { texto: 'Si te atascas, vuelve a la tabla de tres turnos y pregúntate a quién le toca.', plantilla: 'tcp-dialogo', nombre: 'Diálogo por turnos' },
      descripcion: 'Resumen: los cinco mensajes del diálogo recorren las dos conexiones.',
    },
  ],
};
