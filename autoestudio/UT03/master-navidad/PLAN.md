# master-navidad · Plan de construcción

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Web estática en Astro con nueve lecciones animadas que enseñan en 7 días los ejercicios TCP de la chuleta de la UT03.

**Architecture:** Cada lección es un archivo de datos con sus pasos; cada paso declara la escena completa. Un motor SVG propio dibuja la escena, anima la diferencia entre pasos y mueve los mensajes con una línea de tiempo pura. Enunciado, comprobaciones y avisos se extraen de la chuleta al compilar.

**Tech Stack:** Astro 7, TypeScript, SVG y CSS. Pruebas con `node --test` (Node ejecuta los `.ts`) y `playwright-core` con el Chromium del sistema.

**Spec:** [`DISEÑO.md`](DISEÑO.md)

## Global Constraints

- Todas las rutas son relativas a `autoestudio/UT03/master-navidad/`. La chuleta está en `../chuleta-psp.html` y **no se modifica**.
- Node ≥ 22.23.4. Dependencias: `astro` y `@fontsource-variable/jetbrains-mono`; de desarrollo: `playwright-core`, `@astrojs/check` y `typescript`. Ninguna más.
- Sin React, librerías de animación, CDN ni peticiones externas en ejecución.
- Interfaz y textos en español. Imports de TypeScript con extensión `.ts`.
- Nunca la solución completa: una pista tiene, como mucho, una expresión de una línea que ya esté en la chuleta.
- Nada copiado de Designed to Scale: ni código, ni ilustraciones, ni logo, ni textos.
- La web simula Java y lo dice en el pie.
- Azar fijo en cada paso; el texto aclara que en Java cambia.
- Tiempos: texto 0,36 s · llegada 0,45 s · fallo 0,65 s · latido 0,8 s · destello 1,5 s.
- Commits locales en la rama `master-navidad`. **Ni push ni publicación sin confirmación del usuario.** Cada mensaje termina con la línea de atribución vigente en la sesión.

## Review Focus

1. **`#paso-99`, `#paso-0` o `#cualquier-cosa`:** abre el paso 1, sin error (tarea 5).
2. **`Espacio` o flechas con el foco en un botón, una casilla o el diálogo abierto:** actúa el control, no el escenario (tarea 5).
3. **`localStorage` bloqueado o con datos corruptos:** la web funciona como en la primera visita (tarea 5).
4. **Pulsar «Siguiente» muchas veces seguidas:** queda la escena del último paso, sin piezas sobrantes (tarea 4).
5. **Volver a la pestaña tras un rato oculta:** la animación continúa sin salto ni ráfaga de mensajes (tarea 4).

## Archivos

| Archivo | Responsabilidad |
|---|---|
| `scripts/copiar-chuleta.mjs` | Copia la chuleta a `public/chuleta.html` (ignorado en Git) |
| `src/lib/chuleta.ts` | Extrae enunciado, comprobaciones y avisos por ancla |
| `src/ejercicios/tipos.ts` | Tipos de lección, paso y escena |
| `src/ejercicios/semana.ts` | Las nueve entradas: día, número, slug, ancla y título |
| `src/ejercicios/validar.ts` | Errores de contenido |
| `src/ejercicios/NN-slug.ts` · `index.ts` | Datos de cada lección · lista de lecciones hechas |
| `src/motor/geometria.ts` · `tiempo.ts` · `diferencia.ts` | Funciones puras |
| `src/motor/piezas.ts` · `escenario.ts` | Dibujo SVG · reproductor |
| `src/lib/progreso.ts` | Lectura y escritura de `localStorage` |
| `src/layouts/Marco.astro`, `src/components/*.astro` | Pantalla |
| `src/scripts/leccion.ts` | Une controles, panel y escenario |
| `src/pages/index.astro`, `src/pages/ejercicios/[slug].astro` | Rutas |
| `pruebas/*.test.ts` · `pruebas/navegador.mjs` | Pruebas |

---

### Task 1: Proyecto y lectura de la chuleta

**Files:** Create `package.json`, `astro.config.mjs`, `tsconfig.json`, `.gitignore`, `scripts/copiar-chuleta.mjs`, `src/lib/chuleta.ts`, `src/pages/index.astro` (provisional); Test `pruebas/chuleta.test.ts`

