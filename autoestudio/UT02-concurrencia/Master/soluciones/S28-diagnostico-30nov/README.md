# Solución razonada S28 · Diagnóstico tipo 30Nov

## 1. Segundos frente a milisegundos

`Duration.ofSeconds(ms)` interpreta 1000 como mil **segundos**. En 30Nov,
`Thread.sleep(Duration.ofSeconds(random.nextLong(1000, 2001)))` duerme entre 16 y 33
minutos. Reparación: `Thread.sleep(ms)` / `Pausa.dormir(ms)` o `Duration.ofMillis(ms)`.

## 2. `synchronized` + `sleep`, y una bandera que nunca cambia

El método entero es `synchronized` y duerme dentro: el segundo niño queda `BLOCKED` en la
entrada y no puede ni comprobar `enUso`. Además `enUso` nunca pasa a `true`, así que la
rama de espera es inalcanzable (como `esUsada` en `Manguera`). Reparación: reservar →
fabricar fuera → liberar (patrón de S20).

## 3. `obtenerBola`: unidad perdida y espera activa

- Tras preparar, si el juego terminó, el original devuelve `JUEGO_TERMINADO` y la bola
  desaparece. El contrato reparado la **devuelve** (S16).
- Si quedaban bolas y falló `tryAcquire`, el original no hace nada: el `while` vuelve a
  empezar inmediatamente. No es un error de exclusión, pero consume CPU y empeora el
  progreso de los demás. Reparación: pausa sin permisos.

## Lo que el original hace bien

- `quedan && tryAcquire(N-1)` en ese orden: correcto.
- `finally { release(permisos) }` en la rama de éxito y `release()` en la otra: el
  balance cuadra.
- Mira el reloj al principio de cada vuelta y después de cada espera.

## Observado frente a causa

Las pruebas solo afirman lo que miden («B no hizo pausas de espera, estado BLOCKED»). La
causa que proponen es una hipótesis. Comprobarla es tu trabajo: lee el código, no te
quedes con el mensaje.
