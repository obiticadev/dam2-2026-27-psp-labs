# 05 · `synchronized`, `wait` y `notifyAll`

Sesiones: [S19](../talleres/S19-synchronized-metodos-bloques/README.md) · [S20](../talleres/S20-laboratorio-monitores/README.md) ·
[S21](../talleres/S21-bandeja-wait/README.md) · [S22](../talleres/S22-terminacion-monitor/README.md)

## Formas

```java
synchronized void metodo() { … }        // monitor = this
synchronized (objeto) { … }             // monitor = objeto
synchronized (Clase.class) { … }        // monitor común para datos static
```

- Dos hilos se excluyen solo si sincronizan sobre **el mismo objeto**.
- `synchronized (new Object())` no excluye nada; `this` no protege un `static`.
- El monitor se libera solo al salir del bloque, también por excepción.

## `sleep` frente a `wait`

| | `Thread.sleep(ms)` | `wait()` |
|---|---|---|
| ¿Suelta el monitor? | **No** | Sí |
| ¿Quién lo despierta? | el tiempo | `notify`/`notifyAll` (o un despertar espurio) |
| ¿Dónde se puede llamar? | en cualquier sitio | solo con el monitor de ese objeto |
| Estado del hilo | `TIMED_WAITING` | `WAITING` |

Dormir dentro de `synchronized` deja a los demás `BLOCKED` (Manguera de 30Nov, S20).

## Esperar una condición

```mermaid
sequenceDiagram
    participant C as Camarero
    participant M as Monitor (bandeja)
    participant K as Cocinero
    C->>M: entra · vacía
    C->>M: wait() (suelta el monitor)
    K->>M: entra · añade plato
    K->>M: notifyAll()
    M-->>C: despierta y recupera el monitor
    C->>M: while: ¿sigue vacía? no → saca
```

- **`while`, nunca `if`:** al despertar, la condición puede no cumplirse.
- **`notifyAll()`:** quien espera hueco y quien espera dato comparten el monitor.

## Terminación (S22)

Cada condición que puede terminar una espera necesita su `notifyAll()`: llega un dato,
termina el último productor, se pulsa la parada. Sin `interrupt()`, el fin es natural:
cambia el estado y se avisa.
