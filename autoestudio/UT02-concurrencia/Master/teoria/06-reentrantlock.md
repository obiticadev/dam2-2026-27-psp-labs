# 06 · `ReentrantLock`

Sesiones: [S23](../talleres/S23-nevera-lock/README.md) · [S24](../talleres/S24-trylock-impresora/README.md) ·
[S25](../talleres/S25-dos-cerrojos-transferir/README.md) · [S26](../talleres/S26-lock-frente-a-monitor/README.md)

## Forma canónica

```java
cerrojo.lock();          // fuera del try
try {
    // sección crítica
} finally {
    cerrojo.unlock();
}
return resultado;        // después del finally
```

- El cerrojo pertenece al hilo que lo cerró. Si sale sin `unlock`, **nadie** puede abrirlo.
- `unlock()` sin tenerlo → `IllegalMonitorStateException`.
- Es **reentrante**: el mismo hilo puede cerrarlo varias veces y debe abrirlo las mismas.

## `tryLock`

```mermaid
flowchart TD
    A{tryLock} -- true --> B[try · usar · finally unlock] --> C[HECHO]
    A -- false --> D[OCUPADO · no hay nada que liberar]
    D --> E[pausa fuera del recurso] --> A
```

## Dos cerrojos

Orden global (por ejemplo, por `id`) y dos `try/finally` anidados. «Origen primero» no
es un orden global: A(1→2) y B(2→1) se cruzan.

## Frente a los otros

| | `Semaphore` | `ReentrantLock` | `synchronized` |
|---|---|---|---|
| Propietario | no | sí | sí |
| Intento sin esperar | `tryAcquire` | `tryLock` | — |
| Varios a la vez | sí (N permisos) | no | no |
| Liberación por excepción | manual | manual (`finally`) | automática |
