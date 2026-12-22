import { aCatalogo, aRecepcion, aRegistro, catalogo, cliente, panel, recepcion, registro } from './biblioteca.ts';
import { SEMANA } from './semana.ts';
import type { Indicador, Leccion, Pieza } from './tipos.ts';

const FILA = 2.3;
const CENTRO = 2.3;
/** Las columnas de servidores se centran donde el rombo de los pasos siguientes: así la cámara apenas se mueve. */
const fila = (i: number) => (i - 1.5) * FILA + CENTRO;
const recepciones = (mas: (i: number) => Partial<Pieza> = () => ({}), x = 0): Pieza[] => [0, 1, 2, 3].map((i) => recepcion({ en: [x, fila(i)], ...mas(i) }, 5000 + i));
const catalogos = (mas: (i: number) => Partial<Pieza> = () => ({}), x = 4): Pieza[] => [0, 1, 2, 3].map((i) => catalogo({ en: [x, fila(i)], ...mas(i) }, 6000 + i));
const ENTRADAS = ['1  52011 → 6001', '2  52012 → 6003', '3  52013 → 6001', '4  52014 → 6000', '5  52015 → 6002', '6  52016 → 6003'];
const estado = (rec: string, cat: string, lista: string, nivel?: Indicador['nivel']): Indicador[] => [
  { nombre: 'Recepción', valor: rec, nivel },
  { nombre: 'Catálogo', valor: cat },
  { nombre: 'Lista', valor: lista },
];