**Interfaces — Produces:**
```ts
export interface TextoEjercicio { enunciado: string; comprueba: string[]; cuidado: string } // HTML
export function leerChuleta(): string;
export function anclas(html: string): Set<string>;
export function extraerEjercicio(html: string, ancla: string): TextoEjercicio;
```

- [ ] **Step 1:** Crear la rama `master-navidad` desde `main`.
- [ ] **Step 2:** Crear el proyecto. `astro.config.mjs`: `site: 'https://master-navidad-psp.pages.dev'`, salida estática. `tsconfig.json` extiende `astro/tsconfigs/strict`. Scripts: `prepara` (copia la chuleta), `dev` y `build` (ejecutan antes `prepara`), `test` = `node --test pruebas/*.test.ts`, `check` = `astro check`, `test:navegador` = `node pruebas/navegador.mjs`. `.gitignore`: `node_modules/`, `dist/`, `.astro/`, `public/chuleta.html`.
- [ ] **Step 3: Prueba que falla**

```ts
const html = leerChuleta();
const ANCLAS = ['ejp-recepcion','ejp-taquillas','ejp-biblio-1','ejp-biblio-2','ejp-biblio-3','ejp-biblio-4','ejp-pistas','ejp-votacion','ejp-itv'];
test('los nueve ejercicios tienen sus tres textos', () => {
  for (const a of ANCLAS) {
    const e = extraerEjercicio(html, a);
    assert.ok(e.enunciado && e.cuidado && e.comprueba.length, a);
    assert.ok(!e.enunciado.includes('Para resolverlo'), a);
  }
});
test('cada caso de la lista es una comprobación', () => {
  assert.equal(extraerEjercicio(html, 'ejp-biblio-4').comprueba.length, 3);
  assert.equal(extraerEjercicio(html, 'ejp-recepcion').comprueba.length, 1);
});
test('los enlaces internos apuntan a la chuleta publicada', () => {
  for (const a of ANCLAS) assert.doesNotMatch(JSON.stringify(extraerEjercicio(html, a)), /href=\\"#/);
});
test('un ancla inexistente falla con su nombre', () => {
  assert.throws(() => extraerEjercicio(html, 'ejp-nada'), /ejp-nada/);
});
```

- [ ] **Step 4:** `npm test` → falla porque no existe `chuleta.ts`.
- [ ] **Step 5:** Implementar. El fragmento va del `</h3>` del ancla al siguiente `<h2`, `<h3` o `</section>`. Enunciado: lo anterior a `<div class="ficha">`. Comprobaciones: los `<li>` del `<dd>` de «Comprueba» o, si no hay, el `<dd>` entero. `href="#x"` pasa a `href="/chuleta.html#x"`. `leerChuleta` resuelve la ruta desde `process.cwd()`, porque Astro cambia `import.meta.url` al compilar.
- [ ] **Step 6:** `npm test` → 4 correctas. `npm run build` → existe `dist/chuleta.html`.
- [ ] **Step 7:** Commit `feat(ut03): crea master-navidad y lee la chuleta`.

### Task 2: Formato de las lecciones y su validación

**Files:** Create `src/ejercicios/tipos.ts`, `semana.ts`, `validar.ts`, `index.ts`; Test `pruebas/validar.test.ts`

