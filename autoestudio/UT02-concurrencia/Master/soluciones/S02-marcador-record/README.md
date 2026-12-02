# Solución razonada S02 · Marcador

```java
public int leerRecord() {
    int valor;
    semaforo.acquireUninterruptibly();
    valor = record;
    semaforo.release();
    return valor;
}

public ResultadoPropuesta proponerRecord(int puntos) {
    ResultadoPropuesta resultado;
    semaforo.acquireUninterruptibly();
    if (puntos > record) {
        record = puntos;
        resultado = ResultadoPropuesta.NUEVO_RECORD;
    } else {
        resultado = ResultadoPropuesta.NO_SUPERA;
    }
    semaforo.release();
    return resultado;
}
```

## Razonamiento

Comparar y asignar es un *comprobar-y-actuar*. Si se suelta el permiso entre medias,
A(7) puede comprobar contra 0 y B(10) asignar 10 antes de que A asigne 7: el récord
**retrocede**. La prueba fuerza exactamente esa secuencia.

## Relación con `Tiempo.agregarPuntuacion()` (30Nov)

Allí el semáforo tiene 10 permisos: se lee con 1 y se amplía con `tryAcquire(9)` solo
si se supera el récord. Si el intento falla, se repite el `do/while`. El `finally`
devuelve el permiso inicial en todos los recorridos y la rama de éxito devuelve los 9.
Lo retomas en S27 con el protocolo de N permisos.

## Variante

El nombre y la puntuación se asignan dentro del mismo acquire, y el lector devuelve
los dos datos leídos dentro de la misma adquisición (p. ej. un `String` "nombre:puntos").
