# Solución razonada S08 · Laboratorio de permisos

```java
public ResultadoLavado lavar() {
    ResultadoLavado resultado;
    if (lavadoras.tryAcquire()) {
        Pausa.dormir(LAVADO_MS);
        lavadoras.release();
        resultado = ResultadoLavado.LAVADO;
    } else {
        resultado = ResultadoLavado.SIN_LAVADORA;
    }
    return resultado;
}

public ResultadoLavado lavarEdredon() {
    ResultadoLavado resultado;
    if (lavadoras.tryAcquire(2)) {
        Pausa.dormir(LAVADO_MS);
        lavadoras.release(2);
        resultado = ResultadoLavado.LAVADO;
    } else {
        resultado = ResultadoLavado.SIN_LAVADORA;
    }
    return resultado;
}
```

## Diagnóstico

1. **`lavar` original:** el `release()` final está **fuera** del `if`, así que se ejecuta
   también cuando `tryAcquire()` falló. El semáforo no lo impide: aparecen lavadoras que
   no existen. La prueba lo atribuye a «liberar sin adquirir» porque el semáforo
   vigilado cuenta lo que cada hilo tiene.
2. **Edredón original:** dos `tryAcquire()` sueltos. Si el segundo falla, el primero
   nunca se devuelve. Si los dos aciertan, solo se devuelve uno. `tryAcquire(2)` es
   todo o nada: no deja permisos a medias.

Regla: **cada `release` vive en la rama de su `acquire` y devuelve la misma cantidad.**

## ¿Dormir con permiso?

Sí: aquí el permiso **es** la lavadora y lavar es usarla. Es capacidad, no exclusión (S05).