**Interfaces — Consumes:** `anclas`. **Produces:**
```ts
export type Punto = [number, number];              // celdas de la cuadrícula
export interface Pieza {
  id: string; tipo: 'cliente'|'servidor'|'hilo'|'registro'|'pila'|'panel';
  en: Punto; titulo: string; puerto?: number; etiqueta?: string;
  estado?: 'normal'|'activo'|'espera'|'error'|'apagado';
  candado?: 'abierto'|'cerrado';                    // solo registro
  lineas?: string[];                                // panel, pila y registro
}
export interface Enlace { id: string; de: string; a: string; estilo?: 'solido'|'punteado' }
export interface Mensaje {
  enlace: string; sentido: 'ida'|'vuelta';
  tipo: 'conexion'|'peticion'|'respuesta'|'error';
  inicio: number; etiqueta?: string;                // segundos desde el comienzo del paso
  retener?: number; falla?: boolean; unaVez?: boolean;
}
export interface Indicador { nombre: string; valor: string; nivel?: 'normal'|'aviso'|'mal' }
export interface Paso {
  titulo: string; corto: string; etiqueta: 'Problema'|'Técnica'|'Cuidado'|'Resumen';
  texto: string[]; idea?: string; aviso?: string;
  cambios?: { signo: '+'|'-'|'~'; texto: string }[];
  indicadores: Indicador[]; piezas: Pieza[]; enlaces: Enlace[]; mensajes: Mensaje[];
  ciclo: number;                                    // segundos hasta repetir el tráfico
  pista?: { texto: string; plantilla: string; nombre: string };
  descripcion: string;                              // alternativa textual de la escena
}
export interface Entrada { numero: number; dia: number; slug: string; ancla: string; titulo: string; corto: string }
export interface Leccion extends Entrada { resumen: string; pasos: Paso[] }
export const SEMANA: readonly Entrada[];
export function validarLeccion(l: Leccion, anclas: Set<string>): string[];  // [] = correcta
export function validarCurso(ls: Leccion[], anclas: Set<string>): string[];
export const LECCIONES: Leccion[];
```
Slugs, en orden: `recepcion`, `taquillas`, `biblioteca-1`, `biblioteca-2`, `biblioteca-3`, `biblioteca-4`, `pistas`, `votacion`, `itv`. Días: 1, 1, 2, 2, 3, 4, 5, 6, 7.

- [ ] **Step 1: Pruebas que fallan.** Con una lección mínima válida (`base()`, dos piezas y un enlace), una prueba por defecto; cada una comprueba que hay un solo error y que nombra el identificador culpable:
  - la lección válida devuelve `[]`;
  - plantilla `no-existe`;
  - mensaje por un enlace ausente de la escena;
  - enlace hacia una pieza ausente;
  - `id` de pieza repetido en un paso;
  - mensaje que no termina antes de `ciclo` (`inicio + 1.1 + (retener ?? 0) > ciclo`);
  - `descripcion` vacía;
  - pista con más de una línea de código (un `<pre>` o un salto de línea dentro de `<code>`);
  - `validarCurso` con ocho lecciones: `faltan lecciones: itv`.
- [ ] **Step 2:** `npm test` → fallan. **Step 3:** Implementar. **Step 4:** `npm test` → correctas.
- [ ] **Step 5:** Commit `feat(ut03): define y valida el formato de las lecciones`.

### Task 3: Cálculos del motor

**Files:** Create `src/motor/geometria.ts`, `tiempo.ts`, `diferencia.ts`; Test `pruebas/motor.test.ts`

**Interfaces — Consumes:** `Punto`, `Pieza`, `Mensaje`. **Produces:**
```ts
export const CELDA = 64; export const VIAJE = 1.1;
export function iso(p: Punto, z?: number): Punto;               // ((x-y)·cos30, (x+y)·sin30)·CELDA, menos z en vertical
export function ruta(de: Pieza, a: Pieza): Punto[];             // en pantalla, por los ejes, recortada en los bordes
export function encuadre(ps: Pieza[]): { x: number; y: number; w: number; h: number };
export type Fase = { fase: 'oculto'|'viaja'|'retenido'|'fin'; avance: number };
export function faseMensaje(m: Mensaje, t: number, ciclo: number): Fase;
export function diferencia(antes: Pieza[], ahora: Pieza[]): { entran: string[]; salen: string[]; quedan: string[] };
```

- [ ] **Step 1: Pruebas que fallan**

