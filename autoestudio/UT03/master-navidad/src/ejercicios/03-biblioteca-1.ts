import { SEMANA } from './semana.ts';
import type { Enlace, Indicador, Leccion, Pieza } from './tipos.ts';

const FILA = 2.5;
const cliente = (n: number, mas: Partial<Pieza> = {}): Pieza => ({ id: `cli-${n}`, tipo: 'cliente', en: [6.4, (n - 1) * FILA], titulo: `Cliente ${n}`, ...mas });
const principal = (mas: Partial<Pieza> = {}): Pieza => ({ id: 'srv', tipo: 'servidor', en: [0, FILA], titulo: 'Hilo principal', puerto: 2500, ...mas });
const hilo = (n: number, mas: Partial<Pieza> = {}): Pieza => ({ id: `hilo-${n}`, tipo: 'hilo', en: [3, (n - 1) * FILA], titulo: `Hilo ${n}`, estado: 'activo', ...mas });
const consola = (...lineas: string[]): Pieza => ({ id: 'consola', tipo: 'panel', en: [0, 0], titulo: 'Consola del servidor', lineas });
const alPrincipal = (n: number, mas: Partial<Enlace> = {}): Enlace => ({ id: `con-${n}`, de: `cli-${n}`, a: 'srv', codo: 3, ...mas });
const alHilo = (n: number): Enlace => ({ id: `dia-${n}`, de: `cli-${n}`, a: `hilo-${n}` });
const nace = (n: number): Enlace => ({ id: `nace-${n}`, de: `hilo-${n}`, a: 'srv', estilo: 'punteado', codo: 1.5 });
const linea = (n: number) => `Socket[…,port=5100${n},…]`;
const estado = (hilos: string, tiempo: string, main: string, nivel?: Indicador['nivel']): Indicador[] => [
  { nombre: 'Hilos de cliente', valor: hilos },
  { nombre: 'Tres clientes', valor: tiempo },
  { nombre: 'Hilo principal', valor: main, nivel },
];

