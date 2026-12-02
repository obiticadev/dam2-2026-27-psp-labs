# Solución razonada S26 · Lock frente a monitor

El código está en `src/estudio/s26/`: la misma cadena `if / else if / else` dentro de
`lock(); try { … } finally { unlock(); }` y dentro de `synchronized (this) { … }`.

## Tabla resuelta

| | Semáforo de N | `ReentrantLock` | `synchronized` |
|---|---|---|---|
| Lecturas concurrentes | sí (1 de N) | no | no |
| Intento sin esperar | `tryAcquire` | `tryLock` | no existe |
| Espera dormida a una condición | no (se reintenta) | `Condition` (fuera del recorrido) | `wait`/`notifyAll` |
| Liberación ante excepción | `finally` manual | `finally` manual | automática |
| Quién puede liberar | cualquier hilo | solo el propietario | automático |
| Error típico | liberar de más o de menos | olvidar `unlock` en `finally` | `if` + `wait`, monitor distinto |

## Prioridad del cierre

El orden de las comprobaciones **es parte del contrato**. Si se mira antes «quedan
entradas», una taquilla cerrada y sin entradas responde `AGOTADA`. Quien llama no
sabría que debe dejar de intentarlo (mutante `agotada-antes-que-cerrada`).

## Predicción

Con una excepción, la versión `synchronized` libera sola. La de `Lock` también, porque
el `unlock` está en `finally`. Una versión con semáforo **sin** `finally` perdería el permiso.