```ts
test('iso', () => {
  assert.deepEqual(iso([0, 0]), [0, 0]);
  assert.equal(iso([1, 1])[0], 0);
  assert.equal(iso([1, 1])[1], 64);
  assert.equal(iso([1, 1], 10)[1], 54);
});
test('un mensaje viaja, espera y termina', () => {
  const m = { enlace: 'e', sentido: 'ida', tipo: 'peticion', inicio: 1, retener: 0.5 } as const;
  assert.equal(faseMensaje(m, 0.5, 4).fase, 'oculto');
  assert.equal(faseMensaje(m, 1.55, 4).fase, 'viaja');
  assert.equal(faseMensaje(m, 2.3, 4).fase, 'retenido');
  assert.equal(faseMensaje(m, 3, 4).fase, 'fin');
  assert.equal(faseMensaje(m, 5.55, 4).fase, 'viaja');                       // segunda vuelta
  assert.equal(faseMensaje({ ...m, unaVez: true }, 5.55, 4).fase, 'fin');
});
```
Además: `ruta` entre [0,0] y [3,2] tiene un codo y sus extremos quedan fuera del centro de las piezas; `encuadre` contiene todas las piezas con margen; `diferencia` de `[a,b]` a `[b,c]` da entra `c`, sale `a`, queda `b`.

- [ ] **Step 2:** `npm test` → fallan. **Step 3:** Implementar. **Step 4:** `npm test` → correctas.
- [ ] **Step 5:** Commit `feat(ut03): añade los cálculos del motor`.

### Task 4: Dibujo y reproductor

**Files:** Create `src/motor/piezas.ts`, `src/motor/escenario.ts`, `src/styles/escenario.css`, `src/pages/laboratorio.astro` (temporal), `pruebas/navegador.mjs`; Test `pruebas/piezas.test.ts`

**Interfaces — Consumes:** tareas 2 y 3. **Produces:**
```ts
export function dibujarPieza(p: Pieza): string;   // <g data-pieza="id" class="pieza pieza--tipo es-estado">, texto escapado
export function dibujarEscena(p: Paso): string;   // interior del <svg>: suelo, enlaces, piezas y mensajes
export class Escenario {
  constructor(svg: SVGSVGElement, opciones: { reducido: boolean });
  ir(paso: Paso, animar: boolean): void;
  repetir(): void; pausar(si: boolean): void; readonly pausado: boolean;
}
```

- [ ] **Step 1: Pruebas que fallan** de `piezas.ts`: cada tipo incluye su `data-pieza` y su título; `Lista<String>` sale escapado; un servidor con `puerto: 2100` muestra `:2100`; el registro cambia de dibujo entre `abierto` y `cerrado`.
- [ ] **Step 2:** Implementar `piezas.ts`. Formas de la tabla «Piezas» del diseño, contorno oscuro de 2 px, degradados por tipo en tema claro y oscuro mediante variables CSS. Orden de pintado por `x + y`. `npm test` → correctas.
- [ ] **Step 3:** Implementar `escenario.ts`. Un solo `requestAnimationFrame`; el reloj suma `min(dt, 0.05)` y se detiene en pausa. `ir` cancela la transición en curso y parte de la escena declarada: entradas y salidas por opacidad y escala, desplazamientos y cámara con curva cúbica de 0,6 s. Anillo al llegar y estallido con × si `falla`. Con `reducido`, escena final, enlaces con flecha y etiquetas numeradas por orden de `inicio`.
- [ ] **Step 4:** Crear `laboratorio.astro` con tres pasos que usen los seis tipos de pieza, los cuatro de mensaje, una retención y un fallo. Expone `window.escenario` y `window.pasos`.
- [ ] **Step 5:** Crear `pruebas/navegador.mjs`: arranca `astro preview`, abre `/usr/bin/chromium` y sale con código 1 si algo falla. Las páginas se prueban en paralelo, para acabar en torno a un minuto. Comprueba en el laboratorio:
  - `ir` diez veces seguidas sin esperar: a los 700 ms, los `data-pieza` son exactamente los del último paso;
  - saltar al paso 3 produce las mismas piezas y posiciones que llegar avanzando;
  - en pausa, un mensaje no se mueve en 300 ms;
  - tras un hueco simulado de 60 s en el reloj, ningún mensaje avanza más de 0,05 s;
  - con movimiento reducido, ningún elemento cambia de posición en 500 ms;
  - la consola no tiene errores.
- [ ] **Step 6:** `npm run build && npm run test:navegador` → todo correcto. Mirar capturas en claro y oscuro junto a las de la referencia.
- [ ] **Step 7:** Commit `feat(ut03): añade el escenario isométrico animado`.

### Task 5: Pantalla de la lección

