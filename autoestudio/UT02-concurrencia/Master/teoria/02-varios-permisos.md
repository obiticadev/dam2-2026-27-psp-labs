# 02 · Varios permisos: capacidad

Sesiones: [S05](../talleres/S05-aparcamiento/README.md) · [S06](../talleres/S06-mesas-grupos/README.md) ·
[S07](../talleres/S07-ascensor-capacidad-exclusion/README.md) · [S08](../talleres/S08-laboratorio-permisos/README.md)

## Un permiso puede significar cosas distintas

| Semáforo | Un permiso es… | ¿Retenerlo mucho tiempo? |
|---|---|---|
| `Semaphore(1)` de exclusión | «yo estoy dentro de la sección crítica» | No: lo mínimo |
| `Semaphore(K)` de capacidad | una plaza, una silla, una lavadora | Sí, mientras se usa |
| `Semaphore(N)` del protocolo de lectores (bloque 3) | «estoy leyendo» | No |

## Cantidades exactas

- `acquire(k)` es **todo o nada**: o consigue `k` o espera sin quedarse ninguno.
- `release(k)` devuelve `k`. El semáforo **no comprueba** quién libera ni si se adquirió:
  devolver de más crea permisos que no existen y devolver de menos los pierde para siempre.

```mermaid
flowchart TD
    A[6 sillas] -->|grupo A: acquire 4| B[2 libres]
    B -->|grupo B pide 3| C{¿hay 3?}
    C -- no --> D[B espera sin coger ninguna]
    B -->|A: release 4| E[6 libres]
    E --> F[B consigue 3]
```

Pedir de uno en uno (`for … acquire()`) permite que dos grupos se queden con la mitad cada
uno y se esperen mutuamente: **interbloqueo** (S06).

## Capacidad y exclusión a la vez

Si además del límite hay un dato compartido (una lista), hace falta **otro** semáforo de
exclusión. Orden: primero la capacidad (larga), después la exclusión (corta), y nunca
esperar la capacidad teniendo la exclusión (S07).

## Errores de balance (S08)

- `release()` fuera del `if` donde se adquirió → sobreliberación.
- Dos `tryAcquire()` sueltos para dos permisos → si falla el segundo, el primero se pierde.
- Regla: **cada `release` vive en la rama de su `acquire` y devuelve la misma cantidad.**
