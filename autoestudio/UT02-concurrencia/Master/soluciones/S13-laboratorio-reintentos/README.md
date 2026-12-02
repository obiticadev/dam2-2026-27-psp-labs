# Solución razonada S13 · Laboratorio de reintentos

## 1. `cogerConReintento`: retener el permiso al reintentar

El original adquiere el permiso de lectura **fuera** del bucle y lo mantiene durante
todas las vueltas. Con N = 2 y dos cocineros, cada uno tiene 1 y ambos intentan el otro
con `tryAcquire(1)`: los dos fallan siempre. Ninguno se bloquea en `acquire`, pero
**ninguno progresa** (*livelock*). Reparación: el `acquire` de lectura va dentro del bucle
y se suelta antes de la pausa (igual que S12).

## 2. `reponer`: escribir desde una lectura antigua

`leida` se obtuvo con un permiso ya devuelto. Si otro hilo repone entre medias,
`cantidad = leida + cuanto` **borra** su reposición (*lost update*). Reparación: leer y
escribir dentro de la misma exclusión. Como el método empieza sin permisos, puede
esperar con `acquire(permisos)` (patrón B).

```java
semaforo.acquireUninterruptibly(permisos);
cantidad = cantidad + cuanto;
semaforo.release(permisos);
```

## 3. `tirarCaducado`: `tryAcquire(N-1) && condición`

Con la despensa vacía, `tryAcquire` acierta y la condición falla. Se sale del `if` con
N−1 permisos que **nadie devuelve**. Reparación: la condición primero, en su propio
`if`. Bonus: así no se piden los N−1 cuando no hace falta.

## Qué detectan las pruebas y qué no

- El *livelock* se detecta de forma determinista con un lector externo (dos fallos
  seguidos sin soltar el permiso). La prueba de dos cocineros con N = 2 lo detecta
  casi siempre, pero depende de la planificación.
- La pérdida de reposiciones se fuerza con una intercalación concreta, sin depender
  de la suerte.
