# Solución razonada S18 · N frente a mutex

```java
public ResultadoOperacion meter() {
    ResultadoOperacion resultado;
    mutex.acquireUninterruptibly();
    if (unidades < capacidad) {
        unidades++;
        resultado = ResultadoOperacion.HECHO;
    } else {
        resultado = ResultadoOperacion.LLENO;
    }
    mutex.release();
    return resultado;
}
```

## Tabla de comparación

| Pregunta | Protocolo de N | Mutex |
|---|---|---|
| ¿Leen varios a la vez? | Sí, hasta N | No |
| ¿Quién reintenta? | Quien llama (rama `OCUPADO`) | Nadie: el `acquire` espera |
| ¿Puede no progresar un escritor? | Sí, si siempre hay algún lector | No, si cada hilo suelta el mutex en un tiempo finito |
| ¿Un método que modifica con 1 permiso? | Rompe la exclusión de todos | No existe esa opción |
| Permisos que cuadrar | 1 + (N−1) por recorrido | 1 |

## Cuándo conviene cada uno

- **Mutex:** pocas lecturas o lecturas cortas; contrato «espera hasta poder».
- **Protocolo de N:** muchos hilos que solo consultan (banderas día/noche, «¿granjero
  dormido?») y pocas escrituras. Es lo que pide tu profesor cuando dice «leer con 1,
  escribir con N».
- El protocolo es una **convención**: todos los métodos deben respetarla. Un mutex es
  más difícil de usar mal.

## Variante

Con un mutex sobre las bicis desaparece la rama «ocupado» y el reintento por
ocupación. El bucle sigue haciendo falta si no hay bicis ni patinetes y hay que esperar
al cierre.
