# Solución razonada S10 · Pizarra

```java
public Fase leerFase() {
    Fase valor;
    semaforo.acquireUninterruptibly();
    valor = fase;
    semaforo.release();
    return valor;
}

public void cambiarFase(Fase nueva) {
    semaforo.acquireUninterruptibly(permisos);
    fase = nueva;
    semaforo.release(permisos);
}
```

## Razonamiento

- Mientras haya un lector con 1 permiso, `acquire(N)` no puede completarse: el
  escritor espera. Mientras el escritor tiene los N, ningún lector entra.
- `acquire(N)` es todo o nada (S06): el escritor no acumula permisos a medias mientras
  espera, así que no bloquea a los lectores que llegan. Contrapartida: si siempre hay
  algún lector, el escritor puede esperar mucho (**inanición del escritor**).
- El escritor **puede esperar** porque empieza sin permisos. En S11 el escritor ya tiene
  1 de lectura: esperar los N−1 interbloquearía, por eso allí se usa `tryAcquire`.

## Variante

Leer con 1, soltar y escribir con N **no** es seguro: entre medias otro reloj puede
avanzar y se saltaría una fase (S04). Haz todo con los N, o usa el patrón de S11
(leer con 1 y ampliar sin soltarlo).
