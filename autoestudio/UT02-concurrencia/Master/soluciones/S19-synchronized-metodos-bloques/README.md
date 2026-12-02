# Solución razonada S19 · synchronized

```java
public synchronized void ingresar(int cantidad) {
    saldo += cantidad;
}

public void registrarMovimiento(String concepto) {
    String linea = formatear(concepto);
    synchronized (this) {
        historial.add(linea);
    }
}

public void contarOperacion() {
    synchronized (Cuenta.class) {
        operacionesGlobales++;
    }
}
```

## Razonamiento

- `synchronized` en un método de instancia = `synchronized (this)` sobre todo el cuerpo.
- **Bloque mínimo:** `formatear` es lento y no toca estado compartido. Dentro del bloque
  retendría el monitor 200 ms y bloquearía `ingresar` en esa cuenta.
- **Identidad del monitor:** `operacionesGlobales` es único. Si cada cuenta usa `this`,
  hay cuatro cerrojos distintos para un único dato: no se excluyen entre sí. `Cuenta.class`
  es un objeto único compartido por todas. Con una sola cuenta el fallo no se ve; por eso
  la prueba usa cuatro y además comprueba directamente que el hilo espera a `Cuenta.class`.
- Liberación automática: el monitor se suelta al salir del bloque por cualquier camino,
  también por excepción. Es la gran diferencia con `Lock` y `Semaphore`.
