import { panel } from './biblioteca.ts';
import { SEMANA } from './semana.ts';
import { cliRec, enPapel, escena, recSrv, srvReg } from './simulacro.ts';
import type { Indicador, Leccion } from './tipos.ts';

const { cliente, recepcion, servidor, registro } = escena('Reservas');
const RESERVAS = ['15/03/2027 10:00', '15/03/2027 11:00', '15/03/2027 12:00', '16/03/2027 09:00', '16/03/2027 10:00', '16/03/2027 21:00', '17/03/2027 18:00', '17/03/2027 19:00', '18/03/2027 09:00', '18/03/2027 20:00'];
const reservas = (n: number, marca = false) => panel(`Reservas (${n} de 10)`, ...(n ? RESERVAS.slice(0, n).map((r) => (marca ? `▶ ${r}` : r)) : ['vacío']));
const estado = (pide: string, respuesta: string, n: string, nivel?: Indicador['nivel']): Indicador[] => [
  { nombre: 'Pide', valor: pide },
  { nombre: 'Respuesta', valor: respuesta, nivel },
  { nombre: 'Reservas', valor: n },
];

export const pistas: Leccion = {
  ...SEMANA[6]!,
  resumen: 'Reservar una pista por fecha y hora: la arquitectura de la biblioteca con otros datos y otra clave.',
  pasos: [
    enPapel('Ya conoces la arquitectura: es la de la biblioteca. Céntrate en lo que cambia, que son los datos, las expresiones regulares y la clave.', estado('—', '—', '0 / 10')),
    {
      titulo: 'Las cajas y sus puertos', corto: 'Cajas', etiqueta: 'Técnica',
      texto: [
        'Tres recepciones, en 7000–7002, y tres servidores de reservas, en 8000–8002. Todos atienden con un hilo por cliente y se eligen al azar.',
        'Turnos: el cliente envía la fecha y la hora, la recepción las reenvía y la respuesta hace el camino contrario. Si quieres, la recepción puede empezar preguntando.',
      ],
      idea: 'Con tres servidores, el sorteo multiplica por 3. Copiar el 4 de la biblioteca es el despiste típico.',
      cambios: [{ signo: '+', texto: 'Recepciones 7000–7002' }, { signo: '+', texto: 'Reservas 8000–8002' }],
      indicadores: estado('—', '—', '0 / 10'),
      piezas: [cliente(), recepcion(7000, { puerto: undefined, etiqueta: '7000–7002', estado: 'activo' }), servidor(8001, { puerto: undefined, etiqueta: '8000–8002', estado: 'activo' }), registro(), panel('Turnos', '1  fecha', '2  hora', '3  respuesta')],
      enlaces: [cliRec(), recSrv(8001), srvReg(8001)],
      mensajes: [
        { enlace: 'cli-rec', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: 'fecha y hora' },
        { enlace: 'rec-srv', sentido: 'ida', tipo: 'peticion', inicio: 1.9, etiqueta: 'fecha y hora' },
        { enlace: 'rec-srv', sentido: 'vuelta', tipo: 'respuesta', inicio: 3.6, etiqueta: 'respuesta' },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'respuesta', inicio: 5.3, etiqueta: 'respuesta' },
      ], ciclo: 7.6,
      descripcion: 'Cliente, recepciones 7000 a 7002, servidores de reservas 8000 a 8002 y un registro común.',
    },
    {
      titulo: 'Validar fecha y hora', corto: 'Validar', etiqueta: 'Técnica',
      texto: [
        'La fecha son dos cifras, dos cifras y cuatro cifras, separadas por barras. La hora va en punto, de <code>09:00</code> a <code>21:00</code>.',
        'La hora es la difícil: no vale «dos cifras», porque <code>22:00</code> pasaría. Sepárala en tres casos: 09, de 10 a 19 y de 20 a 21.',
      ],
      aviso: 'La expresión solo mira el formato: <code>31/02/2027</code> pasa, y el enunciado lo acepta. Si amplías con <code>LocalDate.parse</code>, usa <code>uuuu</code> y <code>ResolverStyle.STRICT</code>: con el modo normal, Java la convierte en silencio en 28 de febrero.',
      cambios: [{ signo: '+', texto: 'Dos validaciones en la recepción' }],
      indicadores: estado('22:00', 'FORMATO INCORRECTO', '0 / 10', 'mal'),
      piezas: [cliente({ estado: 'error', etiqueta: '22:00' }), recepcion(7001, { estado: 'activo' }), servidor(8001, { estado: 'apagado' }), registro({ estado: 'apagado' }), panel('Validación', '15/03/2027  pasa', '31/02/2027  pasa', '5/3/2027    no', '09:00       pasa', '21:00       pasa', '22:00       no', '8:00        no')],
      enlaces: [cliRec()],
      mensajes: [
        { enlace: 'cli-rec', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: '22:00' },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'error', inicio: 2.3, etiqueta: 'FORMATO INCORRECTO' },
      ], ciclo: 5,
      pista: { texto: 'La barra vertical separa alternativas y los paréntesis las agrupan. Escribe la tuya y compárala después con la del ejercicio en la chuleta.', plantilla: 'validar-datos', nombre: 'Validar datos' },
      descripcion: 'La recepción rechaza la hora 22:00 sin llamar al servidor de reservas.',
    },
    {
      titulo: 'La clave junta los dos datos', corto: 'La clave', etiqueta: 'Técnica',
      texto: [
        'El mismo día puede haber muchas reservas, y la misma hora se repite cada día. Lo que no puede repetirse es la pareja.',
        'Por eso la clave del <code>HashMap</code> es <code>fecha + " " + hora</code>: aquí, <code>15/03/2027 10:00</code>.',
      ],
      idea: 'Para encontrar la clave, completa la frase: «no puede haber dos … iguales».',
      cambios: [{ signo: '~', texto: 'Clave: solo la fecha → fecha y hora' }],
      indicadores: estado('15/03 10:00', 'consultando', '0 / 10'),
      piezas: [cliente({ estado: 'espera', etiqueta: 'readUTF()' }), recepcion(7001, { estado: 'activo' }), servidor(8001, { estado: 'activo' }), registro(), panel('¿Qué clave?', 'fecha         1 al día', 'hora          13 en total', 'fecha + hora  correcta')],
      enlaces: [cliRec(), recSrv(8001)],
      mensajes: [
        { enlace: 'rec-srv', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: '15/03/2027' },
        { enlace: 'rec-srv', sentido: 'ida', tipo: 'peticion', inicio: 2.1, etiqueta: '10:00' },
      ], ciclo: 4.6,
      descripcion: 'La recepción reenvía fecha y hora al servidor 8001. La clave correcta une las dos.',
    },
    {
      titulo: 'RESERVADA', corto: 'Reservada', etiqueta: 'Técnica',
      texto: [
        'El servidor 8001 consulta el registro con el candado echado: la clave no está y hay sitio, así que la guarda y responde <code>RESERVADA</code>.',
        'La respuesta vuelve por la recepción hasta el cliente.',
      ],
      cambios: [{ signo: '~', texto: 'Reservas 0 → 1' }],
      indicadores: estado('15/03 10:00', 'RESERVADA', '1 / 10'),
      piezas: [cliente({ estado: 'activo' }), recepcion(7001, { estado: 'activo' }), servidor(8001, { estado: 'activo' }), registro({ candado: 'cerrado', estado: 'activo' }), reservas(1, true)],
      enlaces: [cliRec(), recSrv(8001), srvReg(8001)],
      mensajes: [
        { enlace: 'srv-reg', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: 'guardar', retener: 0.5 },
        { enlace: 'rec-srv', sentido: 'vuelta', tipo: 'respuesta', inicio: 2.4, etiqueta: 'RESERVADA' },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'respuesta', inicio: 4.1, etiqueta: 'RESERVADA' },
      ], ciclo: 6.4,
      pista: { texto: 'Es el mismo método de la plantilla, con otra clave y otro máximo.', plantilla: 'registro-compartido', nombre: 'Registro compartido' },
      descripcion: 'La reserva del 15/03/2027 a las 10:00 se guarda y el cliente recibe RESERVADA.',
    },
    {
      titulo: 'OCUPADA, desde otro servidor', corto: 'Ocupada', etiqueta: 'Técnica',
      texto: [
        'Alguien pide la misma fecha y hora. Ahora el azar lleva a la recepción 7002 y al servidor <strong>8002</strong>.',
        'Contesta <code>OCUPADA</code> porque los tres servidores son hilos del mismo programa y miran el mismo registro.',
      ],
      cambios: [{ signo: '~', texto: 'Servidor 8001 → 8002' }, { signo: '~', texto: 'Respuesta: OCUPADA' }],
      indicadores: estado('15/03 10:00', 'OCUPADA', '1 / 10', 'aviso'),
      piezas: [cliente({ estado: 'activo' }), recepcion(7002, { estado: 'activo' }), servidor(8002, { estado: 'activo' }), registro({ estado: 'activo' }), reservas(1, true)],
      enlaces: [cliRec(), recSrv(8002), srvReg(8002)],
      mensajes: [
        { enlace: 'srv-reg', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: '¿libre?', retener: 0.5 },
        { enlace: 'rec-srv', sentido: 'vuelta', tipo: 'error', inicio: 2.4, etiqueta: 'OCUPADA' },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'error', inicio: 4.1, etiqueta: 'OCUPADA' },
      ], ciclo: 6.4,
      descripcion: 'La misma reserva llega por el servidor 8002 y recibe OCUPADA.',
    },
    {
      titulo: 'La undécima: COMPLETO', corto: 'Completo', etiqueta: 'Técnica',
      texto: [
        'Con diez reservas guardadas, una fecha libre recibe <code>COMPLETO</code>. El límite es del registro entero, no de cada servidor.',
        'Para que quepan diez, se guarda solo si <code>size() &lt; 10</code>.',
      ],
      cambios: [{ signo: '~', texto: 'Reservas 1 → 10' }, { signo: '~', texto: 'Respuesta: COMPLETO' }],
      indicadores: estado('19/03 09:00', 'COMPLETO', '10 / 10', 'mal'),
      piezas: [cliente({ estado: 'activo' }), recepcion(7000, { estado: 'activo' }), servidor(8000, { estado: 'activo' }), registro({ estado: 'error', etiqueta: '10 de 10' }), panel('Reservas (10 de 10)', ...RESERVAS.slice(0, 4), '… y 6 más')],
      enlaces: [cliRec(), recSrv(8000), srvReg(8000)],
      mensajes: [
        { enlace: 'srv-reg', sentido: 'ida', tipo: 'error', inicio: 0.2, etiqueta: 'undécima', falla: true },
        { enlace: 'rec-srv', sentido: 'vuelta', tipo: 'error', inicio: 2.2, etiqueta: 'COMPLETO' },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'error', inicio: 3.9, etiqueta: 'COMPLETO' },
      ], ciclo: 6.2,
      descripcion: 'El registro tiene diez reservas y la undécima recibe COMPLETO.',
    },
    {
      titulo: 'Tres programas, tres registros', corto: 'Separados', etiqueta: 'Cuidado',
      texto: [
        'Si lanzas cada servidor de reservas como un programa aparte, cada proceso tiene su propia memoria y su propio <code>HashMap</code>.',
        'La misma pista se reserva dos veces, y el límite pasa a ser de diez por servidor. <code>static</code> comparte entre hilos, nunca entre procesos.',
      ],
      aviso: 'Un solo <code>main</code> debe lanzar los tres servidores en hilos.',
      cambios: [{ signo: '+', texto: 'Un registro por proceso' }, { signo: '~', texto: 'La misma pista, reservada dos veces' }],
      indicadores: estado('15/03 10:00', 'RESERVADA × 2', '1 y 1', 'mal'),
      piezas: [
        servidor(8001, { en: [4.6, 0], estado: 'error', etiqueta: 'RESERVADA' }), servidor(8002, { en: [4.6, 4.6], estado: 'error', etiqueta: 'RESERVADA' }),
        registro({ en: [0, 0], titulo: 'Registro A', estado: 'error' }), { ...registro({ en: [0, 4.6], titulo: 'Registro B', estado: 'error' }), id: 'reg-b' },
      ],
      enlaces: [srvReg(8001), { id: 'srv-reg-b', de: 'srv-8002', a: 'reg-b' }],
      mensajes: [
        { enlace: 'srv-reg', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: '15/03 10:00' },
        { enlace: 'srv-reg-b', sentido: 'ida', tipo: 'peticion', inicio: 0.8, etiqueta: '15/03 10:00' },
      ], ciclo: 3.8,
      descripcion: 'Dos servidores en procesos distintos, cada uno con su registro, reservan la misma pista.',
    },
    {
      titulo: 'Ahora, contrarreloj', corto: 'Resumen', etiqueta: 'Resumen',
      texto: [
        'Compara tu papel con esta tabla: qué cambia respecto a la biblioteca y qué se queda igual.',
        'Luego programa el simulacro entero sin mirar. Si te atascas, apunta dónde: eso es lo que hay que repasar.',
      ],
      idea: 'Los enunciados cambian de tema, no de estructura.',
      indicadores: estado('fecha y hora', '4 posibles', 'máximo 10'),
      piezas: [cliente(), recepcion(7001, { estado: 'activo' }), servidor(8001, { estado: 'activo' }), registro({ estado: 'activo' }), panel('Biblioteca → pistas', 'socio, ISBN → fecha, hora', 'clave ISBN → fecha + hora', 'límite 6 → límite 10', '4 servidores → 3')],
      enlaces: [cliRec(), recSrv(8001), srvReg(8001)],
      mensajes: [
        { enlace: 'cli-rec', sentido: 'ida', tipo: 'peticion', inicio: 0.2 },
        { enlace: 'rec-srv', sentido: 'ida', tipo: 'peticion', inicio: 1.8 },
        { enlace: 'srv-reg', sentido: 'ida', tipo: 'peticion', inicio: 3.4 },
      ], ciclo: 5.6,
      pista: { texto: 'Si el reparto de clases no te sale solo, vuelve a las siete preguntas.', plantilla: 'patrones-descomponer', nombre: 'Cómo descomponer un enunciado' },
      descripcion: 'Resumen: qué cambia de la biblioteca a la reserva de pistas.',
    },
  ],
};