**Files:** Create `src/layouts/Marco.astro`, `src/components/{Semana,Pasos,Panel,Comprueba,Enunciado}.astro`, `src/lib/progreso.ts`, `src/scripts/leccion.ts`, `src/styles/marco.css`, `src/pages/ejercicios/[slug].astro`, `public/favicon.svg`; Modify `pruebas/navegador.mjs`; Test `pruebas/progreso.test.ts`

**Interfaces — Consumes:** `LECCIONES`, `SEMANA`, `extraerEjercicio`, `Escenario`. **Produces:**
```ts
export interface Progreso { marcas: Record<string, string[]>; ultimo?: { slug: string; paso: number } }
export function leerProgreso(almacen?: Storage): Progreso;           // nunca lanza
export function guardarProgreso(p: Progreso, almacen?: Storage): void; // nunca lanza
export function hecha(p: Progreso, slug: string, comprobaciones: string[]): boolean;
export function pasoDeHash(hash: string, total: number): number;      // índice desde 0
```
Claves: `navidad-psp:progreso` y `navidad-psp:tema`. Una marca guarda el **texto plano** de la comprobación: si cambia en la chuleta, vuelve a aparecer sin marcar.

- [ ] **Step 1: Pruebas que fallan**

```ts
test('hash', () => {
  assert.equal(pasoDeHash('#paso-4', 9), 3);
  for (const h of ['', '#paso-0', '#paso-99', '#paso-x', '#otro']) assert.equal(pasoDeHash(h, 9), 0);
});
test('progreso corrupto o bloqueado', () => {
  const con = (v: string) => ({ getItem: () => v }) as unknown as Storage;
  for (const v of ['{', 'null', '[]', '{"marcas":3}']) assert.deepEqual(leerProgreso(con(v)), { marcas: {} });
  const roto = { getItem() { throw new Error(); }, setItem() { throw new Error(); } } as unknown as Storage;
  assert.deepEqual(leerProgreso(roto), { marcas: {} });
  assert.doesNotThrow(() => guardarProgreso({ marcas: {} }, roto));
});
test('hecha exige todas las comprobaciones actuales', () => {
  assert.equal(hecha({ marcas: { x: ['a'] } }, 'x', ['a', 'b']), false);
  assert.equal(hecha({ marcas: { x: ['a', 'b', 'vieja'] } }, 'x', ['a', 'b']), true);
  assert.equal(hecha({ marcas: {} }, 'x', []), false);
});
```

- [ ] **Step 2:** Implementar `progreso.ts` → `npm test` correcto.
- [ ] **Step 3:** Construir la pantalla según «La pantalla» del diseño: tres columnas desde 1100 px y una por debajo, con Atrás/Siguiente fijos. Colores: papel `#f5ecdf`, tinta `#1d1b18`, activo `#cfe3b2`, idea `#e8def4`; oscuro sobre `#211e1a`. El HTML incluye el texto de **todos** los pasos y la primera escena ya dibujada; el script oculta los demás pasos. Pista en `<details>`, enunciado en `<dialog>`. Las lecciones sin construir salen en la semana sin enlace, como «en preparación». Pie: «Simulación: Java real puede dar otros puertos y otro orden».
- [ ] **Step 4:** `leccion.ts`: hash ↔ paso, botones, línea de pasos, teclado, tema y marcas. Los atajos se ignoran con teclas modificadoras, con el diálogo abierto o si el foco está en `button, a, input, summary`; `R` y las flechas sí funcionan con el foco en un botón del escenario o de pasos. El tema inicial sigue al sistema.
- [ ] **Step 5:** Ampliar `navegador.mjs` para cada lección existente, en 1440×900 y 390×844: recorrer todos los pasos; sin errores de consola ni desplazamiento horizontal; las etiquetas del escenario no se solapan entre sí ni salen de él; `#paso-99` abre el paso 1; `Espacio` sobre una casilla la marca y no pausa; marcas, paso y tema sobreviven a recargar; con JavaScript desactivado se leen todos los pasos.
- [ ] **Step 6:** Commit `feat(ut03): añade la pantalla de lección`. La prueba completa pasa en la tarea 6, con la primera lección.

### Task 6: Ejercicio 1 completo · PARADA

