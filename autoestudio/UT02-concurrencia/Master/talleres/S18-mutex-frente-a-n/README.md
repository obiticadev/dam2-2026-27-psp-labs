# S18 · Consolidación: protocolo de N frente a mutex

Bloque 4 · Patrón central · [Teoría 07](../../teoria/07-comparativa.md) · Pistas: [PISTAS.md](PISTAS.md)

Sesión de **consolidación**: el código es fácil; el objetivo es **comparar**.

## Calentamiento (10 min)

**Reconstrucción (repaso de S11):** en una hoja en blanco, escribe `meter()` del
protocolo de N permisos. Después compara con tu solución de S11 y anota las
diferencias.

## Contexto

El dispensador de S11 con un único mutex (`Semaphore(1)`). Lectores y escritores se
excluyen todos entre sí. No existe `OCUPADO`: si el mutex está cogido, se espera.

## Objetivo de aprendizaje

Saber elegir. El protocolo de N **no es mejor por defecto**: es útil cuando hay muchas
lecturas concurrentes y pocas escrituras, y obliga a reintentar.

## Qué implementas — `DispensadorMutex.java`

| Método | Qué hace |
|---|---|
| `meter()` | `HECHO` / `LLENO` |
| `sacar()` | `HECHO` / `VACIO` |

## Contrato

- Adquiere el mutex (puede esperar), comprueba y actúa, y lo devuelve.
- Nunca `OCUPADO`: el método no tiene reintentos.
- Sin cierre ni alternativa. Estado final: mutex libre y unidades coherentes.

## Restricciones

Un `Semaphore(1)` y un único `return`.

## Criterios de aceptación

- Lleno/vacío correctos.
- Si la prueba tiene el mutex, `meter` y `sacar` esperan sin modificar.
- 4 + 4 hilos × 2000: las unidades cuadran.

## Comparación (rellénala tú en PROGRESO.md o en un papel)

| Pregunta | Protocolo de N (S11) | Mutex (S18) |
|---|---|---|
| ¿Pueden leer varios a la vez? | | |
| ¿Quién reintenta si está ocupado? | | |
| ¿Puede no progresar un escritor? | | |
| ¿Qué pasa si un método modifica con 1 permiso? | | |
| ¿Cuántos `release` distintos hay que cuadrar? | | |

## Predicción

Ejecuta los `Demo` de S11 y de S18. ¿Cuál tarda menos? ¿Por qué no es una medida fiable
de cuál es «mejor»?

## Comprobar

Tarea **PSP: comprobar una sesión → S18**.

## Variante sin copiar

Reescribe `obtenerBici()` de S14 con un mutex para las bicis. ¿Qué rama desaparece?
¿Sigue haciendo falta el bucle?
