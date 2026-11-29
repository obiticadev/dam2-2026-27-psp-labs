# Sopa de letras — V2 sin interrupciones

**Solución añadida del ejercicio extra**, no oficial. JDK 17+.
[Enunciado](../../Enunciado.md)

## Objetivo y entrada

Dos generadores ponen letras a–z en un recurso de dos posiciones. El buscador
descarta cada pareja distinta de `az`; cuando aparece, avisa y todos terminan.
Semilla opcional (por defecto 27). No fuerza letras ni cambia la combinación.

## Solución y explicación

[`Sopa.java`](Sopa.java) mantiene letras y estado `fin` en un mismo monitor.
Los generadores esperan si hay dos letras; el buscador espera si hay menos de
dos. Al descartar vacía y notifica; al acertar marca `fin` y notifica **sin
vaciar**, para conservar el resultado y liberar a ambos generadores.

Cada `while` de espera contempla `fin`: despertar no obliga a seguir generando.
Los generadores podrían aportar cantidades diferentes; el enunciado no exige
alternancia ni equidad. La semilla compartida se usa dentro del monitor.

## Ejecución y resultado

```bash
javac -encoding UTF-8 --release 17 Sopa.java
java Sopa 27
```

Resultado: `Encontrado az`, número de parejas examinadas y tres hilos terminados
sin `interrupt()`. Hay una salvaguarda de un millón de intentos que falla con
mensaje si no aparece `az`: un proceso aleatorio no garantiza un tiempo máximo.
No se presenta una salida de prueba como garantía de cualquier ejecución.

## Errores y variante

No notificar tras acertar deja productores dormidos con buffer lleno.
No leer el estado de cierre bajo el mismo monitor introduce una carrera.
Variante: buscar `za`, conservando el protocolo. La V1 con interrupciones no
está implementada; el enunciado íntegro permanece disponible.
