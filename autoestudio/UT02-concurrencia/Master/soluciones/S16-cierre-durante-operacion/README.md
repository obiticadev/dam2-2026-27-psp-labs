# Solución razonada S16 · Cierre durante la operación

El código completo está en `src/estudio/s16/Cocina.java`. Lo esencial:

```java
semaforoOllas.acquireUninterruptibly();
try {
    if (ollas == 0) {
        agotadas = true;
    } else if (semaforoOllas.tryAcquire(permisos - 1)) {
        try {
            registro.anotar("olla retirada");
            ollas--;
            conseguida = true;
        } finally {
            semaforoOllas.release(permisos - 1);
        }
    }
} finally {
    semaforoOllas.release();
}
```

## `finally` anidados: cada permiso, una vez

| Recorrido | `finally` interior | `finally` exterior | Total devuelto |
|---|---|---|---|
| agotadas | — | 1 | 1 = 1 adquirido |
| ocupado | — | 1 | 1 = 1 |
| éxito | N−1 | 1 | N = N |
| `anotar` lanza | N−1 | 1 | N = N, y la excepción sigue |

El mutante `libera-dos-veces` pone `release(permisos)` en el interior: en el éxito
devuelve N + 1. El mutante `sin-finally-interior` pierde N−1 cuando `anotar` lanza.

El criterio para poner `finally` es que entre la adquisición y la liberación hay una
llamada que **puede lanzar** (`anotar`). No tiene que ver con que sea lectura o escritura.

## El cierre durante la preparación

El contrato decide que la unidad **vuelve**. Así se conserva la invariante «ollas +
consumidas = iniciales» aunque el concurso termine en cualquier momento. 30Nov no la
devuelve: la pistola desaparece del juego. Puede ser una decisión válida, pero tiene
que estar escrita.

La preparación se hace **sin permisos**. Dormir con los N bloquearía a todos 1,5 s; dormir
con el de lectura impediría cualquier escritura.

## Segundos y milisegundos

`PREPARACION_MS = 1500` ya está en milisegundos. `Duration.ofSeconds(1500)` son 25
minutos: el mutante `segundos-por-milisegundos` pide 1 500 000 ms. En 30Nov,
`Thread.sleep(Duration.ofSeconds(ms))` tiene el mismo problema. La versión correcta es
`Thread.sleep(ms)` o `Duration.ofMillis(ms)`.
