# Solución razonada S24 · tryLock

```java
public ResultadoImpresion intentarImprimir(int paginas) {
    ResultadoImpresion resultado;
    if (cerrojo.tryLock()) {
        try {
            Pausa.dormir(IMPRESION_MS);
            paginasImpresas += paginas;
        } finally {
            cerrojo.unlock();
        }
        resultado = ResultadoImpresion.IMPRESO;
    } else {
        resultado = ResultadoImpresion.OCUPADA;
    }
    return resultado;
}
```

`imprimirConReintento` es el bucle de S09.

## Razonamiento

- `unlock()` sin ser propietario lanza `IllegalMonitorStateException` (mutante
  `unlock-sin-tenerlo`). Es más ruidoso que el `release()` de más de un semáforo, que
  pasa en silencio: el cerrojo protege mejor contra este error.
- Dormir con el cerrojo **mientras se imprime** es correcto: el cerrojo representa la
  impresora en uso. La espera entre intentos, en cambio, se hace sin él.
- **Reentrante:** si el mismo hilo que tiene el cerrojo llama a `tryLock()`, devuelve
  `true` y aumenta el contador interno; hay que hacer tantos `unlock()` como `lock()`.
  Por eso la prueba ocupa el cerrojo desde **otro** hilo.
