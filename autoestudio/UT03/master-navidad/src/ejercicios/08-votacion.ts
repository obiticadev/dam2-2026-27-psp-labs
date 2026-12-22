import { panel } from './biblioteca.ts';
import { SEMANA } from './semana.ts';
import { cliRec, enPapel, escena, recSrv, srvReg } from './simulacro.ts';
import type { Indicador, Leccion } from './tipos.ts';

const { cliente, recepcion, servidor, registro } = escena('Recuento');
const VOTOS = ['12345678Z → A', '11111111H → A', '22222222J → B', '33333333P → A'];
const votos = (n: number, marca = -1) => panel('Votos guardados', ...(n ? VOTOS.slice(0, n).map((v, i) => (i === marca ? `▶ ${v}` : v)) : ['ninguno']));
const estado = (vota: string, respuesta: string, n: string, nivel?: Indicador['nivel']): Indicador[] => [
  { nombre: 'Vota', valor: vota },
  { nombre: 'Respuesta', valor: respuesta, nivel },
  { nombre: 'Votos', valor: n },
];

export const votacion: Leccion = {
  ...SEMANA[7]!,
  resumen: 'Un voto por DNI. La novedad: la respuesta no es fija, se calcula con lo que hay en el registro.',
  pasos: [
    enPapel('Fíjate en la respuesta: ya no es una palabra fija. ¿De dónde sale <code>A=3 B=1 C=0</code> y en qué momento se calcula?', estado('—', '—', '0')),
    {
      titulo: 'Las cajas y sus puertos', corto: 'Cajas', etiqueta: 'Técnica',
      texto: [
        'Tres recepciones, en 7100–7102, y tres servidores de recuento, en 8100–8102. El registro es uno solo.',
        'Turnos: DNI y opción de ida; una respuesta de vuelta, que será el recuento o <code>YA HA VOTADO</code>.',
      ],
      idea: 'El recuento viaja como un texto normal. No hace falta un <code>writeInt</code> para cada opción.',
      cambios: [{ signo: '+', texto: 'Recepciones 7100–7102' }, { signo: '+', texto: 'Recuento 8100–8102' }],
      indicadores: estado('—', '—', '0'),
      piezas: [cliente(), recepcion(7100, { puerto: undefined, etiqueta: '7100–7102', estado: 'activo' }), servidor(8101, { puerto: undefined, etiqueta: '8100–8102', estado: 'activo' }), registro(), panel('Turnos', '1  DNI', '2  opción', '3  recuento o rechazo')],
      enlaces: [cliRec(), recSrv(8101), srvReg(8101)],
      mensajes: [
        { enlace: 'cli-rec', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: 'DNI y opción' },
        { enlace: 'rec-srv', sentido: 'ida', tipo: 'peticion', inicio: 1.9, etiqueta: 'DNI y opción' },
        { enlace: 'rec-srv', sentido: 'vuelta', tipo: 'respuesta', inicio: 3.6, etiqueta: 'recuento' },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'respuesta', inicio: 5.3, etiqueta: 'recuento' },
      ], ciclo: 7.6,
      descripcion: 'Cliente, recepciones 7100 a 7102, servidores de recuento 8100 a 8102 y un registro común.',
    },
    {
      titulo: 'Validar DNI y opción', corto: 'Validar', etiqueta: 'Técnica',
      texto: [
        'El DNI son ocho cifras y una letra <strong>mayúscula</strong>. La opción es exactamente una de estas letras: A, B o C.',
        'Los corchetes significan «uno de estos caracteres». Con <code>matches</code>, <code>AB</code> no pasa porque sobra una letra.',
      ],
      aviso: 'La plantilla del aula admite también minúsculas en el DNI. Este enunciado no: lee siempre qué se pide.',
      cambios: [{ signo: '+', texto: 'Dos validaciones en la recepción' }],
      indicadores: estado('A', 'validando', '0'),
      piezas: [cliente({ estado: 'espera', etiqueta: 'readUTF()' }), recepcion(7101, { estado: 'activo', etiqueta: '¿formato?' }), servidor(8101), registro(), panel('Validación', '12345678Z  pasa', '12345678z  no', '1234567Z   no', 'A          pasa', 'D          no', 'AB         no')],
      enlaces: [cliRec()], mensajes: [{ enlace: 'cli-rec', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: '12345678Z, A' }], ciclo: 3.6,
      pista: { texto: 'Para la opción basta con <code>"[ABC]"</code>. Para el DNI, combina una clase de cifras repetida y una de letras.', plantilla: 'validar-datos', nombre: 'Validar datos' },
      descripcion: 'La recepción comprueba el formato del DNI y de la opción.',
    },
    {
      titulo: 'El primer voto', corto: 'Primer voto', etiqueta: 'Técnica',
      texto: [
        'El registro es un <code>HashMap</code> con el DNI como clave y la opción como valor. El DNI no está, así que se guarda.',
        'La respuesta ya incluye este voto: <code>A=1 B=0 C=0</code>.',
      ],
      idea: 'La clave impide votar dos veces; el valor es lo que se cuenta.',
      cambios: [{ signo: '~', texto: 'Votos 0 → 1' }],
      indicadores: estado('A', 'A=1 B=0 C=0', '1'),
      piezas: [cliente({ estado: 'activo' }), recepcion(7101, { estado: 'activo' }), servidor(8101, { estado: 'activo' }), registro({ candado: 'cerrado', estado: 'activo' }), votos(1, 0)],
      enlaces: [cliRec(), recSrv(8101), srvReg(8101)],
      mensajes: [
        { enlace: 'srv-reg', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: 'guardar', retener: 0.5 },
        { enlace: 'rec-srv', sentido: 'vuelta', tipo: 'respuesta', inicio: 2.4, etiqueta: 'A=1 B=0 C=0' },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'respuesta', inicio: 4.1, etiqueta: 'A=1 B=0 C=0' },
      ], ciclo: 6.4,
      pista: { texto: 'En la plantilla el método devuelve <code>true</code> o <code>false</code>. Aquí te conviene que devuelva la respuesta completa, como texto.', plantilla: 'registro-compartido', nombre: 'Registro compartido' },
      descripcion: 'El primer voto, 12345678Z a la opción A, se guarda y el cliente recibe A=1 B=0 C=0.',
    },
    {
      titulo: 'El recuento sale del registro', corto: 'Recuento', etiqueta: 'Técnica',
      texto: [
        'Con cuatro votos, el servidor recorre <code>values()</code>, que da solo las opciones: A, A, B, A. Cuenta cada una y compone <code>A=3 B=1 C=0</code>.',
        'No hace falta guardar contadores aparte. Si los guardas, tendrás dos datos que mantener de acuerdo.',
      ],
      cambios: [{ signo: '~', texto: 'Votos 1 → 4' }, { signo: '~', texto: 'Recuento A=3 B=1 C=0' }],
      indicadores: estado('A', 'A=3 B=1 C=0', '4'),
      piezas: [cliente({ estado: 'activo' }), recepcion(7100, { estado: 'activo' }), servidor(8102, { estado: 'activo' }), registro({ candado: 'cerrado', estado: 'activo' }), votos(4, 3)],
      enlaces: [cliRec(), recSrv(8102), srvReg(8102)],
      mensajes: [
        { enlace: 'srv-reg', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: 'guardar' },
        { enlace: 'srv-reg', sentido: 'vuelta', tipo: 'respuesta', inicio: 1.9, etiqueta: 'A, A, B, A' },
        { enlace: 'rec-srv', sentido: 'vuelta', tipo: 'respuesta', inicio: 3.6, etiqueta: 'A=3 B=1 C=0' },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'respuesta', inicio: 5.3, etiqueta: 'A=3 B=1 C=0' },
      ], ciclo: 7.6,
      descripcion: 'Con cuatro votos guardados, el servidor cuenta los valores y responde A=3 B=1 C=0.',
    },
    {
      titulo: 'YA HA VOTADO', corto: 'Repetido', etiqueta: 'Técnica',
      texto: [
        'El DNI <code>12345678Z</code> vuelve, ahora con la opción C. La clave ya existe: la respuesta es <code>YA HA VOTADO</code> y no se guarda nada.',
        'El siguiente recuento sigue siendo A=3 B=1 C=0.',
      ],
      aviso: 'Un <code>put</code> sin comprobar antes cambiaría la A por la C sin avisar. El total no variaría y sería difícil verlo.',
      cambios: [{ signo: '~', texto: 'Respuesta: YA HA VOTADO' }],
      indicadores: estado('C', 'YA HA VOTADO', '4', 'aviso'),
      piezas: [cliente({ estado: 'activo' }), recepcion(7102, { estado: 'activo' }), servidor(8100, { estado: 'activo' }), registro({ estado: 'activo' }), votos(4, 0)],
      enlaces: [cliRec(), recSrv(8100), srvReg(8100)],
      mensajes: [
        { enlace: 'srv-reg', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: '¿12345678Z?', retener: 0.5 },
        { enlace: 'rec-srv', sentido: 'vuelta', tipo: 'error', inicio: 2.4, etiqueta: 'YA HA VOTADO' },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'error', inicio: 4.1, etiqueta: 'YA HA VOTADO' },
      ], ciclo: 6.4,
      descripcion: 'El DNI 12345678Z intenta votar otra vez y recibe YA HA VOTADO. El recuento no cambia.',
    },
    {
      titulo: 'La opción D no pasa', corto: 'Opción D', etiqueta: 'Técnica',
      texto: [
        'La recepción rechaza la <code>D</code> antes de abrir la conexión con el servidor de recuento.',
        'El enunciado no fija el texto del rechazo. Usa uno tuyo, por ejemplo el <code>FORMATO INCORRECTO</code> de la biblioteca.',
      ],
      cambios: [{ signo: '-', texto: 'Conexión con el recuento' }],
      indicadores: estado('D', 'FORMATO INCORRECTO', '4', 'mal'),
      piezas: [cliente({ estado: 'error', etiqueta: 'opción D' }), recepcion(7101, { estado: 'activo' }), servidor(8101, { estado: 'apagado' }), registro({ estado: 'apagado' }), votos(4)],
      enlaces: [cliRec()],
      mensajes: [
        { enlace: 'cli-rec', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: '44444444A, D' },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'error', inicio: 2.3, etiqueta: 'FORMATO INCORRECTO' },
      ], ciclo: 5,
      descripcion: 'La recepción rechaza la opción D. El servidor de recuento no recibe nada.',
    },
    {
      titulo: 'Contar fuera del candado', corto: 'Fuera', etiqueta: 'Cuidado',
      texto: [
        'Votas C y sueltas el candado antes de contar. En ese hueco otro hilo guarda un voto a A, y tu recuento dice <code>A=4 B=1 C=1</code> en lugar de <code>A=3 B=1 C=1</code>.',
        'También puede pasar algo peor: recorrer <code>values()</code> mientras otro hilo guarda puede lanzar <code>ConcurrentModificationException</code>.',
      ],
      aviso: 'Comprobar, guardar y contar van dentro del mismo bloqueo. Compón el texto de la respuesta antes del <code>unlock()</code>.',
      cambios: [{ signo: '~', texto: 'El recuento incluye un voto ajeno' }],
      indicadores: estado('C', 'A=4 B=1 C=1', '6', 'mal'),
      piezas: [servidor(8101, { en: [5.4, -0.5], estado: 'error', etiqueta: 'cuenta tarde' }), servidor(8102, { en: [5.4, 5.1], estado: 'activo', etiqueta: 'se cuela' }), registro({ en: [0, 2.3], estado: 'error' }), panel('Sin un bloqueo único', '8101  guarda C', '8101  unlock()', '8102  guarda A', '▶ 8101  cuenta: A=4')],
      enlaces: [srvReg(8101, { codo: 2.3 }), { id: 'srv2-reg', de: 'srv-8102', a: 'reg', codo: 2.3 }],
      mensajes: [
        { enlace: 'srv-reg', sentido: 'ida', tipo: 'peticion', inicio: 0.2 },
        { enlace: 'srv2-reg', sentido: 'ida', tipo: 'peticion', inicio: 1.7 },
        { enlace: 'srv-reg', sentido: 'vuelta', tipo: 'error', inicio: 3.3 },
      ], ciclo: 5.6,
      pista: { texto: 'En la plantilla, fíjate en que el <code>return</code> está dentro del <code>try</code>: el candado se suelta después de decidir la respuesta.', plantilla: 'registro-compartido', nombre: 'Registro compartido' },
      descripcion: 'El servidor 8101 guarda, suelta el candado y cuenta después de que el 8102 haya guardado otro voto.',
    },
    {
      titulo: 'Ahora, contrarreloj', corto: 'Resumen', etiqueta: 'Resumen',
      texto: [
        'Lo nuevo cabe en un método de <code>Registro</code>: comprobar el DNI, guardar la opción, contar y devolver el texto.',
        'Programa el simulacro entero sin mirar y pruébalo con cinco DNI distintos: el recuento debe sumar 5.',
      ],
      idea: 'Si la respuesta depende del registro, se calcula con el candado echado.',
      indicadores: estado('A, B o C', '3 posibles', 'uno por DNI'),
      piezas: [cliente(), recepcion(7101, { estado: 'activo' }), servidor(8101, { estado: 'activo' }), registro({ candado: 'cerrado', estado: 'activo' }), panel('Con el candado echado', '1  ¿está el DNI?', '2  put(dni, opción)', '3  contar values()', '4  componer respuesta')],
      enlaces: [cliRec(), recSrv(8101), srvReg(8101)],
      mensajes: [
        { enlace: 'cli-rec', sentido: 'ida', tipo: 'peticion', inicio: 0.2 },
        { enlace: 'rec-srv', sentido: 'ida', tipo: 'peticion', inicio: 1.8 },
        { enlace: 'srv-reg', sentido: 'ida', tipo: 'peticion', inicio: 3.4 },
      ], ciclo: 5.6,
      pista: { texto: 'Antes de escribir, di en voz alta qué líneas van entre <code>lock()</code> y <code>unlock()</code>.', plantilla: 'registro-compartido', nombre: 'Registro compartido' },
      descripcion: 'Resumen: con el candado echado se comprueba, se guarda, se cuenta y se compone la respuesta.',
    },
  ],
};
