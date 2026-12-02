# Pistas S21

<details><summary>Pista 1 · pregunta guía</summary>

¿Qué condición impide avanzar en cada método? ¿Qué cambio de estado puede interesar a
los hilos que esperan en el otro método?
</details>

<details><summary>Pista 2 · decisiones</summary>

Esperar mientras la condición impida avanzar → actuar → avisar a todos. En `sacar`,
guarda el plato en una variable local y haz un único `return` al final.
</details>

<details><summary>Pista 3 · fragmento</summary>

```java
while (/* no puedo avanzar */) {
    wait();
}
// actuar
notifyAll();
```
</details>