**Files:** Create `src/ejercicios/01-recepcion.ts`; Modify `src/ejercicios/index.ts`; Delete `src/pages/laboratorio.astro`; Test `pruebas/lecciones.test.ts`

**Interfaces — Consumes:** tipos de la tarea 2. **Produces:** `export const recepcion: Leccion`; `lecciones.test.ts` recorre `LECCIONES` con `validarLeccion`, así que cubre también las siguientes.

- [ ] **Step 1:** Escribir `lecciones.test.ts`: `LECCIONES` no está vacía, cada lección da `[]` y sus datos coinciden con su entrada de `SEMANA`. Falla.
- [ ] **Step 2:** Ejecutar en el directorio temporal un servidor y un cliente Java mínimos y anotar lo observado: `accept()` bloquea, el `getPort()` del servidor coincide con el `getLocalPort()` del cliente, cambia en cada conexión y el quinto cliente recibe `ConnectException: Connection refused`. No se guardan en el repositorio.
- [ ] **Step 3:** Escribir los nueve pasos del guion 1. Servidor `:2100`, saludo `Hola, eres el cliente n`, puertos remotos de ejemplo 51001–51004, indicadores «Atendidos», «Puerto remoto» y «Estado». Pistas hacia `tcp-ejemplo-tres-clientes`, `tcp-datos-socket`, `api-socket` y `errores-frecuentes`.
- [ ] **Step 4:** Trasladar las pruebas de motor del laboratorio a esta lección y borrar el laboratorio.
- [ ] **Step 5:** `npm test && npm run check && npm run build && npm run test:navegador` → todo correcto.
- [ ] **Step 6:** Commit `feat(ut03): añade la lección de recepción`.
- [ ] **Step 7: PARADA.** Dejar `npm run dev` abierto, dar la dirección al usuario y esperar su visto bueno sobre aspecto, animación, claridad y pistas. Aplicar sus cambios antes de seguir.

### Task 7: Taquillas y Biblioteca 1

**Files:** Create `src/ejercicios/02-taquillas.ts`, `03-biblioteca-1.ts`; Modify `index.ts`

- [ ] **Step 1:** Comprobar con Java: `pop()` sobre una pila vacía lanza `EmptyStackException`; `accept()` con `setSoTimeout(3000)` lanza `SocketTimeoutException`; tres clientes con un hilo cada uno se atienden a la vez.
- [ ] **Step 2:** Escribir la lección 2 según el guion: puertos 3100–3103, 12 clientes repartidos 4, 2, 3 y 3, espera de 3 s. Pistas: `pila-puertos`, `patron-servidor-azar`, `api-serversocket`.
- [ ] **Step 3:** Escribir la lección 3 según el guion: puerto 2500, espera de 2 s, tres clientes. Pista: `servidor-concurrente`.
- [ ] **Step 4:** Las cuatro órdenes de la tarea 6, paso 5 → correctas. Leer cada paso contra su enunciado y revisar sus capturas.
- [ ] **Step 5:** Commit `feat(ut03): añade taquillas y biblioteca 1`.

### Task 8: Biblioteca 2, 3 y 4

**Files:** Create `src/ejercicios/04-biblioteca-2.ts`, `05-biblioteca-3.ts`, `06-biblioteca-4.ts`; Modify `index.ts`

- [ ] **Step 1:** Comprobar con Java: `(int)(Math.random()*4+1)` nunca da 0; dos extremos en `readUTF()` se quedan bloqueados; `S\\d{5}` y `\\d{13}` con `matches` aceptan y rechazan los casos de la chuleta.
- [ ] **Step 2:** Lección 4: recepciones 5000–5003, catálogos 6000–6003, seis clientes. Pistas: `patron-rango-puertos`, `patron-servidor-azar`, `mi-gran-servidor`, `registro-compartido`.
- [ ] **Step 3:** Lección 5: textos `INDICA TU NÚMERO DE SOCIO` y `Socio s anotado en el catálogo p`; panel con las dos tablas de turnos. Pistas: `tcp-dialogo`, `ej-cadena`.
- [ ] **Step 4:** Lección 6: `S12345` y `9788437604947`; respuestas `FORMATO INCORRECTO`, `PRESTADO`, `NO DISPONIBLE` y `LLENO`; límite de seis; un solo registro para los cuatro catálogos. Pistas: `validar-datos`, `registro-compartido`, `patrones-ejemplo-migran`.
- [ ] **Step 5:** Las cuatro órdenes → correctas. Leer cada paso contra su enunciado y revisar sus capturas.
- [ ] **Step 6:** Commit `feat(ut03): completa las lecciones de la biblioteca`.

