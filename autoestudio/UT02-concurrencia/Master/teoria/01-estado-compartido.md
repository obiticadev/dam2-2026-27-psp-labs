# 01 · Estado compartido y semáforo de un permiso

Sesiones: [S01](../talleres/S01-contador-visitas/README.md) ·
[S02](../talleres/S02-marcador-record/README.md) · [S03](../talleres/S03-taquilla/README.md) ·
[S04](../talleres/S04-consolidacion-cierre/README.md)

## Condición de carrera

`visitas++` no es una instrucción, son tres: **leer**, **sumar** y **escribir**. Si dos
hilos se intercalan, una suma se pierde:

```mermaid
sequenceDiagram
    participant A as Hilo A
    participant M as visitas (memoria)
    participant B as Hilo B
    A->>M: lee 5
    B->>M: lee 5
    A->>M: escribe 6
    B->>M: escribe 6
    Note over M: se esperaban 7
```

El resultado depende de la planificación: puede salir bien mil veces y fallar la mil una.
Por eso no basta con «probar muchas veces».

## Semáforo de 1 permiso = exclusión mutua

```java
semaforo.acquireUninterruptibly();   // si no hay permiso, el hilo espera
// sección crítica
semaforo.release();                  // devuelve el permiso
```

- Solo un hilo puede estar entre `acquire` y `release`.
- La **lectura** también se protege: así ve un valor completo y actualizado (el
  semáforo garantiza la visibilidad entre hilos).
- `acquireUninterruptibly()` evita el `try/catch (InterruptedException)` de `acquire()`.

## Comprobar y actuar

Si una decisión depende de un dato, comprobar y actuar van **en la misma adquisición**.
Dos métodos bien protegidos por separado no forman una operación protegida (S04).

```mermaid
flowchart LR
    A[acquire] --> B{¿quedan?}
    B -- sí --> C[descontar · VENDIDA]
    B -- no --> D[AGOTADA]
    C --> E[release]
    D --> E
    E --> F[return resultado]
```

## Estilo del recorrido

- Un único `return` al final; el resultado en una variable local.
- Un `release` común a todos los caminos cuando sea posible.
- Enum en lugar de `boolean` cuando hay más de un motivo para «no».

## ¿Cuándo `finally`?

Cuando, entre la adquisición y la liberación, el flujo **puede salir** sin pasar por el
`release`: una llamada que puede lanzar, un `return` intermedio, etc. El criterio **no** es
«lectura o escritura». Una lectura trivial con un recorrido controlado puede escribirse
sin `finally`: adquirir, leer, liberar, devolver.
