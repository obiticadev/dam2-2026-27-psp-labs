# 04 · El patrón central (`obtenerArmaCargada`)

Sesiones: [S14](../talleres/S14-obtener-bici/README.md) · [S15](../talleres/S15-biblioteca-auxiliares/README.md) ·
[S16](../talleres/S16-cierre-durante-operacion/README.md) · [S17](../talleres/S17-dos-recursos-orden/README.md) ·
[S27](../talleres/S27-integrador-esqui/README.md) · [S30](../talleres/S30-reconstruccion/README.md)

## Los ocho pasos

1. ¿Ha terminado? → `TERMINADO` sin consumir nada.
2. Adquirir 1 permiso y leer existencias.
3. Si quedan, intentar los N−1 sin esperar.
4. Si los consigue, modificar con acceso exclusivo.
5. Devolver lo adquirido (N−1 y el inicial) **antes** de seguir.
6. Si quedaban pero no lo consiguió → pausa sin permisos y otra vuelta.
7. Si **no** quedaban → alternativa.
8. Devolver un enum que distinga lo conseguido del cierre.

```mermaid
flowchart TD
    S([vuelta]) --> C{¿cerrado?}
    C -- sí --> T[CERRADO]
    C -- no --> L[acquire 1 · leer]
    L --> Q{¿quedan?}
    Q -- sí --> A{tryAcquire N-1}
    A -- sí --> M[descontar · release N-1]
    A -- no --> R1[release 1]
    M --> R2[release 1]
    Q -- no --> R3[release 1]
    R2 --> OK[UNIDAD]
    R1 --> P[pausa sin permisos] --> S
    R3 --> ALT{alternativa}
    ALT -- conseguida --> AL[ALTERNATIVA]
    ALT -- no --> P
```

## Ocupado ≠ vacío

| Situación | Acción |
|---|---|
| Quedan, pero no consigo los N | **reintentar** |
| No quedan | **alternativa** |

Confundirlas consume la alternativa con existencias disponibles (diagnóstico «Se utiliza
la alternativa aunque todavía hay existencias»).

## Cierre durante la operación (S16)

El contrato debe decir qué pasa con la unidad si el servicio cierra **después** de
conseguirla: se devuelve, se consume o se pierde. En 30Nov la pistola se pierde sin que
esté escrito. En S16 se devuelve, y así se conserva el total.

## `finally` en la ampliación

```java
semaforo.acquireUninterruptibly();
try {
    if (hay) {
        if (semaforo.tryAcquire(N - 1)) {
            try { llamadaQuePuedeLanzar(); modificar(); }
            finally { semaforo.release(N - 1); }
        }
    }
} finally {
    semaforo.release();
}
```

Cada permiso se devuelve **una vez** en todos los recorridos, también ante excepciones.

## Varios recursos (S17)

Orden global de adquisición en **todos** los métodos y comprobar todo antes de modificar
nada. Nunca llames a la alternativa teniendo permisos del recurso principal.
