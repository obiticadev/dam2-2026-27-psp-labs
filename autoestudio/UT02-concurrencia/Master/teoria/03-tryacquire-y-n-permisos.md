# 03 · `tryAcquire` y el protocolo de N permisos

Sesiones: [S09](../talleres/S09-probador/README.md) · [S10](../talleres/S10-pizarra-lectores/README.md) ·
[S11](../talleres/S11-dispensador/README.md) · [S12](../talleres/S12-reintentos/README.md) ·
[S13](../talleres/S13-laboratorio-reintentos/README.md)

## Intentar sin esperar

| Método | Si no hay permisos |
|---|---|
| `acquireUninterruptibly(k)` | espera |
| `tryAcquire(k)` | devuelve `false` al instante y **no se queda ninguno** |

## El protocolo de N permisos (convención de clase)

N = número de hilos que usan el recurso. **Leer = 1 permiso. Escribir = los N.**

```mermaid
flowchart LR
    subgraph Semáforo de N = 4
    P1((1)) --- P2((2)) --- P3((3)) --- P4((4))
    end
    L1[lector] -. 1 .-> P1
    L2[lector] -. 1 .-> P2
    E[escritor] -. necesita los 4 .-> P4
```

- Varios lectores a la vez; el escritor no convive con ningún lector.
- **Solo funciona si todos los métodos que escriben toman los N.** Es un acuerdo
  entre los métodos de la clase, no algo que haga el semáforo por sí solo.

## Leer con 1 y ampliar a N (patrón C)

```mermaid
flowchart TD
    A[acquire 1] --> B{¿condición?}
    B -- no --> F[LLENO / VACÍO]
    B -- sí --> C{tryAcquire N-1}
    C -- sí --> D[modificar · release N-1 · HECHO]
    C -- no --> E[OCUPADO]
    D --> G[release 1]
    E --> G
    F --> G
```

- Mientras conservas 1 permiso, nadie puede reunir los N: lo leído sigue siendo cierto.
- **Conservar el permiso de lectura no reserva ninguna unidad.**
- `acquire(N-1)` teniendo 1 → interbloqueo si otro hace lo mismo. Por eso `tryAcquire`.
- Condición **antes** y en su propio `if`. `if (tryAcquire(N-1) && cond)` pierde N−1 cuando
  la condición es falsa.

## Reintentar (S12)

```mermaid
stateDiagram-v2
    [*] --> Leer: acquire 1
    Leer --> Vacio: no quedan
    Leer --> Ampliar: quedan
    Ampliar --> Hecho: tryAcquire ok
    Ampliar --> Soltar: tryAcquire falla
    Soltar --> Pausa: release 1
    Pausa --> Leer: otra vuelta
    Vacio --> [*]
    Hecho --> [*]
```

- **Soltar antes de esperar** y **volver a leer** en cada vuelta.
- Si dos hilos retienen su permiso y reintentan, ninguno progresa (*livelock*, S13).
- Aunque todos suelten, nada garantiza el turno: si siempre hay lectores, un escritor
  puede no progresar. Las pruebas de estrés no demuestran lo contrario.