export const biblioteca1: Leccion = {
  ...SEMANA[2]!,
  resumen: 'La recepción de la biblioteca atiende a varios clientes a la vez, con un hilo para cada uno.',
  pasos: [
    {
      titulo: 'De uno en uno, la cola crece', corto: 'El problema', etiqueta: 'Problema',
      texto: [
        'Atender a cada cliente cuesta dos segundos. Si el servidor lo hace todo en un solo hilo, el tercero espera a que acaben los otros dos: seis segundos en total.',
        'En la recepción del día 1 no se notaba, porque saludar era instantáneo.',
      ],
      aviso: 'El cliente muestra <code>Conectado</code> enseguida aunque nadie lo atienda: el sistema guarda su conexión en una cola. Mira la consola del servidor, no la del cliente.',
      indicadores: estado('0', '6 s', 'ocupado', 'aviso'),
      piezas: [cliente(1, { estado: 'activo' }), cliente(2, { estado: 'espera', etiqueta: 'en cola' }), cliente(3, { estado: 'espera', etiqueta: 'en cola' }), principal({ estado: 'espera', etiqueta: 'atiende 2 s' })],
      enlaces: [alPrincipal(1), alPrincipal(2, { estilo: 'punteado' }), alPrincipal(3, { estilo: 'punteado' })],
      mensajes: [{ enlace: 'con-1', sentido: 'ida', tipo: 'conexion', inicio: 0.2, retener: 1.4 }], ciclo: 4,
      descripcion: 'Un único hilo atiende al cliente 1 mientras los clientes 2 y 3 esperan en cola.',
    },
    {
      titulo: 'El principal solo acepta', corto: 'accept()', etiqueta: 'Técnica',
      texto: [
        'Reparte el trabajo: el hilo principal se queda en la puerta y no hace nada más que <code>accept()</code>.',
        'Llega el cliente 1 y <code>accept()</code> devuelve su <code>Socket</code>. Hasta aquí, igual que siempre. Lo que cambia es quién habla con él.',
      ],
      idea: 'Si quien abre la puerta también atiende, la puerta queda sola.',
      cambios: [{ signo: '~', texto: 'El principal deja de atender' }],
      indicadores: estado('0', '—', 'en accept()'),
      piezas: [cliente(1, { estado: 'activo' }), principal({ estado: 'activo' }), consola('Escucho en 2500')],
      enlaces: [alPrincipal(1)],
      mensajes: [{ enlace: 'con-1', sentido: 'ida', tipo: 'conexion', inicio: 0.2, etiqueta: 'new Socket(…, 2500)' }], ciclo: 3.4,
      pista: { texto: 'El <code>ServerSocket</code> se abre una vez, en un <code>try</code> que englobe el bucle. Dentro del bucle quedan solo dos acciones.', plantilla: 'servidor-concurrente', nombre: 'Servidor concurrente' },
      descripcion: 'El cliente 1 se conecta al hilo principal, que escucha en el puerto 2500.',
    },
    {
      titulo: 'Nace un hilo para ese cliente', corto: 'Nace un hilo', etiqueta: 'Técnica',
      texto: [
        'El principal crea un <code>RecepcionHilo</code>, le entrega el <code>Socket</code> por el constructor y lo pone en marcha con <code>start()</code>.',
        'El hilo muestra el <code>toString()</code> del socket: dirección, puerto remoto y puerto local. Aquí, <code>Socket[addr=/127.0.0.1,port=51001,localport=2500]</code>.',
      ],
      aviso: 'Con <code>run()</code> en lugar de <code>start()</code> no nace ningún hilo: el principal haría el trabajo y volveríamos a la cola.',
      cambios: [{ signo: '+', texto: 'Un <code>RecepcionHilo</code> con el socket del cliente 1' }],
      indicadores: estado('1', '—', 'lanza el hilo'),
      piezas: [cliente(1, { estado: 'activo' }), hilo(1), principal({ estado: 'activo' }), consola('Escucho en 2500', `▶ ${linea(1)}`)],
      enlaces: [alHilo(1), nace(1)], mensajes: [], ciclo: 4,
      pista: { texto: 'Si <code>RecepcionHilo</code> hereda de <code>Thread</code>, no hace falta envolverlo en otro <code>Thread</code>.', plantilla: 'servidor-concurrente', nombre: 'Servidor concurrente' },
      descripcion: 'Un hilo nuevo se queda con la conexión del cliente 1 y muestra los datos de su socket.',
    },
    {
      titulo: 'El principal vuelve a la puerta', corto: 'Vuelve', etiqueta: 'Técnica',
      texto: [
        'Lanzar el hilo es inmediato. Mientras el hilo 1 espera sus dos segundos, el principal ya está otra vez en <code>accept()</code>.',
        'Por eso el siguiente cliente no nota que hay otro dentro.',
      ],
      idea: 'La espera de dos segundos sigue existiendo, pero ahora solo la sufre su propio hilo.',
      cambios: [{ signo: '~', texto: 'El principal espera al siguiente' }],
      indicadores: estado('1', '—', 'en accept()'),
      piezas: [cliente(1, { estado: 'activo' }), hilo(1, { estado: 'espera', etiqueta: '2 s' }), principal({ estado: 'espera', etiqueta: 'accept()' }), consola('Escucho en 2500', linea(1))],
      enlaces: [alHilo(1)], mensajes: [], ciclo: 4,
      descripcion: 'El hilo 1 espera dos segundos y el principal ya está de nuevo en accept().',
    },
    {
      titulo: 'Tres clientes a la vez', corto: 'A la vez', etiqueta: 'Técnica',
      texto: [
        'Llegan los clientes 2 y 3 y cada uno recibe su hilo. Las tres esperas se solapan: todo acaba en unos dos segundos, no en seis.',
        'La consola muestra los tres sockets casi a la vez. El orden puede cambiar de una ejecución a otra.',
      ],
      cambios: [{ signo: '~', texto: 'Hilos 1 → 3' }, { signo: '~', texto: 'Los tres terminan en unos 2 s' }],
      indicadores: estado('3', '≈ 2 s', 'en accept()'),
      piezas: [...[1, 2, 3].flatMap((n) => [cliente(n, { estado: 'activo' }), hilo(n, { etiqueta: '2 s', estado: 'espera' })]), principal({ estado: 'activo' }), consola('Escucho en 2500', linea(1), `▶ ${linea(2)}`, `▶ ${linea(3)}`)],
      enlaces: [1, 2, 3].flatMap((n) => [alHilo(n), nace(n)]),
      mensajes: [1, 2, 3].map((n) => ({ enlace: `dia-${n}`, sentido: 'ida', tipo: 'conexion', inicio: 0.1 + n * 0.2, retener: 0.9 })),
      ciclo: 3.8,
      descripcion: 'Tres clientes atendidos a la vez, cada uno por su hilo.',
    },
    {
      titulo: 'Cada hilo cierra su socket', corto: 'Cerrar', etiqueta: 'Cuidado',
      texto: [
        'Pasados los dos segundos, el hilo cierra el <code>Socket</code> que recibió y termina. El servidor sigue abierto para los siguientes.',
        'El cierre va dentro del hilo. Si lo haces en el principal, justo después de <code>start()</code>, puedes cortar la conexión mientras el hilo todavía la usa.',
      ],
      aviso: 'Quien usa el socket es quien lo cierra. Un <code>try (socket)</code> dentro de <code>run()</code> lo asegura aunque haya un error.',
      cambios: [{ signo: '-', texto: 'Los tres hilos terminan' }],
      indicadores: estado('0', '≈ 2 s', 'en accept()'),
      piezas: [...[1, 2, 3].flatMap((n) => [cliente(n), hilo(n, { estado: 'apagado', titulo: 'Terminado' })]), principal({ estado: 'espera', etiqueta: 'accept()' }), consola('Escucho en 2500', linea(1), linea(2), linea(3))],
      enlaces: [], mensajes: [], ciclo: 4,
      pista: { texto: 'Fíjate en qué método se abre el <code>try</code> con el socket: no es el <code>main</code>.', plantilla: 'servidor-concurrente', nombre: 'Servidor concurrente' },
      descripcion: 'Los tres hilos han cerrado su conexión. El principal sigue en accept().',
    },
    {
      titulo: 'Ahora, sin mirar', corto: 'Resumen', etiqueta: 'Resumen',
      texto: [
        'Son dos programas y tres clases: <code>ServidorRecepcion</code> acepta, <code>RecepcionHilo</code> atiende y <code>Cliente</code> se conecta.',
        'Es la base de los tres pasos siguientes de la biblioteca. Escríbela hasta que te salga sin mirar.',
      ],
      idea: 'Un hilo en la puerta y un hilo por cliente.',
      indicadores: estado('uno por cliente', '≈ 2 s', 'solo acepta'),
      piezas: [cliente(2, { titulo: 'Cliente', estado: 'activo' }), hilo(2, { titulo: 'RecepcionHilo' }), principal({ estado: 'activo' }), consola('1  accept()', '2  new RecepcionHilo(s)', '3  start()', '4  volver a accept()')].map((p) => (p.id === 'consola' ? { ...p, titulo: 'Hilo principal' } : p)),
      enlaces: [alHilo(2), nace(2)],
      mensajes: [{ enlace: 'dia-2', sentido: 'ida', tipo: 'conexion', inicio: 0.2, retener: 1 }], ciclo: 3.6,
      pista: { texto: 'El servidor concurrente de la chuleta añade un diálogo. Aquí todavía no lo necesitas.', plantilla: 'servidor-concurrente', nombre: 'Servidor concurrente' },
      descripcion: 'Resumen: el principal acepta, crea un hilo con el socket, lo arranca y vuelve a aceptar.',
    },
  ],
};
