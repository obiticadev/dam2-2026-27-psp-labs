import { SEMANA } from './semana.ts';
import type { Enlace, Indicador, Leccion, Pieza } from './tipos.ts';

const PUERTOS = [3103, 3102, 3101, 3100];
const CLIENTES = [3, 3, 2, 4];
const FILA = 2.3;

/** Taquilla 1 a 4: la 1 saca el 3103, que es la cima de la pila. */
const taquilla = (n: number, mas: Partial<Pieza> = {}): Pieza => ({ id: `taq-${n}`, tipo: 'servidor', en: [0, (n - 1) * FILA], titulo: `Taquilla ${n}`, puerto: PUERTOS[n - 1], ...mas });
const sinPuerto = (n: number, mas: Partial<Pieza> = {}) => taquilla(n, { puerto: undefined, estado: 'apagado', ...mas });
const pila = (...lineas: string[]): Pieza => ({ id: 'pila', tipo: 'pila', en: [4, 1.5 * FILA], titulo: 'Almacen', lineas });
const alAlmacen = (n: number, mas: Partial<Enlace> = {}): Enlace => ({ id: `alm-${n}`, de: `taq-${n}`, a: 'pila', codo: 2, ...mas });
const grupo = (n: number, mas: Partial<Pieza> = {}): Pieza => ({ id: `grupo-${n}`, tipo: 'hilo', en: [4, (n - 1) * FILA], titulo: `${CLIENTES[n - 1]} clientes`, ...mas });
const aTaquilla = (n: number): Enlace => ({ id: `cli-${n}`, de: `grupo-${n}`, a: `taq-${n}` });
const consola = (titulo: string, ...lineas: string[]): Pieza => ({ id: 'consola', tipo: 'panel', en: [0, 0], titulo, lineas });
const TODAS = [1, 2, 3, 4];
const estado = (libres: string, atendidos: string, main: string, nivel?: Indicador['nivel']): Indicador[] => [
  { nombre: 'Puertos libres', valor: libres },
  { nombre: 'Atendidos', valor: atendidos },
  { nombre: 'Hilo main', valor: main, nivel },
];

