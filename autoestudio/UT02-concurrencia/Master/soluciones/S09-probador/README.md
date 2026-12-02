# Solución razonada S09 · Probador

```java
public ResultadoProbador intentarEntrar() {
    ResultadoProbador resultado;
    if (cabinas.tryAcquire()) {
        resultado = ResultadoProbador.DENTRO;
    } else {
        resultado = ResultadoProbador.OCUPADO;
    }
    return resultado;
}

public void salir() {
    cabinas.release();
}

public boolean probarseConReintentos(int maxIntentos) {
    boolean probado = false;
    int intentos = 0;
    while (!probado && intentos < maxIntentos) {
        intentos++;
        if (intentarEntrar() == ResultadoProbador.DENTRO) {
            Pausa.dormir(DURACION_PRUEBA_MS);
            salir();
            probado = true;
        } else if (intentos < maxIntentos) {
            Pausa.dormir(ESPERA_REINTENTO_MS);
        }
    }
    return probado;
}
```

## Razonamiento

- `tryAcquire()` intenta y responde al instante; `acquire()` espera. El contrato dice
  «nunca espera», así que solo vale el intento.
- Si `tryAcquire` falla, **no** se ha conseguido nada y no hay que devolver nada. El
  mutante `libera-si-ocupado` devuelve un permiso que no tenía: el semáforo acaba con
  más cabinas de las que existen.
- **Dormir con permiso, ¿bien o mal?** Depende de lo que represente el permiso. Aquí
  es una cabina: probarse dentro **es** usarla. En S01 el permiso era exclusión: dormir
  con él detendría a todos sin motivo. La espera entre intentos se hace sin cabina.
- El bucle termina por su condición: `probado` o intentos agotados. Sin `break`.

## Variante (familia)

`tryAcquire(2)` pide las dos a la vez o ninguna; al salir, `release(2)`. Si hay una
libre, `tryAcquire(2)` devuelve `false` y **no** se queda con esa una. Pedirlas de una
en una (`tryAcquire()` dos veces) obligaría a devolver la primera si falla la segunda.
