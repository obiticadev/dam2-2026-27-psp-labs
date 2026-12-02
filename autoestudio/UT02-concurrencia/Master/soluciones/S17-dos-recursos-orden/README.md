# Solución razonada S17 · Dos recursos

```java
public ResultadoEquipo obtenerEquipo() {
    ResultadoEquipo resultado;
    mutexCascos.acquireUninterruptibly();
    mutexBicis.acquireUninterruptibly();
    if (cascos > 0 && bicis > 0) {
        cascos--;
        bicis--;
        resultado = ResultadoEquipo.EQUIPO;
    } else {
        resultado = ResultadoEquipo.SIN_EQUIPO;
    }
    mutexBicis.release();
    mutexCascos.release();
    return resultado;
}

public void devolverEquipo() {
    mutexCascos.acquireUninterruptibly();
    mutexBicis.acquireUninterruptibly();
    cascos++;
    bicis++;
    mutexBicis.release();
    mutexCascos.release();
}
```

## Razonamiento

- **Interbloqueo:** necesita que cada hilo **retenga** un recurso mientras **espera**
  otro y que la espera sea **circular**. Con un orden global (cascos < bicis) la espera
  circular es imposible: quien tiene bicis ya tenía cascos.
- El orden debe respetarse en **todos** los métodos, también en los que «solo devuelven».
  El mutante `orden-inverso-al-devolver` se bloquea con la intercalación que fuerza la prueba.
- **Todo o nada:** primero se comprueban ambas condiciones y después se modifica. El
  mutante `consume-a-medias` quita un casco aunque no haya bici: la unidad desaparece.

## Variante (`tryAcquire` del segundo)

Elimina la espera circular de otra forma: quien no consigue el segundo suelta el
primero. Aparece el resultado `OCUPADO` y el riesgo de no progresar si dos hilos se
alternan siempre (S13). Es la misma idea que `tryLock` de dos cerrojos en S25.
