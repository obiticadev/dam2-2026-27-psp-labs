# Solución razonada S23 · Nevera con ReentrantLock

```java
public boolean meter(Helado helado) {
    boolean metido = false;
    cerrojo.lock();
    try {
        if (helados.size() < capacidad) {
            inspector.revisar(helado);
            helados.addLast(helado);
            metido = true;
        }
    } finally {
        cerrojo.unlock();
    }
    return metido;
}

public Helado sacar() {
    Helado helado;
    cerrojo.lock();
    try {
        helado = helados.pollFirst();
    } finally {
        cerrojo.unlock();
    }
    return helado;
}
```

## Razonamiento

- `lock()` va **antes** del `try`: si estuviera dentro y fallara, el `finally` haría
  `unlock()` de un cerrojo que no tienes (`IllegalMonitorStateException`).
- Un `ReentrantLock` pertenece al hilo que lo cerró. Si ese hilo sale por una
  excepción sin `unlock()`, **nadie más puede abrirlo**: el mutante `unlock-sin-finally`
  deja la nevera bloqueada para siempre.
- **Criterio del `finally`:** hace falta porque `revisar()` puede lanzar. En `sacar()`
  nada lanza, pero con `Lock` se escribe siempre así por convención: es barato y
  evita sorpresas si el código cambia.
- La excepción **no** se captura dentro: el contrato dice que debe llegar a quien llama.
  `finally` libera el cerrojo sin ocultar el error.

## Comparación

| | `Semaphore(1)` | `ReentrantLock` | `synchronized` |
|---|---|---|---|
| ¿Quién libera? | cualquier hilo | solo el propietario | automático al salir del bloque |
| Liberación ante excepción | `finally` manual | `finally` manual | automática |
| Intento sin esperar | `tryAcquire` | `tryLock` (S24) | no existe |
