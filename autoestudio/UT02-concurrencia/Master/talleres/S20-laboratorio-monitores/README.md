# S20 · Laboratorio: `sleep` con el monitor y monitores distintos

Bloque 5 · synchronized · [Teoría 05](../../teoria/05-synchronized-y-monitores.md) · Pistas: [PISTAS.md](PISTAS.md)

Sesión de **laboratorio de errores** basada en `Manguera.cargarGlobo()` de 30Nov.

## Calentamiento (10 min)

S19: ¿qué objeto sirve de monitor en un método `synchronized`? ¿Y para proteger un `static`?

## Contexto

Una fuente tiene un único grifo. Si está ocupado, el niño **no espera**: se va
(`false`). Llenar tarda 800 ms. Además se cuentan las botellas de **todas** las fuentes.

## Objetivo de aprendizaje

- `sleep` **no libera** el monitor: un método `synchronized` que duerme bloquea a todos.
- Reservar un recurso con una bandera dentro del monitor, usarlo fuera y liberarlo dentro.
- `synchronized (new Object())` no protege nada.

## Qué reparas — `Fuente.java`

| Método | Síntoma |
|---|---|
| `llenarBotella()` | con 3 niños, nadie recibe `false`: esperan en fila 800 ms cada uno |
| `anotarBotella()` | el total del parque sale menor de lo esperado |

## Contrato

**`boolean llenarBotella()`**
- Con el monitor: si el grifo está libre, se **marca ocupado** (reserva).
- Sin el monitor: `Pausa.dormir(LLENADO_MS)`.
- Con el monitor: se marca libre. Devuelve `true`.
- Si estaba ocupado → `false` **inmediatamente**, sin esperar.
- Estado final: grifo libre.

**`void anotarBotella()`**: suma 1 a `botellasTotales` con un monitor común a todas las fuentes.

## Restricciones

Solo `synchronized`: sin `wait` (nadie espera al grifo), sin `Semaphore` ni `Lock`.

## Criterios de aceptación

- Mientras se llena no se tiene el monitor.
- Mientras A llena, B recibe `false` sin quedar bloqueado.
- 4 fuentes × 2 hilos × 20 000 → 160 000.

En este taller las pruebas **fallan** hasta que repares.

## Predicción

En el original, ¿qué estado muestra el niño B mientras A llena: `WAITING`, `BLOCKED` o
`TIMED_WAITING`? ¿Por qué `esUsada` en 30Nov no sirve para nada?

## Comprobar

Tarea **PSP: comprobar una sesión → S20**.

## Variante sin copiar

Cambia el contrato: si el grifo está ocupado, el niño **espera dormido** hasta que se
libere. ¿Dónde pones `wait()` y `notifyAll()`? ¿Sigue llenando fuera del monitor?
