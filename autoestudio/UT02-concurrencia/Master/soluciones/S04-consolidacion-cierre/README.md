# Solución razonada S04 · Cierre y reparación

```java
public boolean estaCerrado() {
    boolean valor;
    semaforo.acquireUninterruptibly();
    valor = cerrado;
    semaforo.release();
    return valor;
}

public void cerrar() {
    semaforo.acquireUninterruptibly();
    cerrado = true;
    semaforo.release();
}

public boolean inscribirSiAbierto() {
    boolean inscrito = false;
    semaforo.acquireUninterruptibly();
    if (!cerrado) {
        inscritos++;
        inscrito = true;
    }
    semaforo.release();
    return inscrito;
}
```

## Qué fallaba

`estaCerrado()` está bien protegido, pero **devuelve un dato que deja de estar
protegido al volver**. Entre su `release` y el `acquire` de la inscripción, otro hilo
puede cerrar. Cada acceso por separado es correcto; la combinación no lo es.

La ventana es diminuta, por eso «casi siempre funciona». La prueba no se fía de la
suerte: detiene al corredor exactamente en esa ventana y cierra.

## Regla general

Métodos protegidos por separado **no componen**. Si una decisión depende de un dato,
la decisión y la acción van en la misma sección protegida. En S14 verás la excepción
controlada: usar un dato antiguo solo para elegir camino, nunca para modificar.

## En el protocolo de N permisos

Con un semáforo de N permisos, `cerrar()` adquiere los N (patrón B) y `estaCerrado()`
uno. Así varios hilos pueden consultar el cierre a la vez. Es lo que hace `Cierre` en S14.
