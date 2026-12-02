# Solución razonada S21 · Bandeja

```java
public synchronized void meter(String plato) throws InterruptedException {
    while (platos.size() >= capacidad) {
        wait();
    }
    platos.addLast(plato);
    notifyAll();
}

public synchronized String sacar() throws InterruptedException {
    String plato;
    while (platos.isEmpty()) {
        wait();
    }
    plato = platos.pollFirst();
    notifyAll();
    return plato;
}
```

## Razonamiento

- `wait()` **suelta el monitor** y duerme; al despertar lo vuelve a adquirir antes de
  continuar. `sleep()` duerme **conservando** el monitor: nadie podría meter ni sacar.
- **`while`, nunca `if`:** entre el aviso y el momento en que el hilo recupera el monitor,
  otro hilo puede haber cambiado el estado. Además, `notifyAll()` despierta a todos,
  también a los que esperan la condición contraria. El mutante `if-en-vez-de-while`
  devuelve `null` ante un aviso sin platos.
- **`notifyAll()` y no `notify()`:** cocineros y camareros esperan en el **mismo**
  monitor con condiciones distintas. `notify()` podría despertar a otro camarero en vez
  de al cocinero que necesita hueco, y quedarse todos dormidos.
- El mutante `sacar-sin-avisar` deja al cocinero dormido para siempre aunque haya hueco.

## Comparación

Con semáforos (S11) el hilo **reintenta** y la decisión de esperar es de quien llama.
Con un monitor, el método **espera dentro**. Cuál usar depende del contrato: «si no
puedes, vuelve» frente a «quédate hasta poder».
