# S01 · Contador de visitas

Bloque 1 · Estado compartido · [Teoría 01](../../teoria/01-estado-compartido.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

Lee la sección «Condición de carrera» de la teoría 01. Sin mirar código, escribe en
un papel los tres pasos en que se descompone `visitas++`.

## Contexto

Una web cuenta sus visitas en un `int`. Cada petición es un hilo. `Demo.java` lanza
4 hilos que suman 100 000 visitas cada uno con `registrarSinProteger()`.

## Objetivo de aprendizaje

Usar un `Semaphore` de **un permiso** como exclusión mutua: adquirir, operar y
liberar exactamente lo adquirido, tanto al escribir como al leer.

## Qué implementas — `Contador.java`

| Método | Qué hace |
|---|---|
| `registrarVisita()` | suma una visita |
| `leerVisitas()` | devuelve el valor actual |

## Contrato

**`void registrarVisita()`**
- Suma exactamente 1 a `visitas`.
- Si otro hilo tiene el permiso, **espera** hasta conseguirlo: no reintenta ni abandona.
- Adquiere 1 permiso y devuelve 1 permiso. Al terminar, el semáforo vuelve a tener 1.
- No hay cierre ni alternativa en este ejercicio.

**`int leerVisitas()`**
- Devuelve el valor de `visitas` leído **mientras tiene el permiso**.
- Espera igual que la escritura si el permiso está ocupado.
- No modifica nada y devuelve el permiso antes de terminar.

## Restricciones

- **Recorrido de examen:** `acquireUninterruptibly()` / `release()` del semáforo
  recibido. Sin `synchronized`, sin `AtomicInteger`, sin `volatile`.
- **Java general (fuera del recorrido):** `AtomicInteger.incrementAndGet()` resolvería
  el contador sin semáforo; aquí no se usa porque el objetivo es el semáforo.

## Criterios de aceptación

- 1000 registros en un hilo → 1000.
- Si la prueba se queda el único permiso, tu escritura y tu lectura **esperan**.
- 8 hilos × 20 000 → 160 000, en tres rondas.
- Al terminar, el semáforo tiene su permiso; nadie libera lo que no adquirió.

## Predicción (antes de ejecutar)

Ejecuta `Demo` primero con tu método sin implementar. ¿Cuánto crees que saldrá
«Sin proteger»? ¿Siempre lo mismo? Después implementa y explica por qué «Con
semáforo» da exactamente 400 000.

## Comprobar

Tarea de VS Code **PSP: comprobar una sesión → S01**.

## Variante sin copiar

Añade `registrarVarias(int n)` que sume `n` de una vez, protegido. ¿Es lo mismo
llamar `n` veces a `registrarVisita()`? Piensa qué ve un lector entre medias.

Solución razonada (después de intentarlo): `soluciones/S01-contador-visitas/README.md`.
