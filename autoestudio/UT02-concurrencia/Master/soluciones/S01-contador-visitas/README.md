# Solución razonada S01 · Contador de visitas

```java
public void registrarVisita() {
    semaforo.acquireUninterruptibly();
    visitas++;
    semaforo.release();
}

public int leerVisitas() {
    int valor;
    semaforo.acquireUninterruptibly();
    valor = visitas;
    semaforo.release();
    return valor;
}
```

## Por qué funciona

`visitas++` son tres pasos: leer, sumar y escribir. Sin exclusión, dos hilos leen el
mismo valor y una suma se pierde. Con un único permiso, solo un hilo a la vez está
entre `acquire` y `release`.

La lectura también adquiere el permiso: así lee un valor completo y, además, el
semáforo garantiza la **visibilidad**. Lo que un hilo escribió antes de `release`
lo ve el siguiente que hace `acquire`.

## ¿Y el `finally`?

Aquí el código entre `acquire` y `release` no puede lanzar excepciones ni salir por
otro camino, así que se ha escrito el estilo de clase: adquirir, operar, liberar.

El criterio **no** es «lectura sin `finally`, escritura con `finally`». La pregunta
es: *¿puede salir el flujo entre la adquisición y la liberación sin pasar por el
`release`?* Si hay un `return` intermedio, una llamada que puede lanzar o un bucle
con salidas, usa `try { … } finally { release }`.

## Errores típicos que detectan las pruebas

- Modificar sin adquirir → «terminó mientras otro hilo tenía el único permiso».
- Olvidar el `release` en la lectura → «quedan 0 de 1 permisos».

## Variante

`registrarVarias(n)` con un único acquire/release suma `n` de forma indivisible: un
lector nunca ve un valor intermedio. Llamar `n` veces a `registrarVisita` deja
huecos entre llamadas en los que otro hilo puede leer o escribir.
