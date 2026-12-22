import { aCatalogo, aRecepcion, aRegistro, catalogo, cliente, panel, recepcion, registro } from './biblioteca.ts';
import { SEMANA } from './semana.ts';
import type { Indicador, Leccion, Pieza } from './tipos.ts';

const PRESTAMOS = ['…04947  S12345', '…10015  S12345', '…10022  S20001', '…10039  S20001', '…10046  S30007', '…10053  S41852'];
const prestamos = (n: number, marca = -1): Pieza => panel(`Préstamos (${n} de 6)`, ...(n ? PRESTAMOS.slice(0, n).map((l, i) => (i === marca ? `▶ ${l}` : l)) : ['vacío']));
const estado = (socio: string, respuesta: string, n: string, nivel?: Indicador['nivel']): Indicador[] => [
  { nombre: 'Socio', valor: socio },
  { nombre: 'Respuesta', valor: respuesta, nivel },
  { nombre: 'Préstamos', valor: n },
];

export const biblioteca4: Leccion = {
  ...SEMANA[5]!,
  resumen: 'La recepción valida los datos antes de reenviarlos, y el registro decide si el libro se puede prestar.',
  pasos: [
    {
      titulo: 'Una pregunta, dos respuestas', corto: 'Dos datos', etiqueta: 'Problema',
      texto: [
        'La recepción pide <code>NÚMERO DE SOCIO E ISBN</code> en un solo mensaje. El cliente contesta con dos <code>writeUTF</code>: primero el socio y luego el ISBN.',
        'La recepción debe hacer dos <code>readUTF</code>, en ese mismo orden. Si los cambia, guardará el ISBN como socio.',
      ],
      idea: 'La tabla de turnos cuenta mensajes, no preguntas: aquí hay uno de ida y dos de vuelta.',
      indicadores: estado('—', '—', '0 / 6'),
      piezas: [cliente({ estado: 'activo' }), recepcion({ estado: 'activo' }), catalogo(), registro(), prestamos(0)],
      enlaces: [aRecepcion()],
      mensajes: [
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'respuesta', inicio: 0.2, etiqueta: 'SOCIO E ISBN' },
        { enlace: 'cli-rec', sentido: 'ida', tipo: 'peticion', inicio: 2.1, etiqueta: 'S12345' },
        { enlace: 'cli-rec', sentido: 'ida', tipo: 'peticion', inicio: 4, etiqueta: '9788437604947' },
      ], ciclo: 6.2,
      pista: { texto: 'El diálogo del aula también pide dos datos en un turno. Mira cómo lo escribe en la tabla.', plantilla: 'tcp-dialogo', nombre: 'Diálogo por turnos' },
      descripcion: 'La recepción pide socio e ISBN y el cliente envía S12345 y 9788437604947 en dos mensajes.',
    },
    {
      titulo: 'Validar en la recepción', corto: 'Validar', etiqueta: 'Técnica',
      texto: [
        'Antes de molestar al catálogo, la recepción comprueba el formato: una <code>S</code> y cinco cifras para el socio, y trece cifras para el ISBN.',
        'Una expresión regular lo describe en una línea. <code>Pattern.matches</code> exige que encaje el texto <strong>entero</strong>.',
      ],
      aviso: 'El aula usa <code>find()</code>, que busca un trozo: daría por bueno <code>xS12345z</code>.',
      cambios: [{ signo: '+', texto: 'Validación antes de reenviar' }],
      indicadores: estado('S12345', 'validando', '0 / 6'),
      piezas: [cliente({ estado: 'espera', etiqueta: 'readUTF()' }), recepcion({ estado: 'activo', etiqueta: '¿formato?' }), catalogo(), registro(), panel('Validación', 'S12345          bien', '9788437604947   bien', 'S123            mal', 'xS12345z        mal')],
      enlaces: [aRecepcion()], mensajes: [], ciclo: 4,
      pista: { texto: 'El patrón del socio es <code>Pattern.matches("S\\\\d{5}", socio)</code>. El del ISBN sigue la misma idea, sin letra.', plantilla: 'validar-datos', nombre: 'Validar datos' },
      descripcion: 'La recepción comprueba el formato. S12345 y 9788437604947 son correctos; S123 y xS12345z, no.',
    },
    {
      titulo: 'Si está mal, no sale de aquí', corto: 'Mal formato', etiqueta: 'Técnica',
      texto: [
        'Con <code>S123</code>, la recepción contesta <code>FORMATO INCORRECTO</code> y termina. No abre ninguna conexión con el catálogo.',
        'Puedes comprobarlo: en la consola del catálogo no debe aparecer nada.',
      ],
      idea: 'Valida los dos datos juntos, y solo después decide si hace falta el segundo socket.',
      cambios: [{ signo: '~', texto: 'Respuesta sin pasar por el catálogo' }],
      indicadores: estado('S123', 'FORMATO INCORRECTO', '0 / 6', 'mal'),
      piezas: [cliente({ estado: 'error', etiqueta: 'S123' }), recepcion({ estado: 'activo' }), catalogo({ estado: 'apagado' }), registro({ estado: 'apagado' }), prestamos(0)],
      enlaces: [aRecepcion()],
      mensajes: [
        { enlace: 'cli-rec', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: 'S123' },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'error', inicio: 2.3, etiqueta: 'FORMATO INCORRECTO' },
      ], ciclo: 5,
      descripcion: 'La recepción responde FORMATO INCORRECTO a S123. El catálogo no recibe nada.',
    },
    {
      titulo: 'Si está bien, catálogo al azar', corto: 'Reenviar', etiqueta: 'Técnica',
      texto: [
        'Con <code>S12345</code> y <code>9788437604947</code>, la recepción sortea un catálogo, aquí el 6001, y le reenvía los dos datos en el mismo orden.',
        'El catálogo crea un <code>Prestamo</code> con ellos y se lo pasa a <code>Registro</code>.',
      ],
      cambios: [{ signo: '+', texto: 'Conexión 5002 → 6001' }],
      indicadores: estado('S12345', 'consultando', '0 / 6'),
      piezas: [cliente({ estado: 'espera', etiqueta: 'readUTF()' }), recepcion({ estado: 'activo' }), catalogo({ estado: 'activo' }), registro(), prestamos(0)],
      enlaces: [aRecepcion(), aCatalogo()],
      mensajes: [
        { enlace: 'rec-cat', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: 'S12345' },
        { enlace: 'rec-cat', sentido: 'ida', tipo: 'peticion', inicio: 2.1, etiqueta: '9788437604947' },
      ], ciclo: 4.6,
      pista: { texto: 'El desglose por programa te dice qué clase hace cada cosa. Cambia DNI y correo por socio e ISBN.', plantilla: 'patrones-ejemplo-migran', nombre: 'MiGranServidor, paso 4' },
      descripcion: 'La recepción reenvía S12345 y 9788437604947 al catálogo 6001.',
    },
    {
      titulo: 'PRESTADO', corto: 'Prestado', etiqueta: 'Técnica',
      texto: [
        'El registro es un <code>HashMap</code> cuya clave es el ISBN. Con el candado echado comprueba tres cosas seguidas: que el libro no esté, que quepa y, si todo va bien, lo guarda.',
        'La respuesta, <code>PRESTADO</code>, vuelve por el catálogo y la recepción hasta el cliente.',
      ],
      idea: 'La clave es lo que no puede repetirse. Un socio puede llevarse varios libros; un libro solo puede estar prestado una vez.',
      cambios: [{ signo: '~', texto: 'Préstamos 0 → 1' }],
      indicadores: estado('S12345', 'PRESTADO', '1 / 6'),
      piezas: [cliente({ estado: 'activo' }), recepcion({ estado: 'activo' }), catalogo({ estado: 'activo' }), registro({ candado: 'cerrado', estado: 'activo' }), prestamos(1, 0)],
      enlaces: [aRecepcion(), aCatalogo(), aRegistro()],
      mensajes: [
        { enlace: 'cat-reg', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: 'préstamo', retener: 0.5 },
        { enlace: 'rec-cat', sentido: 'vuelta', tipo: 'respuesta', inicio: 2.4, etiqueta: 'PRESTADO' },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'respuesta', inicio: 4.1, etiqueta: 'PRESTADO' },
      ], ciclo: 6.4,
      pista: { texto: 'El método de la plantilla devuelve <code>true</code> o <code>false</code>. Tú tienes tres respuestas posibles: ¿qué tipo te conviene devolver?', plantilla: 'registro-compartido', nombre: 'Registro compartido' },
      descripcion: 'El préstamo se guarda en el registro y la respuesta PRESTADO vuelve al cliente.',
    },
    {
      titulo: 'El mismo libro, por otro catálogo', corto: 'Repetido', etiqueta: 'Técnica',
      texto: [
        'Otro socio pide el mismo ISBN y el azar lo lleva al <strong>6003</strong>. Da igual: los cuatro catálogos consultan el mismo registro, que contesta <code>NO DISPONIBLE</code>.',
        'Si cada catálogo tuviera su propio mapa, el libro se prestaría hasta cuatro veces.',
      ],
      cambios: [{ signo: '~', texto: 'Catálogo 6001 → 6003' }, { signo: '~', texto: 'Respuesta: NO DISPONIBLE' }],
      indicadores: estado('S20001', 'NO DISPONIBLE', '1 / 6', 'aviso'),
      piezas: [cliente({ estado: 'activo' }), recepcion({ estado: 'activo' }), catalogo({ estado: 'activo' }, 6003), registro({ estado: 'activo' }), prestamos(1, 0)],
      enlaces: [aRecepcion(), aCatalogo({ a: 'cat-6003' }), aRegistro({ de: 'cat-6003' })],
      mensajes: [
        { enlace: 'cat-reg', sentido: 'ida', tipo: 'peticion', inicio: 0.2, etiqueta: '¿…04947?', retener: 0.5 },
        { enlace: 'rec-cat', sentido: 'vuelta', tipo: 'error', inicio: 2.4, etiqueta: 'NO DISPONIBLE' },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'error', inicio: 4.1, etiqueta: 'NO DISPONIBLE' },
      ], ciclo: 6.4,
      descripcion: 'El mismo ISBN llega por el catálogo 6003 y el registro compartido responde NO DISPONIBLE.',
    },
    {
      titulo: 'El séptimo no cabe', corto: 'Lleno', etiqueta: 'Técnica',
      texto: [
        'Con seis libros prestados, un séptimo ISBN recibe <code>LLENO</code>, aunque ese libro esté libre.',
        'Solo se puede guardar si <code>size() &lt; 6</code>. El aula escribe <code>size() &lt;= 10</code> para un máximo de diez y deja entrar once.',
      ],
      aviso: 'Decide el orden: si el registro está lleno y además el libro ya está prestado, ¿qué contestas? Lo natural es mirar antes si está repetido.',
      cambios: [{ signo: '~', texto: 'Préstamos 1 → 6' }, { signo: '~', texto: 'Respuesta: LLENO' }],
      indicadores: estado('S50010', 'LLENO', '6 / 6', 'mal'),
      piezas: [cliente({ estado: 'activo' }), recepcion({ estado: 'activo' }), catalogo({ estado: 'activo' }), registro({ estado: 'error', etiqueta: '6 de 6' }), prestamos(6)],
      enlaces: [aRecepcion(), aCatalogo(), aRegistro()],
      mensajes: [
        { enlace: 'cat-reg', sentido: 'ida', tipo: 'error', inicio: 0.2, etiqueta: 'séptimo', falla: true },
        { enlace: 'rec-cat', sentido: 'vuelta', tipo: 'error', inicio: 2.2, etiqueta: 'LLENO' },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'error', inicio: 3.9, etiqueta: 'LLENO' },
      ], ciclo: 6.2,
      descripcion: 'El registro tiene seis préstamos y el séptimo recibe LLENO.',
    },
    {
      titulo: 'Mirar y guardar, sin soltar el candado', corto: 'Carrera', etiqueta: 'Cuidado',
      texto: [
        'Dos catálogos reciben el mismo ISBN a la vez. Si el candado se abre entre <code>containsKey</code> y <code>put</code>, los dos ven que el libro está libre y los dos lo prestan.',
        'Cada operación está protegida, pero el conjunto no. Por eso las tres van dentro del mismo bloqueo.',
      ],
      aviso: 'Este fallo casi nunca aparece al probar a mano. No te fíes de que «funciona»: revisa dónde empieza y dónde acaba el candado.',
      cambios: [{ signo: '~', texto: 'El mismo libro, prestado dos veces' }],
      indicadores: estado('dos a la vez', 'PRESTADO × 2', '1 / 6', 'mal'),
      piezas: [catalogo({ en: [5.4, -0.5], estado: 'error', etiqueta: 'PRESTADO' }), catalogo({ en: [5.4, 5.1], estado: 'error', etiqueta: 'PRESTADO' }, 6003), registro({ en: [0, 2.3], estado: 'error' }), panel('Sin un bloqueo único', '6001  ¿está? no', '6003  ¿está? no', '6001  put → PRESTADO', '6003  put → PRESTADO')],
      enlaces: [aRegistro({ codo: 2.3 }), { id: 'cat3-reg', de: 'cat-6003', a: 'reg', codo: 2.3 }],
      mensajes: [
        { enlace: 'cat-reg', sentido: 'ida', tipo: 'error', inicio: 0.2 },
        { enlace: 'cat3-reg', sentido: 'ida', tipo: 'error', inicio: 0.5 },
      ], ciclo: 3.6,
      pista: { texto: 'En la plantilla, busca qué hay entre <code>lock()</code> y el <code>finally</code>: la comprobación y el <code>put</code>, juntos.', plantilla: 'registro-compartido', nombre: 'Registro compartido' },
      descripcion: 'Dos catálogos comprueban a la vez que el libro está libre y los dos lo prestan.',
    },
    {
      titulo: 'Ahora, sin mirar', corto: 'Resumen', etiqueta: 'Resumen',
      texto: [
        'Ya tienes la estructura completa de los tres simulacros: pedir, validar, repartir al azar, decidir con un registro protegido y devolver la respuesta.',
        'Escríbela entera sin mirar. Si te sale, en los simulacros solo cambiarán los datos y las reglas.',
      ],
      idea: 'La recepción decide si el dato está bien escrito. El registro decide si se puede.',
      indicadores: estado('S + 5 cifras', '4 posibles', 'máximo 6'),
      piezas: [cliente(), recepcion({ estado: 'activo', etiqueta: 'valida' }), catalogo({ estado: 'activo' }), registro({ estado: 'activo' }), panel('Respuestas', 'FORMATO INCORRECTO', 'PRESTADO', 'NO DISPONIBLE', 'LLENO')],
      enlaces: [aRecepcion(), aCatalogo(), aRegistro()],
      mensajes: [
        { enlace: 'cli-rec', sentido: 'ida', tipo: 'peticion', inicio: 0.2 },
        { enlace: 'rec-cat', sentido: 'ida', tipo: 'peticion', inicio: 1.8 },
        { enlace: 'cat-reg', sentido: 'ida', tipo: 'peticion', inicio: 3.4 },
        { enlace: 'rec-cat', sentido: 'vuelta', tipo: 'respuesta', inicio: 5.1 },
        { enlace: 'cli-rec', sentido: 'vuelta', tipo: 'respuesta', inicio: 6.7 },
      ], ciclo: 9,
      pista: { texto: 'Repasa el reparto de tareas entre los tres programas antes de empezar.', plantilla: 'patrones-ejemplo-migran', nombre: 'MiGranServidor, paso 4' },
      descripcion: 'Resumen: el recorrido completo de ida y vuelta y las cuatro respuestas posibles.',
    },
  ],
};
