# Solución razonada S20 · Laboratorio de monitores

```java
public boolean llenarBotella() {
    boolean puedo;
    synchronized (this) {
        puedo = !grifoOcupado;
        if (puedo) {
            grifoOcupado = true;
        }
    }
    if (puedo) {
        Pausa.dormir(LLENADO_MS);
        synchronized (this) {
            grifoOcupado = false;
        }
    }
    return puedo;
}

public void anotarBotella() {
    synchronized (Fuente.class) {
        botellasTotales++;
    }
}
```

## Diagnóstico

1. **`sleep` dentro de `synchronized`:** el hilo duerme **con** el monitor. Los demás
   quedan `BLOCKED` en la entrada del método: nadie recibe `false` y todos esperan en
   fila. Es lo que ocurre en `Manguera.cargarGlobo()`, que además duerme entre 1500 y 3000
   **segundos** por `Duration.ofSeconds(ms)`.
2. **Bandera de reserva:** como el llenado ocurre fuera del monitor, hace falta marcar el
   grifo como ocupado para que otro no llene a la vez. En 30Nov, `esUsada` nunca cambia
   a `true`: la comprobación no tiene efecto.
3. **`new Object()`:** cada llamada sincroniza sobre un objeto recién creado que nadie
   más ve, así que no hay exclusión.

## Patrón general

Reservar → usar sin cerrojo → liberar es el mismo esquema que `obtenerOlla` en S16:
reservar la unidad con los N permisos, preparar sin permisos y después devolver.
