# Pistas S14

<details><summary>Pista 1 · pregunta guía</summary>

Al terminar la parte de permisos de una vuelta, ¿qué dos datos necesitas para decidir
qué hacer? (¿Lo conseguí? ¿Quedaban?)
</details>

<details><summary>Pista 2 · decisiones</summary>

Dentro del `else` del cierre: dos variables locales (`conseguida`, `quedanBicis`).
Bloque de permisos con un único `release()` del permiso de lectura al final. Después,
**ya sin permisos**:

| conseguida | quedanBicis | acción |
|---|---|---|
| sí | — | BICI |
| no | sí | pausa (reintento) |
| no | no | prestar patinete: PATINETE o pausa |
</details>

<details><summary>Pista 3 · fragmento</summary>

```java
semaforoBicis.acquireUninterruptibly();
quedanBicis = bicis > 0;
if (quedanBicis) {
    if (semaforoBicis.tryAcquire(permisos - 1)) {
        // ...
    }
}
semaforoBicis.release();
```
</details>
