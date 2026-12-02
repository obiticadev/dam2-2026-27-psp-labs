# Solución razonada S07 · Ascensor

```java
public void subir(String nombre) {
    plazas.acquireUninterruptibly();
    mutex.acquireUninterruptibly();
    pasajeros.add(nombre);
    mutex.release();
}

public void bajar(String nombre) {
    mutex.acquireUninterruptibly();
    pasajeros.remove(nombre);
    mutex.release();
    plazas.release();
}
```

## Razonamiento

- **Dos papeles.** El permiso de `plazas` es la plaza física: se queda durante el
  viaje. El de `mutex` solo protege la lista mientras se modifica.
- **Orden.** Si `subir` cogiera el mutex y después esperara plaza con el ascensor lleno,
  ningún pasajero podría bajar, porque `bajar` necesita el mutex: **interbloqueo**
  (mutante `mutex-antes-que-plazas`). Regla: no esperes por un recurso escaso
  reteniendo uno que otros necesitan para liberarlo.
- En `bajar`, devolver la plaza después de borrarse garantiza que la lista nunca tiene
  más nombres que plazas ocupadas.

## Patrón E de la chuleta (fuera de examen)

El «productor-consumidor con huecos/items/mutex» usa esta misma idea con tres semáforos.
Tu profesor no lo usa: queda como ampliación en la teoría 08.