export const taquillas: Leccion = {
  ...SEMANA[1]!,
  resumen: 'Cuatro taquillas sacan su puerto de una pila compartida, atienden a doce clientes y lo devuelven.',
  pasos: [
    {
      titulo: 'Cuatro taquillas y cuatro puertos', corto: 'El problema', etiqueta: 'Problema',
      texto: [
        'Un solo programa lanza cuatro hilos <code>Taquilla</code>. Cada uno es un servidor y necesita un puerto distinto, pero ninguno sabe cuál le toca.',
        'La clase <code>Almacen</code> guarda los cuatro puertos en una <strong>pila</strong>. Se metieron en orden, así que el último, el 3103, está en la cima.',
      ],
      idea: 'Una pila devuelve primero lo último que entró. La primera taquilla que llegue se lleva el 3103.',
      indicadores: estado('4', '0 / 12', 'lanza taquillas'),
      piezas: [...TODAS.map((n) => sinPuerto(n)), pila('3100', '3101', '3102', '3103')],
      enlaces: [], mensajes: [], ciclo: 4,
      descripcion: 'Cuatro taquillas sin puerto y una pila llamada Almacen con los puertos 3100, 3101, 3102 y 3103.',
    },
    {
      titulo: 'La primera saca un puerto', corto: 'pop()', etiqueta: 'Técnica',
      texto: [
        'La taquilla 1 llama a <code>pop()</code>: recibe el 3103 y ese puerto desaparece de la pila. Nadie más podrá usarlo.',
        'El orden de llegada lo decide el sistema. En tu ejecución, la primera puede ser otra taquilla.',
      ],
      cambios: [{ signo: '-', texto: '3103 sale de la pila' }, { signo: '~', texto: 'Puertos libres 4 → 3' }],
      indicadores: estado('3', '0 / 12', 'lanza taquillas'),
      piezas: [taquilla(1, { estado: 'activo' }), ...[2, 3, 4].map((n) => sinPuerto(n)), pila('3100', '3101', '3102')],
      enlaces: [alAlmacen(1)],
      mensajes: [
        { enlace: 'alm-1', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: 'pop()' },
        { enlace: 'alm-1', sentido: 'vuelta', tipo: 'respuesta', inicio: 2.3, etiqueta: '3103' },
      ],
      ciclo: 5,
      pista: { texto: 'La pila y sus métodos son de la clase, no de un objeto: así todos los hilos ven la misma. ¿Qué palabra clave lo consigue?', plantilla: 'pila-puertos', nombre: 'Pila de puertos' },
      descripcion: 'La taquilla 1 pide un puerto a la pila y recibe el 3103. Quedan tres.',
    },
    {
      titulo: 'Dos a la vez: una espera', corto: 'Por turnos', etiqueta: 'Técnica',
      texto: [
        'Las taquillas 2 y 3 llegan casi juntas. Con métodos <code>static synchronized</code>, solo un hilo puede estar dentro de <code>Almacen</code>; el otro espera en la puerta.',
        '<code>Stack</code> ya protege cada <code>pop()</code> suelto, pero no dos operaciones seguidas, como mirar si queda alguno y sacarlo. El método sincronizado protege el bloque entero.',
      ],
      idea: '<code>static synchronized</code> usa un único cerrojo para toda la clase: vale para <code>pop</code> y para <code>push</code>.',
      cambios: [{ signo: '~', texto: 'La taquilla 3 espera a que salga la 2' }],
      indicadores: estado('2', '0 / 12', 'lanza taquillas'),
      piezas: [taquilla(1), taquilla(2, { estado: 'activo' }), sinPuerto(3, { estado: 'espera', etiqueta: 'espera' }), sinPuerto(4), pila('3100', '3101')],
      enlaces: [alAlmacen(2), alAlmacen(3, { estilo: 'punteado' })],
      mensajes: [
        { enlace: 'alm-2', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: 'pop()' },
        { enlace: 'alm-2', sentido: 'vuelta', tipo: 'respuesta', inicio: 2.3, etiqueta: '3102' },
      ],
      ciclo: 5,
      descripcion: 'La taquilla 2 saca el 3102 mientras la taquilla 3 espera su turno.',
    },
    {
      titulo: 'Cuatro servidores escuchando', corto: 'Todas abiertas', etiqueta: 'Técnica',
      texto: [
        'La pila queda vacía. Cada taquilla abre un <code>ServerSocket</code> con su puerto y se detiene en <code>accept()</code>.',
        'El <code>main</code> espera medio segundo antes de lanzar los clientes. Sin esa pausa, alguno podría llamar a una taquilla que aún no ha abierto.',
      ],
      cambios: [{ signo: '~', texto: 'Puertos libres 2 → 0' }, { signo: '+', texto: 'Cuatro <code>ServerSocket</code> abiertos' }],
      indicadores: estado('0', '0 / 12', 'espera 0,5 s', 'aviso'),
      piezas: [...TODAS.map((n) => taquilla(n, { estado: 'activo' })), pila()],
      enlaces: [], mensajes: [], ciclo: 4,
      descripcion: 'Las cuatro taquillas escuchan en los puertos 3103, 3102, 3101 y 3100. La pila está vacía.',
    },
    {
      titulo: 'Doce clientes, cada uno al azar', corto: 'Doce clientes', etiqueta: 'Técnica',
      texto: [
        'El <code>main</code> lanza doce hilos <code>Cliente</code>. Cada uno sortea un puerto entre 3100 y 3103 y se conecta.',
        'El reparto no es parejo: aquí salen 3, 3, 2 y 4. En tu ejecución cambiará, y es normal que una taquilla reciba muchos o ninguno.',
      ],
      aviso: 'En el ejemplo del aula, los clientes miran la cima de la pila con <code>peek()</code> y suelen acabar todos en el mismo puerto. Aquí cada cliente sortea el suyo.',
      cambios: [{ signo: '+', texto: 'Doce hilos <code>Cliente</code>' }],
      indicadores: estado('0', '0 / 12', 'lanza clientes'),
      piezas: [...TODAS.map((n) => taquilla(n, { estado: 'activo' })), ...TODAS.map((n) => grupo(n))],
      enlaces: TODAS.map(aTaquilla),
      mensajes: TODAS.map((n) => ({ enlace: `cli-${n}`, sentido: 'ida', tipo: 'conexion', inicio: 0.1 + n * 0.25 })),
      ciclo: 3.6,
      pista: { texto: 'La base es 3100 y hay cuatro puertos. Busca la fila «Puerto de BASE a BASE+N−1» y cambia los números.', plantilla: 'patron-servidor-azar', nombre: 'Elegir servidor al azar' },
      descripcion: 'Doce clientes repartidos al azar: tres van a la taquilla 1, tres a la 2, dos a la 3 y cuatro a la 4.',
    },
    {
      titulo: 'Cada taquilla atiende su cola', corto: 'Atender', etiqueta: 'Técnica',
      texto: [
        'Cada taquilla responde <code>Te atiende la taquilla p</code>, donde <code>p</code> es su puerto, cierra ese <code>Socket</code> y suma uno a su contador.',
        'Las cuatro trabajan a la vez, pero dentro de cada una los clientes pasan de uno en uno.',
      ],
      idea: 'El contador puede ser una variable del propio hilo: nadie más la toca, así que no hace falta bloquearla.',
      cambios: [{ signo: '~', texto: 'Atendidos 0 → 12' }],
      indicadores: estado('0', '12 / 12', 'espera (join)'),
      piezas: [...TODAS.map((n) => taquilla(n, { estado: 'activo' })), ...TODAS.map((n) => grupo(n, { estado: 'activo' }))],
      enlaces: TODAS.map(aTaquilla),
      mensajes: TODAS.map((n) => ({ enlace: `cli-${n}`, sentido: 'vuelta', tipo: 'respuesta', inicio: 0.1 + n * 0.25, ...(n === 4 && { etiqueta: '… taquilla 3100' }) })),
      ciclo: 3.6,
      pista: { texto: 'Dentro del bucle van <code>accept()</code>, responder y sumar. ¿Quién cierra el <code>Socket</code> de cada cliente en cada vuelta?', plantilla: 'tcp-servidor', nombre: 'Servidor TCP' },
      descripcion: 'Las cuatro taquillas responden a sus clientes a la vez.',
    },
    {
      titulo: 'Tres segundos sin nadie', corto: 'Sin clientes', etiqueta: 'Técnica',
      texto: [
        'Nadie avisa a las taquillas de que ya no vendrán más clientes. Con <code>setSoTimeout(3000)</code>, <code>accept()</code> espera tres segundos como mucho y lanza <code>SocketTimeoutException</code>.',
        'La cuenta vuelve a empezar en cada <code>accept()</code>: son tres segundos seguidos sin clientes, no tres en total.',
      ],
      idea: 'Aquí la excepción no es un fallo: es la señal de cerrar.',
      cambios: [{ signo: '-', texto: 'Los clientes han terminado' }, { signo: '~', texto: 'Las taquillas esperan tres segundos' }],
      indicadores: estado('0', '12 / 12', 'espera (join)'),
      piezas: [...TODAS.map((n) => taquilla(n, { estado: 'espera', etiqueta: '3 s' })), pila()],
      enlaces: [], mensajes: [], ciclo: 4,
      pista: { texto: 'El tiempo se pone en el <code>ServerSocket</code>, una sola vez y antes del bucle. Decide si el <code>catch</code> va dentro o fuera del bucle.', plantilla: 'api-serversocket', nombre: 'API de ServerSocket' },
      descripcion: 'Las cuatro taquillas esperan en accept() con un límite de tres segundos.',
    },
    {
      titulo: 'Los puertos vuelven a la pila', corto: 'push()', etiqueta: 'Técnica',
      texto: [
        'Cada taquilla cierra su <code>ServerSocket</code>, devuelve el puerto con <code>push()</code> y muestra cuántos clientes ha atendido.',
        'El orden de la pila puede cambiar: depende de quién cierre antes. Lo que importa es que estén los cuatro.',
      ],
      aviso: 'Cierra primero y devuelve después. Al revés, otra taquilla podría sacar un puerto que sigue ocupado.',
      cambios: [{ signo: '~', texto: 'Puertos libres 0 → 4' }],
      indicadores: estado('4', '12 / 12', 'espera (join)'),
      piezas: [...TODAS.map((n) => sinPuerto(n, { etiqueta: `${CLIENTES[n - 1]} clientes` })), pila('3102', '3101', '3103', '3100')],
      enlaces: TODAS.map((n) => alAlmacen(n, { estilo: 'punteado' })),
      mensajes: TODAS.map((n) => ({ enlace: `alm-${n}`, sentido: 'ida', tipo: 'respuesta', inicio: 0.1 + n * 0.25 })),
      ciclo: 3.6,
      descripcion: 'Las taquillas se apagan y devuelven sus puertos. La pila vuelve a tener cuatro, en otro orden.',
    },
    {
      titulo: 'Las cuentas cuadran', corto: 'Suman 12', etiqueta: 'Técnica',
      texto: [
        'El <code>main</code> hace <code>join()</code> con todos los hilos y solo entonces muestra la pila. Si la mostrara antes, podría salir a medias.',
        'Es tu comprobación: los cuatro totales suman 12 y la pila tiene cuatro puertos.',
      ],
      idea: '<code>join()</code> significa «espera a que ese hilo termine».',
      cambios: [{ signo: '+', texto: 'La consola muestra los totales' }],
      indicadores: estado('4', '12 / 12', 'termina'),
      piezas: [...TODAS.map((n) => sinPuerto(n)), pila('3102', '3101', '3103', '3100'), consola('Consola', 'Taquilla 3103: 3', 'Taquilla 3102: 3', 'Taquilla 3101: 2', 'Taquilla 3100: 4', '▶ Total 12, 4 puertos')],
      enlaces: [], mensajes: [], ciclo: 4,
      descripcion: 'La consola muestra los totales 3, 3, 2 y 4, que suman 12, y la pila tiene los cuatro puertos.',
    },
    {
      titulo: 'Una quinta taquilla se queda sin puerto', corto: 'Quinta', etiqueta: 'Cuidado',
      texto: [
        'Con cinco taquillas y cuatro puertos, la quinta llamada a <code>pop()</code> encuentra la pila vacía y lanza <code>EmptyStackException</code>.',
        'Ese hilo termina ahí. Los otros cuatro siguen funcionando.',
      ],
      aviso: 'Prueba a lanzar cinco y mira qué hilo falla: no siempre será el que se lanzó el último.',
      cambios: [{ signo: '+', texto: 'Una quinta taquilla' }],
      indicadores: estado('0', '0 / 12', 'lanza taquillas', 'mal'),
      piezas: [...[1, 2, 3].map((n) => taquilla(n)), taquilla(4), { ...sinPuerto(4), id: 'taq-5', titulo: 'Taquilla 5', en: [4, 3 * FILA], estado: 'error', etiqueta: 'EmptyStackException' }, { ...pila(), en: [4, 0.6 * FILA] }],
      enlaces: [{ id: 'alm-5', de: 'taq-5', a: 'pila', estilo: 'punteado' }],
      mensajes: [{ enlace: 'alm-5', sentido: 'ida', tipo: 'error', inicio: 0.2, etiqueta: 'pop()', falla: true }],
      ciclo: 3.6,
      descripcion: 'La quinta taquilla pide un puerto a la pila vacía y recibe EmptyStackException.',
    },
    {
      titulo: 'Ahora, sin mirar', corto: 'Resumen', etiqueta: 'Resumen',
      texto: [
        'Hay tres clases: <code>Almacen</code> reparte los puertos, <code>Taquilla</code> es un hilo servidor y <code>Cliente</code>, un hilo que pregunta una vez.',
        'Dibuja quién llama a quién, escribe los cinco pasos de una taquilla y programa las tres clases y el <code>main</code> desde cero.',
      ],
      idea: 'Un recurso compartido (la pila) se protege. Lo que es de un solo hilo (su puerto, su contador) no lo necesita.',
      indicadores: estado('4 al final', '12', 'join y mostrar'),
      piezas: [taquilla(1, { titulo: 'Taquilla', puerto: undefined, etiqueta: '× 4 hilos', estado: 'activo', en: [0, FILA] }), { ...grupo(1), titulo: 'Cliente × 12', en: [4, FILA] }, { ...pila('…', '3103'), en: [0, 3.2 * FILA] }, consola('Cada taquilla', '1  pop()', '2  new ServerSocket(p)', '3  accept() y responder', '4  timeout: cerrar', '5  push(p) y total')],
      enlaces: [{ id: 'cli-1', de: 'grupo-1', a: 'taq-1' }, { id: 'alm-1', de: 'taq-1', a: 'pila' }],
      mensajes: [
        { enlace: 'cli-1', sentido: 'ida', tipo: 'conexion', inicio: 0.2, etiqueta: 'conexión' },
        { enlace: 'cli-1', sentido: 'vuelta', tipo: 'respuesta', inicio: 2.3, etiqueta: 'respuesta' },
      ],
      ciclo: 5,
      pista: { texto: 'Si dudas con los hilos, compara tu reparto de clases con el del ejemplo, pero no copies sus fallos.', plantilla: 'pila-puertos', nombre: 'Pila de puertos' },
      descripcion: 'Resumen: cada taquilla saca un puerto, abre, atiende, cierra tras tres segundos sin clientes y devuelve el puerto.',
    },
  ],
};
