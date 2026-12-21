import { SEMANA } from './semana.ts';
import type { Enlace, Indicador, Leccion, Pieza } from './tipos.ts';

const cliente = (n: number, mas: Partial<Pieza> = {}): Pieza => ({ id: `cli-${n}`, tipo: 'cliente', en: [0, 0], titulo: `Cliente ${n}`, ...mas });
const servidor = (mas: Partial<Pieza> = {}): Pieza => ({ id: 'srv', tipo: 'servidor', en: [5, 0], titulo: 'Servidor', puerto: 2100, ...mas });
const consola = (...lineas: string[]): Pieza => ({ id: 'consola', tipo: 'panel', en: [2.6, 4.6], titulo: 'Consola del servidor', lineas });
const hilo = (n: number): Enlace => ({ id: 'con', de: `cli-${n}`, a: 'srv' });
const estado = (atendidos: string, puerto: string, valor: string, nivel?: Indicador['nivel']): Indicador[] => [
  { nombre: 'Atendidos', valor: atendidos },
  { nombre: 'Puerto remoto', valor: puerto },
  { nombre: 'Servidor', valor, nivel },
];

export const recepcion: Leccion = {
  ...SEMANA[0]!,
  resumen: 'Un servidor saluda a cuatro clientes, de uno en uno, y enseña desde qué puerto le llama cada uno.',
  pasos: [
    {
      titulo: 'Dos programas que no se conocen', corto: 'El problema', etiqueta: 'Problema',
      texto: [
        'Quieres que un programa salude a otros cuatro. Son procesos distintos: no comparten variables ni memoria, así que solo pueden hablar por la red.',
        'Uno hace de <strong>servidor</strong>: espera en un puerto conocido, el 2100. Los otros son <strong>clientes</strong>: saben a qué equipo y a qué puerto llamar.',
      ],
      idea: 'El servidor espera y el cliente llama. Por eso el servidor se arranca siempre primero.',
      indicadores: estado('0 / 4', '—', 'apagado'),
      piezas: [cliente(1), servidor({ estado: 'apagado' })],
      enlaces: [{ ...hilo(1), estilo: 'punteado' }], mensajes: [], ciclo: 4,
      descripcion: 'Un cliente y un servidor apagado, en el puerto 2100, todavía sin conexión.',
    },
    {
      titulo: 'El servidor abre su puerto', corto: 'Abrir el 2100', etiqueta: 'Técnica',
      texto: [
        'Al crear un <code>ServerSocket</code>, el sistema reserva el puerto 2100 para tu programa. Desde ese momento, otros programas pueden llamar.',
        'El <code>ServerSocket</code> no sirve para hablar. Es la puerta de entrada: solo recibe llamadas.',
      ],
      aviso: 'Si otro programa ya usa ese puerto, el constructor lanza <code>BindException</code>.',
      cambios: [{ signo: '+', texto: 'Puerto 2100 ocupado por tu servidor' }],
      indicadores: estado('0 / 4', '—', 'escuchando'),
      piezas: [cliente(1), servidor({ estado: 'activo' }), consola('Escucho en 2100')],
      enlaces: [{ ...hilo(1), estilo: 'punteado' }], mensajes: [], ciclo: 4,
      pista: { texto: 'Necesitas una sola línea con <code>new ServerSocket(…)</code>. Piensa dónde se cierra: hay una forma del <code>try</code> que lo hace por ti.', plantilla: 'tcp-ejemplo-tres-clientes', nombre: 'Tres clientes en secuencia' },
      descripcion: 'El servidor está activo en el puerto 2100. La consola muestra «Escucho en 2100».',
    },
    {
      titulo: 'accept() se queda esperando', corto: 'Esperar', etiqueta: 'Técnica',
      texto: [
        'El servidor llama a <code>accept()</code> y se detiene en esa línea. No gasta procesador ni pasa a la siguiente: espera a que alguien se conecte.',
        'Es normal que el programa parezca colgado. Todavía no hay clientes.',
      ],
      idea: 'Un método <strong>bloqueante</strong> no devuelve nada hasta que ocurre lo que espera.',
      cambios: [{ signo: '~', texto: 'El servidor pasa a esperar en <code>accept()</code>' }],
      indicadores: estado('0 / 4', '—', 'en accept()', 'aviso'),
      piezas: [cliente(1), servidor({ estado: 'espera', etiqueta: 'accept()' }), consola('Escucho en 2100', '▶ esperando…')],
      enlaces: [{ ...hilo(1), estilo: 'punteado' }], mensajes: [], ciclo: 4,
      descripcion: 'El servidor está detenido en accept(), a la espera de un cliente.',
    },
    {
      titulo: 'Llega el cliente 1', corto: 'Se conecta', etiqueta: 'Técnica',
      texto: [
        'El cliente crea <code>new Socket("localhost", 2100)</code>. El servidor despierta: <code>accept()</code> le devuelve un <code>Socket</code> nuevo, solo para hablar con ese cliente.',
        'El cliente también tiene un puerto. No lo eliges tú: se lo da el sistema, aquí el <strong>51001</strong>. El servidor lo ve como puerto <em>remoto</em>; para el cliente es su puerto <em>local</em>.',
      ],
      idea: 'Una conexión une dos extremos, cada uno con su IP y su puerto: 51001 ↔ 2100.',
      cambios: [{ signo: '+', texto: 'Un <code>Socket</code> para el cliente 1' }, { signo: '~', texto: 'Puerto remoto — → 51001' }],
      indicadores: estado('0 / 4', '51001', 'conectado'),
      piezas: [cliente(1, { etiqueta: 'local 51001', estado: 'activo' }), servidor({ estado: 'activo' }), consola('Escucho en 2100', '▶ 127.0.0.1, puerto 51001')],
      enlaces: [hilo(1)],
      mensajes: [{ enlace: 'con', sentido: 'ida', tipo: 'conexion', inicio: 0.4, etiqueta: 'new Socket(…, 2100)' }],
      ciclo: 3,
      pista: { texto: 'El <code>Socket</code> que devuelve <code>accept()</code> tiene métodos para la dirección y el puerto del otro extremo. Busca cuál da el <em>remoto</em> y cuál el <em>local</em>.', plantilla: 'tcp-datos-socket', nombre: 'Datos de un socket' },
      descripcion: 'El cliente 1, con puerto local 51001, se conecta al servidor. La consola del servidor muestra 127.0.0.1 y el puerto 51001.',
    },
    {
      titulo: 'Un saludo y se cierra', corto: 'Saludar', etiqueta: 'Técnica',
      texto: [
        'El servidor escribe <code>Hola, eres el cliente 1</code> y el cliente lo lee. Es el patrón más sencillo: un solo mensaje, en un solo sentido.',
        'Después, el servidor cierra <strong>ese</strong> <code>Socket</code>. El <code>ServerSocket</code> sigue abierto, porque faltan tres clientes.',
      ],
      idea: 'Lo que uno escribe con <code>writeUTF</code>, el otro lo lee con <code>readUTF</code>. Siempre en parejas.',
      cambios: [{ signo: '~', texto: 'Atendidos 0 → 1' }],
      indicadores: estado('1 / 4', '51001', 'saludando'),
      piezas: [cliente(1, { etiqueta: 'local 51001', estado: 'activo' }), servidor({ estado: 'activo' }), consola('Escucho en 2100', '127.0.0.1, puerto 51001')],
      enlaces: [hilo(1)],
      mensajes: [{ enlace: 'con', sentido: 'vuelta', tipo: 'respuesta', inicio: 0.4, etiqueta: 'Hola, eres el cliente 1' }],
      ciclo: 3,
      pista: { texto: 'Envuelve <code>getOutputStream()</code> en un flujo que sepa escribir texto. En el cliente, el flujo contrario.', plantilla: 'tcp-flujos', nombre: 'Flujos de entrada y salida' },
      descripcion: 'El servidor envía «Hola, eres el cliente 1» al cliente.',
    },
    {
      titulo: 'El siguiente, desde otro puerto', corto: 'Cliente 2', etiqueta: 'Técnica',
      texto: [
        'El servidor vuelve a <code>accept()</code> y atiende al cliente 2. El código es el mismo; cambian el número del saludo y el puerto remoto: ahora, <strong>51002</strong>.',
        'El puerto del servidor sigue siendo el 2100. Lo que distingue a los clientes es su propio puerto.',
      ],
      idea: 'De uno en uno: el cliente 3 no se atiende hasta terminar con el 2.',
      cambios: [{ signo: '~', texto: 'Atendidos 1 → 2' }, { signo: '~', texto: 'Puerto remoto 51001 → 51002' }],
      indicadores: estado('2 / 4', '51002', 'saludando'),
      piezas: [cliente(2, { etiqueta: 'local 51002', estado: 'activo' }), servidor({ estado: 'activo' }), consola('Escucho en 2100', '127.0.0.1, puerto 51001', '▶ 127.0.0.1, puerto 51002')],
      enlaces: [hilo(2)],
      mensajes: [
        { enlace: 'con', sentido: 'ida', tipo: 'conexion', inicio: 0.4, etiqueta: 'new Socket(…, 2100)' },
        { enlace: 'con', sentido: 'vuelta', tipo: 'respuesta', inicio: 1.9, etiqueta: 'Hola, eres el cliente 2' },
      ],
      ciclo: 4.2,
      pista: { texto: 'Sabes cuántos clientes habrá: ¿qué bucle encaja mejor que <code>while (true)</code>? Decide qué líneas van dentro y cuáles fuera.', plantilla: 'tcp-ejemplo-tres-clientes', nombre: 'Tres clientes en secuencia' },
      descripcion: 'El cliente 2, con puerto local 51002, se conecta y recibe su saludo. La consola ya tiene dos clientes.',
    },
    {
      titulo: 'Tras el cuarto, el servidor termina', corto: 'Terminar', etiqueta: 'Técnica',
      texto: [
        'Al salir del bucle se cierra el <code>ServerSocket</code>, el puerto 2100 queda libre y el programa acaba.',
        'Este ejercicio pide un final claro. El ejemplo del aula usa <code>while (true)</code> y no termina nunca: no copies esa parte.',
      ],
      cambios: [{ signo: '~', texto: 'Atendidos 2 → 4' }, { signo: '-', texto: 'Puerto 2100 liberado' }],
      indicadores: estado('4 / 4', '51004', 'terminado'),
      piezas: [cliente(4, { etiqueta: 'local 51004' }), servidor({ estado: 'apagado' }), consola('127.0.0.1, puerto 51001', '127.0.0.1, puerto 51002', '127.0.0.1, puerto 51003', '127.0.0.1, puerto 51004')],
      enlaces: [{ ...hilo(4), estilo: 'punteado' }], mensajes: [], ciclo: 4,
      descripcion: 'El servidor ha atendido a cuatro clientes, con los puertos 51001 a 51004, y se ha apagado.',
    },
    {
      titulo: 'Un quinto cliente llama a nadie', corto: 'Quinto cliente', etiqueta: 'Cuidado',
      texto: [
        'Nadie escucha ya en el 2100. El sistema rechaza la llamada y <code>new Socket</code> lanza <code>ConnectException</code>.',
        'El mensaje es <code>Connection refused</code> o, con Java en español, <code>Conexión rehusada</code>. Verás lo mismo si arrancas el cliente antes que el servidor.',
      ],
      aviso: 'Aquí el fallo es la prueba de que el servidor terminó bien. Provócalo a propósito.',
      cambios: [{ signo: '+', texto: 'Un quinto cliente, sin servidor' }],
      indicadores: estado('4 / 4', '—', 'terminado', 'mal'),
      piezas: [cliente(5, { estado: 'error', etiqueta: 'ConnectException' }), servidor({ estado: 'apagado' })],
      enlaces: [{ ...hilo(5), estilo: 'punteado' }],
      mensajes: [{ enlace: 'con', sentido: 'ida', tipo: 'error', inicio: 0.4, etiqueta: 'new Socket(…, 2100)', falla: true }],
      ciclo: 3.2,
      pista: { texto: 'Busca el síntoma en la tabla de errores: te dice la causa y qué mirar primero.', plantilla: 'errores-frecuentes', nombre: 'Errores frecuentes' },
      descripcion: 'Un quinto cliente intenta conectarse al servidor apagado y recibe ConnectException.',
    },
    {
      titulo: 'Ahora, sin mirar', corto: 'Resumen', etiqueta: 'Resumen',
      texto: [
        'El recorrido completo del servidor: abrir el puerto, repetir cuatro veces «esperar, mostrar, saludar y cerrar», y terminar.',
        'Cierra las pistas, dibuja las dos cajas con sus puertos y escribe los dos programas desde cero.',
      ],
      idea: 'Hay dos clases de socket en el servidor: <code>ServerSocket</code> para recibir llamadas y un <code>Socket</code> por cada cliente.',
      indicadores: estado('4 / 4', 'uno por cliente', 'listo'),
      piezas: [cliente(1, { titulo: 'Cliente', etiqueta: 'puerto del sistema' }), servidor({ estado: 'activo' }), { id: 'turnos', tipo: 'panel', en: [2.6, 4.6], titulo: 'Por cada cliente (× 4)', lineas: ['1  accept()', '2  mostrar IP y puerto', '3  writeUTF → readUTF', '4  cerrar el Socket'] }],
      enlaces: [hilo(1)],
      mensajes: [
        { enlace: 'con', sentido: 'ida', tipo: 'conexion', inicio: 0.4, etiqueta: 'conexión' },
        { enlace: 'con', sentido: 'vuelta', tipo: 'respuesta', inicio: 1.9, etiqueta: 'saludo' },
      ],
      ciclo: 4.2,
      pista: { texto: 'Repasa los parámetros y las excepciones de cada método antes de escribir.', plantilla: 'api-socket', nombre: 'API de Socket' },
      descripcion: 'Resumen: por cada uno de los cuatro clientes, aceptar, mostrar IP y puerto, saludar y cerrar el socket.',
    },
  ],
};
