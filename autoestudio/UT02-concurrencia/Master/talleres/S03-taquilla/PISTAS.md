# Pistas S03

<details><summary>Pista 1 · pregunta guía</summary>

Entre que miras `entradas > 0` y haces `entradas--`, ¿puede entrar otro hilo? ¿Qué
tiene que estar pasando con el permiso durante ese intervalo?
</details>

<details><summary>Pista 2 · decisiones</summary>

Una sola adquisición. Dentro, un `if/else` que decide el resultado en una variable
local. Una sola liberación, común a los dos caminos, y un único `return`.
</details>

<details><summary>Pista 3 · fragmento</summary>

```java
ResultadoVenta resultado;
semaforo.acquireUninterruptibly();
if (/* quedan */) {
    // descontar y anotar VENDIDA
} else {
    // anotar AGOTADA
}
semaforo.release();
return resultado;
```
</details>
