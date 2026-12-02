# Solución razonada S06 · Mesas por grupos

```java
public void reservarMesa(int comensales) {
    if (comensales < 1 || comensales > totalSillas) {
        throw new IllegalArgumentException("Grupo no válido: " + comensales);
    }
    sillas.acquireUninterruptibly(comensales);
}

public void liberarMesa(int comensales) {
    sillas.release(comensales);
}
```

## Razonamiento

- `acquire(k)` es **todo o nada**: o consigue los `k` o espera sin quedarse ninguno.
  Pedirlos de uno en uno permite que A tenga 3 y B tenga 3 y que cada uno espere la
  silla que tiene el otro: **interbloqueo**. El mutante `de-una-en-una` lo muestra.
- La validación va antes de adquirir. Con `comensales > totalSillas`, `acquire` no
  terminaría nunca.
- Liberar debe devolver exactamente lo adquirido. El semáforo no lo comprueba: si
  devuelves de menos (mutante `libera-de-menos`), el restaurante «encoge» para siempre.

## Relación con el protocolo de N permisos

`acquire(N)` para escribir (S10) es este mismo «todos a la vez». El patrón de S11
(1 + `tryAcquire(N-1)`) pide en **dos tandas**. Por eso la segunda tanda **no puede
esperar**: tendría el mismo riesgo de interbloqueo que pedir las sillas de una en una.