export const biblioteca2: Leccion = {
  ...SEMANA[3]!,
  resumen: 'Cuatro recepciones pasan los avisos a cuatro catálogos, y todos los catálogos escriben en la misma lista.',
  pasos: [
    {
      titulo: 'Cuatro recepciones en un programa', corto: 'Recepciones', etiqueta: 'Problema',
      texto: [
        'La biblioteca crece: <code>ServidorRecepcion</code> abre ahora los puertos 5000, 5001, 5002 y 5003.',
        'Un <code>ServerSocket</code> escucha en un solo puerto, así que hacen falta cuatro, cada uno en su hilo. En un único hilo, el primer <code>accept()</code> dejaría sin abrir los demás.',
      ],
      idea: 'Rango de puertos: un número base, 5000, más un índice de 0 a 3.',
      indicadores: estado('5000–5003', '—', '0'),
      piezas: recepciones(() => ({ estado: 'activo' })), enlaces: [], mensajes: [], ciclo: 4,
      pista: { texto: 'Un <code>for</code> que lance un hilo por puerto. El hilo recibe su puerto por el constructor.', plantilla: 'patron-rango-puertos', nombre: 'Rango de puertos' },
      descripcion: 'Cuatro recepciones escuchan en los puertos 5000, 5001, 5002 y 5003.',
    },
    {
      titulo: 'Y cuatro catálogos en otro', corto: 'Catálogos', etiqueta: 'Técnica',
      texto: [
        '<code>ServidorCatalogo</code> es otro programa, con el mismo esquema en los puertos 6000 a 6003.',
        'Arranca de atrás hacia delante: catálogos, recepciones y clientes. Así, cuando alguien llama, el otro ya escucha.',
      ],
      idea: 'El cliente nunca habla con los catálogos. Solo conoce las recepciones.',
      cambios: [{ signo: '+', texto: 'Cuatro catálogos, 6000–6003' }],
      indicadores: estado('5000–5003', '6000–6003', '0'),
      piezas: [...recepciones(() => ({ estado: 'activo' })), ...catalogos(() => ({ estado: 'activo' }))], enlaces: [], mensajes: [], ciclo: 4,
      pista: { texto: 'Compara tus dos programas con la arquitectura del proyecto del aula: es la misma, con otros nombres y puertos.', plantilla: 'mi-gran-servidor', nombre: 'MiGranServidor' },
      descripcion: 'Cuatro recepciones en 5000 a 5003 y cuatro catálogos en 6000 a 6003.',
    },
    {
      titulo: 'El cliente elige recepción al azar', corto: 'Al azar', etiqueta: 'Técnica',
      texto: [
        'El cliente sortea un índice de 0 a 3 y lo suma a 5000. Aquí sale 2: se conecta a la <strong>5002</strong>.',
        'Esa recepción lanza un hilo para él, como en el paso 1. En tu ejecución saldrá otra.',
      ],
      cambios: [{ signo: '+', texto: 'Un cliente' }, { signo: '~', texto: 'Recepción elegida: 5002' }],
      indicadores: estado('5002', '—', '0'),
      piezas: [...recepciones((i) => ({ estado: i === 2 ? 'activo' : 'normal' })), cliente({ en: [4.4, fila(2)], etiqueta: 'sale el 2', estado: 'activo' })],
      enlaces: [aRecepcion()],
      mensajes: [{ enlace: 'cli-rec', sentido: 'ida', tipo: 'conexion', inicio: 0.2, etiqueta: 'new Socket(…, 5002)' }], ciclo: 3.4,
      pista: { texto: 'La expresión del enunciado es <code>5000 + (int) (Math.random() * 4)</code>. Comprueba a mano qué da con 0,0 y con 0,99.', plantilla: 'patron-servidor-azar', nombre: 'Elegir servidor al azar' },
      descripcion: 'El cliente elige al azar la recepción 5002 y se conecta a ella.',
    },
    {
      titulo: 'La recepción también es cliente', corto: 'Doble papel', etiqueta: 'Técnica',
      texto: [
        'El hilo de la recepción sortea un catálogo, aquí el <strong>6001</strong>, y abre un <code>new Socket</code> hacia él.',
        'Tiene dos sockets a la vez: el que le dio <code>accept()</code>, con el cliente, y el que ha creado, con el catálogo.',
      ],
      idea: 'Servidor y cliente son papeles, no programas. En una conexión espera; en la otra, llama.',
      cambios: [{ signo: '+', texto: 'Conexión 5002 → 6001' }],
      indicadores: estado('5002', '6001', '0'),
      piezas: [cliente(), recepcion({ estado: 'activo' }), catalogo({ estado: 'activo' })],
      enlaces: [aRecepcion(), aCatalogo()],
      mensajes: [{ enlace: 'rec-cat', sentido: 'ida', tipo: 'conexion', inicio: 0.2, etiqueta: 'new Socket(…, 6001)' }], ciclo: 3.4,
      descripcion: 'La recepción 5002 mantiene la conexión con el cliente y abre otra hacia el catálogo 6001.',
    },
    {
      titulo: 'Guardar con el candado echado', corto: 'Guardar', etiqueta: 'Técnica',
      texto: [
        'El catálogo guarda el <code>toString()</code> de su socket en la lista de <code>Registro</code>. Antes cierra el candado con <code>lock()</code> y después lo abre con <code>unlock()</code>.',
        'La lista es <code>static</code>: hay una sola para los cuatro catálogos, porque son hilos del mismo programa.',
      ],
      aviso: 'El <code>unlock()</code> va en un <code>finally</code>. Si falla algo antes de llegar a él, el candado se queda cerrado para siempre.',
      cambios: [{ signo: '~', texto: 'Lista 0 → 1' }],
      indicadores: estado('5002', '6001', '1'),
      piezas: [cliente(), recepcion(), catalogo({ estado: 'activo' }), registro({ candado: 'cerrado', estado: 'activo' }), panel('Lista de Registro', `▶ ${ENTRADAS[0]}`)],
      enlaces: [aRecepcion(), aCatalogo(), aRegistro()],
      mensajes: [{ enlace: 'cat-reg', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: 'añadir', retener: 0.8 }], ciclo: 3.8,
      pista: { texto: 'La lista y el <code>ReentrantLock</code> son <code>private static final</code>, los dos en <code>Registro</code>. Nadie toca la lista desde fuera.', plantilla: 'registro-compartido', nombre: 'Registro compartido' },
      descripcion: 'El catálogo 6001 cierra el candado y guarda la primera entrada en el registro.',
    },
    {
      titulo: 'Dos catálogos a la vez: uno espera', corto: 'Uno espera', etiqueta: 'Técnica',
      texto: [
        'El 6003 quiere guardar mientras el 6001 tiene el candado. Se detiene en <code>lock()</code> hasta que el otro lo suelta.',
        'Recorrer la lista también necesita el candado. Si la muestras mientras otro hilo añade, puede saltar <code>ConcurrentModificationException</code>.',
      ],
      idea: 'El mismo candado protege todas las operaciones sobre la lista, también las de lectura.',
      cambios: [{ signo: '~', texto: 'El 6003 espera en <code>lock()</code>' }],
      indicadores: estado('5002 y 5000', '6001 y 6003', '1'),
      piezas: [catalogo({ en: [5.4, -0.5], estado: 'activo' }), catalogo({ en: [5.4, 5.1], estado: 'espera', etiqueta: 'lock()' }, 6003), registro({ en: [0, CENTRO], candado: 'cerrado', estado: 'activo' }), panel('Lista de Registro', `▶ ${ENTRADAS[0]}`)],
      enlaces: [aRegistro({ codo: 2.3 }), { id: 'cat3-reg', de: 'cat-6003', a: 'reg', estilo: 'punteado', codo: 2.3 }],
      mensajes: [{ enlace: 'cat-reg', sentido: 'ida', tipo: 'peticion', inicio: 0.2, retener: 1 }], ciclo: 3.6,
      descripcion: 'El catálogo 6001 tiene el candado del registro y el 6003 espera en lock().',
    },
    {
      titulo: 'Seis clientes, una sola lista', corto: 'Seis en lista', etiqueta: 'Técnica',
      texto: [
        'Tras seis clientes, la lista tiene seis entradas, aunque las hayan guardado catálogos distintos.',
        'Cada línea resume un socket: el puerto remoto, que es el de la recepción que llamó, y el del catálogo que atendió. Tu programa mostrará el <code>toString()</code> completo.',
      ],
      aviso: 'Si cada catálogo muestra solo lo suyo, te falta <code>static</code> en la lista o has lanzado cada catálogo como un programa aparte.',
      cambios: [{ signo: '~', texto: 'Lista 1 → 6' }],
      indicadores: estado('al azar', 'al azar', '6'),
      piezas: [...catalogos(() => ({ estado: 'activo' })), registro({ en: [0, CENTRO], estado: 'activo' }), panel('Lista de Registro', ...ENTRADAS)],
      enlaces: [0, 1, 2, 3].map((i) => ({ id: `cat-${i}-reg`, de: `cat-600${i}`, a: 'reg', codo: 2 })),
      mensajes: [0, 1, 2, 3].map((i) => ({ enlace: `cat-${i}-reg`, sentido: 'ida', tipo: 'peticion', inicio: 0.2 + i * 0.5 })), ciclo: 4,
      descripcion: 'Los cuatro catálogos escriben en el mismo registro, que ya tiene seis entradas.',
    },
    {
      titulo: 'El «+ 1» que se salta el primero', corto: 'El + 1', etiqueta: 'Cuidado',
      texto: [
        'El ejemplo del aula calcula <code>Math.random() * 4 + 1</code>. Eso da de 1 a 4: el 5000 no saldrá nunca.',
        'Con tus cuatro recepciones hay otro problema: a veces sale el <strong>5004</strong>, donde no escucha nadie, y el cliente recibe <code>ConnectException</code>.',
      ],
      aviso: 'Un fallo que aparece una de cada cuatro veces parece mala suerte. Comprueba siempre los dos extremos del rango.',
      cambios: [{ signo: '-', texto: 'El 5000 no recibe a nadie' }, { signo: '+', texto: 'Llamadas al 5004, que no existe' }],
      indicadores: estado('5001–5004', '—', '6', 'mal'),
      piezas: [...recepciones((i) => ({ en: [0, i * 1.9 - 1.5], ...(!i && { estado: 'apagado', etiqueta: 'nunca sale' }) })), recepcion({ en: [0, 6.1], titulo: 'Nadie', estado: 'apagado' }, 5004), cliente({ en: [4.4, CENTRO], estado: 'error', etiqueta: 'sale el 4' })],
      enlaces: [aRecepcion({ a: 'rec-5004', estilo: 'punteado', codo: 2 })],
      mensajes: [{ enlace: 'cli-rec', sentido: 'ida', tipo: 'error', inicio: 0.2, etiqueta: 'new Socket(…, 5004)', falla: true }], ciclo: 3.6,
      pista: { texto: 'La nota «El aula suma 1» explica el caso con sus propios puertos.', plantilla: 'patron-servidor-azar', nombre: 'Elegir servidor al azar' },
      descripcion: 'Con la expresión del aula, el 5000 nunca se elige y a veces se llama al 5004, donde no hay nadie.',
    },
    {
      titulo: 'Ahora, sin mirar', corto: 'Resumen', etiqueta: 'Resumen',
      texto: [
        'Son tres programas en cadena: el cliente llama a una recepción, esta a un catálogo y el catálogo escribe en el registro.',
        'Dibuja las cajas con sus puertos y marca en cada flecha quién llama y quién espera. Después, amplía tu paso 1.',
      ],
      idea: 'Dos sorteos: el del cliente y el del hilo de la recepción. Un registro: el que comparten los catálogos.',
      indicadores: estado('5000–5003', '6000–6003', 'compartida'),
      piezas: [cliente(), recepcion({ etiqueta: '5000–5003', puerto: undefined, estado: 'activo' }), catalogo({ etiqueta: '6000–6003', puerto: undefined, estado: 'activo' }), registro(), panel('Orden de arranque', '1  ServidorCatalogo', '2  ServidorRecepcion', '3  Cliente (× 6)')],
      enlaces: [aRecepcion(), aCatalogo(), aRegistro()],
      mensajes: [
        { enlace: 'cli-rec', sentido: 'ida', tipo: 'conexion', inicio: 0.2 },
        { enlace: 'rec-cat', sentido: 'ida', tipo: 'conexion', inicio: 1.8 },
        { enlace: 'cat-reg', sentido: 'ida', tipo: 'peticion', inicio: 3.4 },
      ], ciclo: 5.6,
      pista: { texto: 'Repasa el candado antes de escribir <code>Registro</code>: es la clase que más se repite en los ejercicios que quedan.', plantilla: 'registro-compartido', nombre: 'Registro compartido' },
      descripcion: 'Resumen: cliente, recepción, catálogo y registro en cadena.',
    },
  ],
};
