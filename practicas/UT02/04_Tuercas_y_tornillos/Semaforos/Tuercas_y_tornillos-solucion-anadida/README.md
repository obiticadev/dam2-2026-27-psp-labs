# Tuercas y tornillos — Reserva con Semaphore

**Solución añadida del ejercicio extra**, no oficial. JDK 17+.
[Enunciado completo](../../Enunciado.md)

## Entrada, objetivo y supuestos

Cinco tornilleros, caja de 25 blísteres y 100 piezas por blíster; sin entrada.
El enunciado no fija precios, tamaños ni tiempos: cada obrero usa tipo y tamaño
propios, precio de 100–200 céntimos **por blíster** y fabricación de 0–2 ms.
Si el precio se interpretase por pieza, habría que multiplicar el importe por 100.

## Solución y explicación

[`Tornilleria.java`](Tornilleria.java) distingue tres responsabilidades:

1. `Semaphore(25)` reserva sitio **antes** de fabricar. `tryAcquire()` fallido
   significa que todos los sitios ya están reservados, no que ya estén entregados.
2. Un `ReentrantLock` protege identificadores secuenciales y la inserción de
   blísteres. Los 25 permisos de capacidad no dan exclusión mutua sobre la lista.
3. `CountDownLatch(5)` hace esperar al contable hasta que terminen los cinco
   obreros; main espera al contable. Así no se contabilizan reservas sin fabricar.

No se devuelven permisos: nadie retira blísteres durante esta jornada. El orden
numérico global es de asignación, no de llegada a la caja.

## Ejecución y resultado

```bash
javac -encoding UTF-8 --release 17 Tornilleria.java
java Tornilleria
```

Cada obrero muestra su número de blísteres. Total: **25 blísteres, 2500 piezas
con identificadores únicos del 1 al 2500**. El importe puede variar según qué
obreros consigan reservas; no se exige equidad ni una distribución fija.

## Error y variante

Comprobar `availablePermits() > 0` y fabricar después no reserva sitio.
Variante: almacenar precio unitario y verificar el importe multiplicando por 100.
La V2 de parada interactiva por interrupción no está implementada: una reserva
cancelada necesitaría devolución y distinguir caja completa de jornada abortada.
