# ZampaBombones — Lotes y cierre natural

**Solución añadida**, no oficial; JDK 17+.
[Enunciado y variantes históricas](../../Enunciado.md)

## Objetivo y entrada

Dos chefs producen entre 0 y 99 bombones; capacidad 12 y cuatro sabores.
Argumento opcional: semilla (por defecto 27). Identificadores del primer chef
100–198 y del segundo 200–298, sin colisiones.

Implementa el objetivo de finalización de la **V2 mediante cierre natural**,
sin demonios ni `interrupt()`. Es una alternativa razonada a las sugerencias de
la hoja histórica, no una implementación de V1 infinita ni de V3 interrumpida.

## Solución y pasos

[`Bomboneria.java`](Bomboneria.java):

1. Los chefs comparten la fase de llenado; cada operación tiene el monitor.
2. Al llegar a 12, `lista = true`: los chefs esperan a que Zampa vacíe el lote.
3. Cuando acaba un chef, marca también listo cualquier lote parcial para que
   no quede sin consumir; el otro chef espera hasta que el consumidor lo vacíe.
4. Zampa retira el lote dentro del monitor y abre otra fase de llenado.
5. Cuando no quedan chefs ni bombones, termina y main puede recoger los hilos.

## Ejecución y resultado

```bash
javac -encoding UTF-8 --release 17 Bomboneria.java
java Bomboneria 27
```

Las trazas identifican quién mete o saca cada bombón. Capacidad máxima 12;
producidos = comidos; bombonera vacía al acabar. El resumen final expone el
contador como **instrumentación de prueba**, no como cambio del personaje del
enunciado, cuya cuenta se describe como secreta.

## Errores y variante

Esperar siempre a 12 impide consumir el último lote parcial. Usar un demonio
sin esperar al vaciado puede cortar el programa antes de consumirlo.
Variante: semilla que produzca cero bombones en un chef; sigue siendo necesario
registrar su finalización. La semilla 18 prueba un chef con cero bombones y otro
con cuatro: también debe vaciarse ese lote parcial.
