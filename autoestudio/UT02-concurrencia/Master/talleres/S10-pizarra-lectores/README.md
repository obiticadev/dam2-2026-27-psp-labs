# S10 · Pizarra: leer con 1, escribir con N

Bloque 3 · tryAcquire y N permisos · [Teoría 03](../../teoria/03-tryacquire-y-n-permisos.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

S09: ¿qué devuelve `tryAcquire()` si no hay permisos? ¿Y `acquireUninterruptibly()`?

## Contexto

Es el día/noche de Herrería y el granjero dormido de Gallinas. Muchos hilos consultan
la fase continuamente y un reloj la cambia de vez en cuando. Si las lecturas fueran
exclusivas (un permiso), los lectores se estorbarían entre sí sin necesidad.

## Objetivo de aprendizaje

Patrones A y B de la chuleta. N = número de hilos que pueden usar el recurso a la vez:
cada lector ocupa 1 y el escritor ocupa los **N**, así que no convive con ningún lector.

## Qué implementas — `Pizarra.java`

| Método | Qué hace |
|---|---|
| `leerFase()` | lectura compartida |
| `cambiarFase(Fase)` | escritura exclusiva |

## Contrato

**`Fase leerFase()`**: adquiere **1** permiso (puede esperar si un escritor tiene los N),
lee y lo devuelve. Pueden leer hasta N hilos a la vez.

**`void cambiarFase(Fase nueva)`**
- Adquiere los **N a la vez**: espera hasta que no quede ningún lector.
- Asigna y devuelve los N.
- Aquí sí puede esperar, porque **no tiene ningún permiso** al empezar (comparar con S11).

Sin cierre ni alternativa. Estado final: N permisos disponibles.

## Restricciones

Patrón de examen: `acquireUninterruptibly()` / `acquireUninterruptibly(permisos)`.
Java general: `ReentrantReadWriteLock` (fuera del recorrido).

## Criterios de aceptación

- Con N−1 lectores dentro, otro lector **entra**.
- Con 1 lector dentro, `cambiarFase` **espera** y no modifica hasta que sale.
- 4 lectores × 3000 lecturas y 300 cambios: balance correcto.

## Predicción

Si un lector usara `acquire(N)`, ¿seguiría siendo correcto? ¿Qué perderías? Si el
reloj usara `acquire(1)`, ¿qué podría ver un lector?

## Comprobar

Tarea **PSP: comprobar una sesión → S10**.

## Variante sin copiar

`avanzarFase()`: pasa a la siguiente fase **según la actual** (MAÑANA→TARDE→NOCHE→MAÑANA).
¿Puedes leer con 1, soltar y escribir con N? (Recuerda S04.)
