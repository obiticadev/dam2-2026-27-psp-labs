# Pistas S25

<details><summary>Pista 1</summary>

Calcula `primera` y `segunda` con el `id` antes de bloquear nada.
</details>

<details><summary>Pista 2</summary>

```java
primera.cerrojo.lock();
try {
    segunda.cerrojo.lock();
    try {
        // ...
    } finally { segunda.cerrojo.unlock(); }
} finally { primera.cerrojo.unlock(); }
```
</details>
