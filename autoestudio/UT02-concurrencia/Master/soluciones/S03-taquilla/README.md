# Solución razonada S03 · Taquilla

```java
public ResultadoVenta venderEntrada() {
    ResultadoVenta resultado;
    semaforo.acquireUninterruptibly();
    if (entradas > 0) {
        entradas--;
        resultado = ResultadoVenta.VENDIDA;
    } else {
        resultado = ResultadoVenta.AGOTADA;
    }
    semaforo.release();
    return resultado;
}
```

## Razonamiento

Lo que se comprueba con el permiso solo sigue siendo cierto **mientras se conserva
el permiso**. Si se libera tras comprobar, la información queda *antigua*: otro hilo
puede vender entre medias. Por eso comprobar y descontar van dentro de la misma
adquisición.

Hay un único `release` después del `if`. Así, los dos recorridos devuelven el
permiso sin duplicar código. Duplicarlo en cada rama funciona, pero es fácil olvidar
una, y eso es justo lo que hace el mutante `agotada-sin-release`.

¿`try/finally`? Entre `acquire` y `release` no hay nada que pueda lanzar ni salir
antes. Si añadieras, por ejemplo, un registro externo que pudiera fallar, el
`finally` sería necesario.

## Por qué un enum

`true/false` no dice qué ha pasado. Con un enum, quien llama distingue los casos y el
compilador te avisa si cambias los valores. A partir de S11 habrá tres resultados
(HECHO / LLENO / OCUPADO) y un `boolean` ya no bastaría.

## Variante

```java
public ResultadoVentaMultiple venderVarias(int n) {
    ResultadoVentaMultiple r;
    semaforo.acquireUninterruptibly();
    if (entradas >= n) { entradas -= n; r = VENDIDAS; } else { r = INSUFICIENTES; }
    semaforo.release();
    return r;
}
```
