# Pistas S27

<details><summary>Pista 1</summary>

`obtenerEquipo` es S14 (o S15 si prefieres auxiliares). `registrarPuntuacion` es S02
llevado al protocolo de N, con el bucle de S12.
</details>

<details><summary>Pista 2 · récord</summary>

```
repetir = true
while (repetir) {
    repetir = false
    acquire 1
    try {
        si supera: si tryAcquire(N-1) → guardar, release(N-1); si no → repetir = true
    } finally { release 1 }
    si repetir → pausa
}
```
</details>
