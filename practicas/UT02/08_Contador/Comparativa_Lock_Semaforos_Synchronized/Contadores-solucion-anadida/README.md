# Contadores — Lock, Semaphore y synchronized

**Elaboración añadida**, no solución del profesor. JDK 17+, sin dependencias.
[Índice UT02](../../../README.md) · [Tu proyecto intacto](../../Lock/Ejercicio_2_Hilos_Ejemplo/)

## Enunciado y entrada

Ocho hilos incrementan un contador 10 000 veces cada uno. Resolver el mismo
problema con `ReentrantLock`, `Semaphore(1)` y `synchronized`. Sin entrada externa.

## Solución y explicación

[`Contadores.java`](Contadores.java) reúne tres recursos independientes. Para
cada caso se crean todos los hilos, se arrancan todos y después se unen todos.
`join()` no serializa los incrementos: solo retrasa la lectura final.

1. El estado compartido vive junto a su cierre.
2. La operación completa `numero++` queda protegida.
3. Con `Lock` y semáforo, la liberación se garantiza con `finally`.
4. En el semáforo no se entra en `finally` si `acquire()` falla por interrupción.

## Ejecución y resultado esperado

Desde esta carpeta:

```bash
javac -encoding UTF-8 --release 17 Contadores.java
java Contadores
```

```text
Lock: 80000
Semaphore: 80000
synchronized: 80000
```

## Comparación, errores y variante

Tu ejemplo crea pares de hilos sin límite. Aquí el conjunto es finito y el
resultado verificable. Un cierre por hilo **no** protege el recurso común.
`Semaphore(2)` permitiría dos incrementos concurrentes y ya no sería exclusión.
Una variante útil es usar cuatro sumadores y cuatro restadores, manteniendo
la misma protección para ambos caminos: el resultado esperado sería cero.
