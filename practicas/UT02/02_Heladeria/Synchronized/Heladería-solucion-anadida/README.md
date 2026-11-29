# Heladería — Monitor y cierre natural

**Solución añadida**, no oficial. JDK 17+, sin dependencias.
[Enunciado completo](../../Enunciado.md) · [Tu proyecto](../../Lock/Heladería/)
· [Solución aula](../../Lock/Heladería-solucion-aula/README.md)

## Objetivo, entrada y alcance

Resolver la situación inicial con cinco heladeros, diez niños, capacidad 25,
cinco sabores y precios de 45 a 300 céntimos. Cada productor fabrica entre 1 y
5 helados: rango elegido porque el enunciado no fija uno. Semilla fija para
repetir cantidades, no el orden de planificación. Esperas aleatorias 1–5 s.
`--rapido` reduce cada segundo simulado a 1 ms para las pruebas.

No implementa las variantes históricas de cuotas iguales o interrupción de main.

## Solución y pasos

[`Heladeria.java`](Heladeria.java) concentra cola y productores activos en una
misma `Nevera`. El productor espera mientras esté llena; el consumidor espera
mientras esté vacía **y todavía queden productores**. Cuando se marcha el último,
`notifyAll()` permite que los niños con cola vacía detecten el final.

La condición de salida se decide dentro del mismo monitor que la extracción:
no hay una consulta separada que pueda quedar anticuada. Cada productor ejecuta
`finProductor()` en `finally`. Las pausas se hacen fuera del monitor.

## Ejecución y resultado esperado

```bash
javac -encoding UTF-8 --release 17 Heladeria.java
java Heladeria --rapido
```

Se muestran sabor y precio de cada compra. El orden y el niño que consigue cada
helado pueden variar. El resumen debe indicar **fabricados = consumidos**, nevera
vacía y todos los hilos terminados; el programa comprueba esos balances.

## Errores y variante

`if` en vez de `while` no vuelve a comprobar la condición tras despertar.
Olvidar notificar el cierre deja niños esperando helados que nunca llegarán.
Variante: `java Heladeria --rapido --capacidad=1` reduce la capacidad a 1 para
forzar alternancias sin cambiar el protocolo de cierre. Para probar cancelación
externa hace falta otro protocolo;
esta referencia garantiza el caso de finalización natural, no cancelaciones arbitrarias.
