# Pistas S04

<details><summary>Pista 1 · pregunta guía</summary>

En el código original, cuando se ejecuta `inscritos++`, ¿qué sabes con certeza sobre `cerrado`?
</details>

<details><summary>Pista 2 · decisiones</summary>

No llames a `estaCerrado()` desde `inscribirSiAbierto()`: consulta el atributo
directamente **dentro** de la misma adquisición en la que inscribes.
</details>

<details><summary>Pista 3 · fragmento</summary>

```java
semaforo.acquireUninterruptibly();
if (!cerrado) {
    // inscribir y anotar el resultado
}
semaforo.release();
```
</details>