### Task 9: Los tres simulacros

**Files:** Create `src/ejercicios/07-pistas.ts`, `08-votacion.ts`, `09-itv.ts`; Modify `index.ts`, `src/pages/ejercicios/[slug].astro`, `pruebas/lecciones.test.ts`

- [ ] **Step 1:** Comprobar con Java las expresiones de fecha, hora, DNI, opción, matrícula y correo con los casos de la chuleta, incluidos `31/02/2027` (pasa) y `1234ABC` (no pasa).
- [ ] **Step 2:** Lección 7: 7000–7002 y 8000–8002, `15/03/2027 10:00`, límite de diez, registro común. Pistas: `patrones-descomponer`, `validar-datos`, `registro-compartido`.
- [ ] **Step 3:** Lección 8: 7100–7102 y 8100–8102, `A=3 B=1 C=0`, `YA HA VOTADO`. Pistas: `validar-datos`, `registro-compartido`.
- [ ] **Step 4:** Lección 9: 7200–7202 y 8200–8202, **un registro por estación** con tres citas, orden `(primero + i) % 3`, `CITA EN ESTACIÓN p`, `SIN HUECO`, `COMPLETO`. Pistas: `patron-servidor-azar`, `patron-enviar-a-todos`, `validar-datos`.
- [ ] **Step 5:** En las tres, el paso 1 pide resolverlo en papel y enlaza `patrones-descomponer`.
- [ ] **Step 6:** Llamar a `validarCurso` desde la prueba y desde `getStaticPaths`, que lanza un error con la lista. Comprobar que una plantilla inventada hace fallar `npm run build` y deshacerlo.
- [ ] **Step 7:** Las cuatro órdenes → correctas. Leer cada paso contra su enunciado y revisar sus capturas.
- [ ] **Step 8:** Commit `feat(ut03): añade los tres simulacros`.

### Task 10: Portada y documentación

**Files:** Modify `src/pages/index.astro`, `pruebas/navegador.mjs`, `../../README.md`; Create `README.md`

- [ ] **Step 1:** Añadir a `navegador.mjs`: la portada muestra siete días y nueve enlaces; «Empezar» lleva a `/ejercicios/recepcion/`; tras ver Biblioteca 1 en el paso 3, el botón es «Continuar» y abre `/ejercicios/biblioteca-1/#paso-3`; todos los enlaces internos de `dist/` y sus anclas existen. Falla.
- [ ] **Step 2:** Implementar la portada con el mismo marco: siete días, progreso y las cuatro fases diarias del diseño (ver, papel, programar, comprobar).
- [ ] **Step 3:** Escribir `README.md`: uso diario, órdenes, cómo editar una lección, relación con la chuleta y ajustes de Cloudflare. Enlazarlo desde el README de autoestudio.
- [ ] **Step 4:** Las cuatro órdenes → correctas.
- [ ] **Step 5:** Commit `feat(ut03): añade la portada y la guía de uso`.

### Task 11: Publicación · requiere confirmación

- [ ] **Step 1:** Clonar la rama en el directorio temporal y ejecutar `npm ci && npm run build` dentro de `autoestudio/UT03/master-navidad`, para reproducir lo que hará Cloudflare. Debe terminar bien.
- [ ] **Step 2: PARADA.** Enseñar al usuario el resumen de cambios y pedir permiso para fusionar en `main` y subir.
- [ ] **Step 3:** El usuario crea el proyecto en Cloudflare Pages con la tabla «Publicación» del diseño. Si `master-navidad-psp` está ocupado, elige otro nombre y se cambia `site`.
- [ ] **Step 4:** Comprobar en la dirección publicada la portada, las nueve lecciones y `/chuleta.html#servidor-concurrente`: código 200 y sin errores de consola.
