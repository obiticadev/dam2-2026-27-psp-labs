# Pistas S01 (ábrelas de una en una)

<details><summary>Pista 1 · pregunta guía</summary>

¿Qué instrucción debe ocurrir antes de tocar `visitas` y cuál justo después? ¿Cuántos
permisos tiene el semáforo y cuántos necesitas?
</details>

<details><summary>Pista 2 · decisiones</summary>

Escritura: conseguir permiso → modificar → devolver permiso.
Lectura: igual, pero guarda el valor en una variable local y devuelve esa variable
**después** de liberar (un único `return` al final).
</details>

<details><summary>Pista 3 · fragmento</summary>

```java
semaforo.acquireUninterruptibly();
// operación sobre visitas
semaforo.release();
```
</details>
