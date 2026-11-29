# Pizzería — Referencia añadida con cierre natural

No es una solución del profesor. Parte del [enunciado real del aula](../../Enunciado.md),
imagen de la actividad 222948, consultada el 2026-11-28. [Tu proyecto](../../Sin_sincronizar/Pizzeria/)
se conserva intacto. Requiere JDK 17+, sin dependencias.

## Modelo y supuestos explícitos

- El repartidor carga 500 ingredientes aleatorios antes de arrancar trabajadores.
- Cinco pizzeros retiran **de uno en uno**, reúnen hasta cinco y publican en su
  mostrador. Si la retirada termina, publican también su última pizza parcial.
- Diez clientes consumen mientras puedan llegar pizzas; se interpreta «siempre
  que sea posible» como consumo repetido hasta que todos los pizzeros terminen
  y los cinco mostradores queden vacíos. El texto no fija una cuota por cliente.
- Los mostradores no tienen límite fijado en el enunciado; no se inventa uno.
- Al cumplirse 30 s, el repartidor retira el resto y cierra el refrigerador en
  una operación sincronizada. Lo ya recogido por los pizzeros puede terminar
  de convertirse en pizza: no se devuelve al frigorífico ni desaparece.
- La pausa de 100 ms por ingrediente es añadida para hacer visible la simulación;
  el enunciado no exige tiempos de amasado, horno, precios ni sabores de pizza.
  La ampliación del horno de tu README queda separada, no se presenta como base.

## Solución y secuencia

[`Pizzeria.java`](Pizzeria.java) usa un monitor para el refrigerador y otro para
los cinco mostradores agrupados. La condición de cierre y el contenido se
consultan bajo el mismo monitor; nunca se devuelve la colección mutable.
Los clientes esperan con `while` + `wait()` cuando no hay pizzas, pero quedan
pizzeros activos. El último productor notifica el cierre. No hay `interrupt()`,
`volatile`, hilos demonio ni espera activa.

## Ejecución y entrada

```bash
javac -encoding UTF-8 --release 17 Pizzeria.java
java Pizzeria
```

Sin argumentos: 500 ingredientes, retirada a 30 000 ms, pausa de 100 ms.
Para contrastar rápidamente la misma lógica:

```bash
java Pizzeria 500 30 1
java Pizzeria 3 30 1
java Pizzeria 0 1 0
```

Los argumentos modifican cantidad inicial, momento de cierre y pausa solo en
variantes de prueba; **no** son los valores literales del ejercicio base.

## Resultado esperado y errores

`ingredientes iniciales = ingredientes usados en pizzas + ingredientes del camión`.
Todas las pizzas tienen entre 1 y 5 ingredientes y todas las fabricadas se
consumen antes de finalizar. La retirada no garantiza un número concreto de
pizzas: depende del tiempo de cierre y la planificación. No se exige reparto
equitativo entre clientes.

Retirar cinco ingredientes de golpe incumpliría el enunciado. Terminar el cliente
al ver momentáneamente vacío el mostrador podría anticiparse a más producción.
Comprobar `cerrado` fuera del monitor podría permitir recoger después de la
retirada del repartidor. La referencia prueba cierre natural; no cancelación
externa arbitraria de los trabajadores.
