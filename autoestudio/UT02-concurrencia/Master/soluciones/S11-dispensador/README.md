# Solución razonada S11 · Dispensador

```java
public ResultadoIntento meter() {
    ResultadoIntento resultado;
    semaforo.acquireUninterruptibly();              // 1: leer
    if (unidades < capacidad) {                     // ¿hay hueco?
        if (semaforo.tryAcquire(permisos - 1)) {    // pedir el resto sin esperar
            unidades++;
            resultado = ResultadoIntento.HECHO;
            semaforo.release(permisos - 1);
        } else {
            resultado = ResultadoIntento.OCUPADO;
        }
    } else {
        resultado = ResultadoIntento.LLENO;
    }
    semaforo.release();                             // el de lectura
    return resultado;
}
```

`sacar()` es igual, con `unidades > 0`, `unidades--` y `VACIO`.

## Por qué funciona

- Mientras un hilo tiene **1** permiso, ningún otro puede reunir los **N**, así que
  nadie modifica. Lo que lees sigue siendo cierto mientras conserves ese permiso.
- Con los N, nadie más tiene ninguno: la modificación es exclusiva.
- Funciona porque **todas** las escrituras siguen el protocolo. Un método que
  modificara con 1 permiso (mutante `escribe-con-un-permiso`) rompería la garantía
  para todos.

## Por qué `tryAcquire` y no `acquire(N-1)`

Dos hilos con 1 permiso cada uno esperando los N−1 restantes nunca los consiguen:
**interbloqueo**. Incluso uno solo se bloquea si un lector se queda con su permiso. El
mutante `espera-los-n-menos-1` lo muestra: la prueba lo ve detenido en `park`.

## Por qué la condición va antes y en otro `if`

`if (tryAcquire(N-1) && hayHueco)`: si el intento acierta pero no hay hueco, se
entra por el `else` **con N−1 permisos que nadie devuelve**. Tras unas llamadas, el
semáforo se queda sin permisos y todo se para. Ese es el fallo del aula que reproduce el
mutante `profesor-tryacquire-y-condicion`. Además, pedir N−1 sin necesidad bloquea a
los lectores.

## ¿`finally`?

Entre la adquisición y las liberaciones solo hay asignaciones y comparaciones, que no
pueden lanzar. Si dentro llamaras a algo que pudiera fallar, protegerías los N−1 con
su propio `try/finally` y el de lectura con otro exterior. Así cada liberación
ocurre una sola vez (lo verás en S16).

## Límite del protocolo

Si todos los hilos leen muy a menudo, siempre habrá alguien con 1 permiso y los
`tryAcquire(N-1)` fallarán una y otra vez: el escritor **no progresa**. El estrés
pasa porque los hilos alternan, pero no hay garantía. Lo verás en S12 y S13.
