# Pistas S12

<details><summary>Pista 1 · pregunta guía</summary>

¿Qué variable controla la salida del bucle si no puedes usar `break`? ¿Cuál de las
tres ramas es la única que no la asigna?
</details>

<details><summary>Pista 2 · decisiones</summary>

`resultado = null` antes del bucle; `while (resultado == null)`. Cada rama devuelve
exactamente lo que tiene en ese momento: VACIO → 1; RETIRADA → N; ocupado → 1 y,
**después**, la pausa.
</details>

<details><summary>Pista 3 · fragmento</summary>

```java
} else {
    semaforo.release();
    Pausa.dormir(PAUSA_REINTENTO_MS);
}
```
</details>
