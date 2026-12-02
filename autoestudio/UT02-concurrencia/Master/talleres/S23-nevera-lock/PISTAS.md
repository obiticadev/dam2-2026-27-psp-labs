# Pistas S23

<details><summary>Pista 1 · pregunta guía</summary>

¿Qué líneas pueden lanzar una excepción entre `lock()` y `unlock()`? ¿Qué construcción
garantiza que `unlock()` se ejecute igualmente?
</details>

<details><summary>Pista 2 · decisiones</summary>

Declara el resultado antes del `lock`, asígnalo dentro del `try` y devuélvelo después
del `finally`. Revisa el helado **antes** de añadirlo.
</details>

<details><summary>Pista 3 · fragmento</summary>

```java
cerrojo.lock();
try {
    // ...
} finally {
    cerrojo.unlock();
}
return resultado;
```
</details>
