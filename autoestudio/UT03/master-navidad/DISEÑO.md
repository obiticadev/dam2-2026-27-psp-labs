# master-navidad · Diseño

Fecha: 2026-12-22. Estado: **pendiente de aprobación**. Las decisiones marcadas con **(P)** son propuestas mías, no tuyas: corrígelas si no encajan.

## Intención

Aprender y controlar la UT03 de PSP (comunicaciones en red) en **7 días**, haciendo los nueve ejercicios propuestos de [`chuleta-psp.html`](../chuleta-psp.html). Cada ejercicio se entiende primero con un diagrama animado, al estilo de [Designed to Scale](https://designedtoscale.app/es/), y después se programa en Java desde cero.

## Objetivos

1. Una lección animada por ejercicio, con su mecanismo explicado paso a paso.
2. Parecerse lo máximo posible a la referencia en disposición, estética y animación.
3. Pistas plegadas en cada paso, con enlace a la plantilla exacta de la chuleta.
4. Publicación en `https://master-navidad-psp.pages.dev`.

## No objetivos

- Mostrar la solución completa en Java de ningún ejercicio.
- Ejercicios de UDP, broadcast o multicast. Quedan en la chuleta.
- Ejecutar o corregir Java en el navegador: la web **simula**, y lo dice.
- Cuentas, base de datos, pagos, idiomas o lectura en voz alta.
- **(P)** Buscador propio. La referencia lo tiene para 40 lecciones; aquí hay nueve y la chuleta ya trae el suyo.

## Antiobjetivos (fracaso aunque funcione)

- Un diagrama bonito que no enseñe el orden real de lo que ocurre.
- Una pista que resuelva el ejercicio en lugar de orientar.
- Una animación que contradiga a Java: por ejemplo, un cliente al que se atiende antes del `accept()`.
- Textos copiados de la chuleta a mano, que luego se desajusten.
- Código, ilustraciones, logo o textos copiados de Designed to Scale. La web es pública: se reproduce el estilo con piezas propias.

## Los siete días

| Día | Lección | Ancla en la chuleta | Qué debe quedar claro |
|---|---|---|---|
| 1 | 1. Recepción | `ejp-recepcion` | `accept()` bloquea; cada conexión tiene su puerto remoto |
| 1 | 2. Taquillas | `ejp-taquillas` | Pila de puertos compartida y cierre por tiempo de espera |
| 2 | 3. Biblioteca, paso 1 | `ejp-biblio-1` | Un hilo por cliente |
| 2 | 4. Biblioteca, paso 2 | `ejp-biblio-2` | Rango de puertos, azar, servidor que es cliente, registro compartido |
| 3 | 5. Biblioteca, paso 3 | `ejp-biblio-3` | Tabla de turnos: cada `writeUTF` tiene enfrente un `readUTF` |
| 4 | 6. Biblioteca, paso 4 | `ejp-biblio-4` | Validar antes de reenviar; comprobar y guardar con el mismo bloqueo |
| 5 | 7. Simulacro: pistas | `ejp-pistas` | El mismo esquema con otros datos |
| 6 | 8. Simulacro: votación | `ejp-votacion` | La respuesta se calcula a partir del registro |
| 7 | 9. Simulacro: ITV | `ejp-itv` | Límite por estación y reintento en círculo |

**Cada día (P):** ver la animación → cerrar las pistas y dibujar cajas, puertos y turnos en papel → programarlo desde cero → repasar la lista «Comprueba». El MASTER de MAUI usa unas 2 horas al día; aquí no se fija duración hasta que hagas el primer ejercicio.

## La pantalla

```
┌ logo · Máster de Navidad PSP ───────────── Chuleta · tema ☾ ┐
├──────────────┬──────────────────────────────┬────────────────┤
│ Día 1   1/2  │ Día 3 / Ejercicio 5          │ PASO 4 / 9     │
│  ▸ Recepción │ Diálogo de ida y vuelta      │ La recepción   │
│  ▸ Taquillas │ [TCP] [9 pasos] [Enunciado]  │ reenvía        │
│ Día 2   0/2  │ ┌──────────────────────────┐ │ explicación    │
│ Día 3   ◀    │ │ indicadores     ⟲   ❚❚   │ │ ┌ Idea clave ┐ │
│  …           │ │                          │ │ └────────────┘ │
│ Día 7        │ │ escenario isométrico     │ │ Qué cambió     │
│              │ │                          │ │ ▸ Pista        │
│              │ │ leyenda                  │ │ [Atrás][Sig. →]│
│ PROGRESO     │ └──────────────────────────┘ ├────────────────┤
│ 2 / 9        │ ①─②─③─❹─⑤─⑥─⑦─⑧─⑨  pasos    │ COMPRUEBA ☐ ☐  │
└──────────────┴──────────────────────────────┴────────────────┘
```

- **Izquierda:** los siete días como carpetas plegables y el progreso.
- **Centro:** título, escenario con indicadores y línea de pasos pulsable.
- **Derecha:** etiqueta del paso (`Problema`, `Técnica`, `Cuidado`, `Resumen`), texto, idea clave o aviso, qué cambió y pista. Debajo, **Comprueba** sustituye al «Aprenderás» de la referencia: son las comprobaciones del ejercicio y las marcas tú tras ejecutar tu Java.
- **Enunciado:** abre un `<dialog>` con el texto íntegro de la chuleta.
- **Móvil:** una columna (escenario, pasos, texto) y Atrás/Siguiente fijos abajo.
- **Teclado:** `←` `→` cambian de paso, `R` repite, `Espacio` pausa.
- **Portada `/`:** los siete días en la misma estética y un botón «Continuar».
- **Dirección:** `/ejercicios/<nombre>/#paso-4`, para poder enlazar un paso concreto.
- **(P)** Una lección cuenta como hecha cuando están marcadas todas sus comprobaciones, no al ver el último paso.

**Estética:** papel crema, contornos oscuros con sombra desplazada, verde para lo activo, violeta para la idea clave, JetBrains Mono alojada en la propia web, cuadrícula isométrica azulada y versión oscura cálida. Título, iconos y logo propios.

## El escenario

### Piezas

| Pieza | Representa |
|---|---|
| Losa con portátil | Programa cliente |
| Bloque hexagonal | Servidor, con el puerto en una etiqueta |
| Bloque pequeño junto al servidor | Hilo que atiende a un cliente |
| Cilindro con candado | Registro compartido; el candado se cierra durante `lock()` |
| Pila de fichas | Puertos libres de `Almacen` |
| Panel | Tabla de turnos, consola o contenido del registro |

### Movimiento

- **Mensajes:** puntos que recorren la línea. Colores con leyenda: conexión, petición, respuesta y error. La etiqueta muestra lo enviado (`writeUTF("S12345")`).
- **Espera:** el punto late mientras `accept()`, `readUTF()` o `lock()` bloquean.
- **Llegada y fallo:** anillo verde que se expande, o estallido rojo con una ×.
- **Cambio de paso:** primero sale lo que sobra, después se mueve lo que queda, caen las piezas nuevas de una en una, se trazan los enlaces y solo entonces empieza el tráfico. Un anillo en el suelo señala lo que ha cambiado, y los indicadores cuentan hasta su nuevo valor.
- **Cámara:** se planifica para toda la lección y no se mueve mientras la escena siga cabiendo. Los paneles van en una esquina libre, a tamaño de pantalla, sin afectar al encuadre.
- **Zoom propio:** Ctrl + rueda, pellizco, doble clic o `+`/`−`; arrastrar mueve y `0` vuelve al encuadre. Al cambiar de paso se reinicia. En táctil, deslizar cambia de paso.
- **Tiempos de partida, tomados de la referencia:** texto 0,36 s, llegada 0,45 s, fallo 0,65 s, latido 0,8 s, destello 1,5 s.
- **Bucle:** el tráfico del paso se repite hasta pausar o avanzar. Lo que ocurre una sola vez (llenar un registro, crear un hilo) no se duplica en cada vuelta.
- **Azar:** en la animación es fijo por paso, para que el texto coincida con lo que se ve. El texto aclara que en Java cambia.
- **`prefers-reduced-motion`:** no hay viaje ni cámara; se muestra el estado final con las flechas y sus etiquetas numeradas.

## Cómo se construye

```
master-navidad/
  astro.config.mjs · package.json · README.md · DISEÑO.md
  src/
    pages/index.astro
    pages/ejercicios/[slug].astro
    layouts/  components/       marco de la pantalla
    ejercicios/*.ts             nueve archivos de datos, uno por lección
    motor/                      geometría, piezas, rutas y reproductor
    lib/chuleta.ts              extrae textos de la chuleta al compilar
    styles/
  scripts/                      copia de la chuleta y comprobaciones
```

- **Astro 7 estático y TypeScript**, como tus cuestionarios, sin React ni librería de animación. El motor usa SVG, `requestAnimationFrame` y CSS.
- **Una lección es una lista de pasos.** Cada paso declara el estado completo de la escena, no solo el cambio. Así se puede saltar a cualquier paso o volver atrás sin reproducir los anteriores. El motor compara dos estados y anima la diferencia.
- **Datos de cada paso:** título, etiqueta, texto, idea clave o aviso, qué cambió, indicadores, piezas con posición, enlaces, secuencia de mensajes y pista (texto y ancla de plantilla).
- **La chuleta es la única fuente** de enunciado, «Comprueba» y «Cuidado»: se extraen al compilar por el ancla `ejp-*`. Las explicaciones y pistas de cada paso se escriben nuevas, a partir de ella.
- **Chuleta en la web:** se copia a `/chuleta.html` al compilar y no se guarda duplicada en Git. Las pistas abren `/chuleta.html#<ancla>` en otra pestaña.
- **Progreso:** `localStorage`, por comprobación marcada, más el último paso visto y el tema. Si el navegador lo bloquea, la web funciona igual sin recordar.
- **Sin JavaScript o si falla el motor:** quedan legibles el enunciado y el texto de todos los pasos.
- **Accesibilidad:** cada escena tiene una descripción en texto, los controles funcionan con teclado y el color nunca es la única señal.

### Regla de las pistas

Una pista nombra el patrón, la clase o el método y dice qué pensar; como mucho, una expresión de una línea que ya esté en la chuleta. No contiene una clase ni un método completos. Las plantillas de la chuleta sí tienen código de otros ejemplos: por eso se enlazan y no se incrustan.

## Guion de las lecciones

Los títulos exactos pueden ajustarse al escribirlas; el recorrido no.

1. **Recepción:** el problema · abrir el 2100 · `accept()` espera · llega el cliente 1 y su puerto · saludo y cierre · siguiente cliente, otro puerto · tras el cuarto, termina · quinto cliente: `Connection refused` · resumen.
2. **Taquillas:** cuatro puertos en la pila · cuatro hilos hacen `pop()` · por qué va sincronizado · doce clientes al azar · atención en cada taquilla · tres segundos sin clientes · los puertos vuelven · los totales suman 12 · quinta taquilla: `EmptyStackException` · resumen.
3. **Biblioteca 1:** el problema de atender de uno en uno · `accept()` en el principal · nace el hilo · el principal vuelve a esperar · tres clientes a la vez · cada hilo cierra su socket · resumen.
4. **Biblioteca 2:** cuatro recepciones · cuatro catálogos · cliente al azar · la recepción se conecta como cliente · guardar con candado · dos hilos a la vez: uno espera · la lista llega a seis · el fallo del `* 4 + 1` · resumen.
5. **Biblioteca 3:** dos tablas de turnos · la recepción habla primero · el cliente responde · reenvío al catálogo · anotar · vuelve a la recepción · vuelve al cliente · qué pasa si los dos leen: bloqueo · resumen.
6. **Biblioteca 4:** pedir los dos datos · validar · formato incorrecto: no sale de la recepción · válido: catálogo al azar · `PRESTADO` · mismo ISBN en otro catálogo: `NO DISPONIBLE` · séptimo: `LLENO` · carrera si se comprueba fuera del bloqueo · resumen.
7. **Pistas:** del enunciado a las cajas · turnos · validar fecha y hora · clave `fecha + " " + hora` · `RESERVADA` · `OCUPADA` desde otro servidor · `COMPLETO` · registros separados: el error · resumen.
8. **Votación:** cajas y turnos · validar DNI y opción · primer voto · recuento desde el registro · `YA HA VOTADO` · opción D rechazada · contar fuera del bloqueo: recuento falso · resumen.
9. **ITV:** cajas y turnos · validar matrícula y correo · un registro por estación · primera estación al azar · `SIN HUECO`: siguiente · estación caída: `ConnectException`, siguiente · orden en círculo · décima: `COMPLETO` · con una parada, caben seis · resumen.

En los simulacros (7, 8 y 9), **(P)** el paso 1 te pide resolverlo en papel antes de avanzar.

## Comprobaciones

- **Al compilar, falla si:** falta un texto de la chuleta, una pista apunta a un ancla inexistente, un mensaje usa una pieza que no está en la escena o no hay exactamente nueve lecciones repartidas en siete días.
- **Pruebas del motor:** geometría, diferencia entre estados y salto directo a un paso igual que llegar avanzando.
- **En navegador:** recorrer todos los pasos de las nueve lecciones en 1440×900 y 390×844, sin errores de consola, etiquetas tapadas ni desplazamiento horizontal; teclado, tema oscuro, movimiento reducido y progreso tras recargar.
- **Contenido:** contrastar cada lección con su enunciado. Lo que afirme sobre Java y no esté en la chuleta se ejecuta antes con Java real.

## Orden de trabajo

1. Motor, pantalla y **ejercicio 1 completo**. **Parada: lo ves y apruebas aspecto y animación.**
2. Ejercicios 2 a 6, que introducen todas las piezas.
3. Simulacros 7 a 9, portada y repaso en móvil.
4. Publicación.

## Publicación

Cloudflare Pages conectado a `obiticadev/dam2-2026-27-psp-labs`, igual que `master-maui`:

| Ajuste | Valor |
|---|---|
| Nombre del proyecto | `master-navidad-psp` |
| Rama | `main` |
| Directorio raíz | `autoestudio/UT03/master-navidad` |
| Compilación | `npm run build` |
| Salida | `dist` |
| Node | 22.23.4 o posterior (lo exige Astro 7) |
| Rutas vigiladas | `autoestudio/UT03/*` (incluye la chuleta) |

La conexión inicial la haces tú en el panel de Cloudflare. No se usa `wrangler`, por el incidente que documenta el README del MASTER. Subir a GitHub y publicar esperan a tu confirmación. El repositorio ya es público, así que la chuleta no expone nada nuevo.

**Riesgo:** no está confirmado que el nombre `master-navidad-psp` esté libre; se sabrá al crear el proyecto.

## Enfoques considerados

| Enfoque | Valoración |
|---|---|
| **Motor SVG propio con lecciones como datos (elegido por ti)** | Es la técnica de la referencia, da coherencia y facilita corregir. El motor se hace antes que la primera lección. |
| React y librería de animación en Astro | Transiciones resueltas, pero más peso, y las piezas isométricas habría que hacerlas igual. |
| Un SVG a mano por escena | Libertad total, pero unas 80 escenas difíciles de mantener. |

Sobre las soluciones elegiste **mecanismo y pistas**, frente a mostrar solo el mecanismo o el código sincronizado.

## Queda a criterio de quien construya

Coordenadas de cada escena, dibujo exacto de las piezas, nombres internos y redacción final de pasos y pistas, dentro de las reglas anteriores.
