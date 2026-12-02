# Solución razonada S25 · Dos cerrojos

El código completo está en `src/estudio/s25/Banco.java`.

## Razonamiento

- **El orden por papel no es un orden global.** «Origen primero» parece un orden, pero
  A(1→2) bloquea 1 → 2 y B(2→1) bloquea 2 → 1: espera circular. Ordenar por `id` hace
  que **todos** bloqueen 1 antes que 2.
- **`finally` anidados:** si el segundo `lock()` no llega a ejecutarse, el `finally`
  exterior sigue liberando el primero. Cada cerrojo tiene su propio `try`.
- **Validar `origen == destino`:** con `ReentrantLock` no se bloquearía (es reentrante),
  pero el resultado no tendría sentido. Con un `Semaphore(1)` por cuenta se quedaría
  bloqueado para siempre (el semáforo no es reentrante).

## Variante con tryLock

Evita la espera circular sin necesidad de orden: quien no consigue el segundo suelta el
primero. A cambio aparece `OCUPADO`, y dos hilos podrían ceder siempre el uno al otro
(*livelock*) si reintentan a la vez sin pausa.
