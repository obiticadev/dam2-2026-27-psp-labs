# Pistas S16

<details><summary>Pista 1 · pregunta guía</summary>

Lista los permisos que tienes justo antes de `registro.anotar(...)`. Si lanza, ¿qué
`finally` devuelve cada uno?
</details>

<details><summary>Pista 2 · estructura</summary>

```
acquire 1
try {
    si no hay → agotadas
    si no, si tryAcquire(N-1) {
        try { anotar; ollas--; conseguida } finally { release(N-1) }
    }
} finally { release(1) }
— ya sin permisos —
agotadas → AGOTADAS
conseguida → preparar; ¿cerrado? → devolver + CERRADA : OLLA
si no → pausa
```
</details>

<details><summary>Pista 3 · devolver</summary>

Es `retirarConReintento()` de S12 sin la condición de «vacío»: devolver siempre es posible.
</details>
