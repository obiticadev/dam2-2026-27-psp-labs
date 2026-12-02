# Solución razonada S22 · Terminación

```java
public synchronized Pieza sacar() throws InterruptedException {
    Pieza resultado;
    while (piezas.isEmpty() && productoresVivos > 0 && !parada) {
        wait();
    }
    if (parada || piezas.isEmpty()) {
        resultado = FIN;
    } else {
        resultado = piezas.pollFirst();
    }
    return resultado;
}

public synchronized void productorTermina() {
    productoresVivos--;
    notifyAll();
}

public synchronized void pararEmergencia() {
    parada = true;
    notifyAll();
}
```

## Razonamiento

- **Cada condición de salida tiene su aviso.** Llega pieza → `meter` avisa. Ya no habrá
  piezas → `productorTermina` avisa. Parada → `pararEmergencia` avisa. Si falta un aviso,
  los dormidos no se enteran (mutante `termina-sin-avisar`).
- **`while`:** con 2 productores, el primer `productorTermina` despierta a todos, pero la
  condición sigue siendo cierta y vuelven a dormir. Con `if` saldrían devolviendo `FIN`
  antes de tiempo.
- **Sin `interrupt()`:** la terminación es «natural» porque el estado cambia y se avisa.
  Es la restricción del profesor, y es también la forma más clara de razonar.

## Comparación con semáforos

En S14 el hilo **reintentaba** y miraba el cierre en cada vuelta. Aquí duerme y debe
ser **avisado**. Olvidar el aviso no da un resultado erróneo: deja hilos dormidos para siempre.
