# S22 · Terminación: nadie se queda esperando

Bloque 5 · synchronized · [Teoría 05](../../teoria/05-synchronized-y-monitores.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min) · repaso espaciado de S14

Sin mirar: ¿en qué momentos consulta `obtenerBici()` el cierre? ¿Qué devuelve si no hay
transporte y nunca cierran? Hoy el «cierre» despertará a hilos **dormidos**.

## Contexto

Una cinta transportadora con varios productores y empaquetadores. Los empaquetadores
duermen si no hay piezas. Hay que garantizar que **todos terminan**: cuando ya no
vendrán más piezas o cuando se pulsa la parada de emergencia.

## Objetivo de aprendizaje

Patrón B de `synchronized` en la chuleta: contador de productores vivos + marca `FIN`.
Toda condición que pueda **terminar** una espera necesita su `notifyAll()`.

## Qué implementas — `Cinta.java`

| Método | Qué hace |
|---|---|
| `sacar()` | pieza o `FIN` |
| `productorTermina()` | un productor menos |
| `pararEmergencia()` | parada inmediata |

## Contrato

**`Pieza sacar()`**
- Espera dormido mientras: cinta vacía **y** quedan productores **y** no hay parada.
- Al despertar o si no hace falta esperar:
  - parada activada → `FIN`, aunque queden piezas;
  - cinta vacía (y sin productores) → `FIN`;
  - si no → la primera pieza.
- `FIN` se compara con `==`.

**`void productorTermina()`**: `productoresVivos--` y avisa a los que duermen.

**`void pararEmergencia()`**: activa la parada y avisa a **todos**.

**Estado final:** ningún hilo queda en `WAITING` tras el último `productorTermina()` o tras
`pararEmergencia()`.

## Restricciones

Recorrido de examen: `while` + `wait()`, `notifyAll()`, un único `return`. Sin
`interrupt()` (restricción del profesor) ni `volatile`.

## Criterios de aceptación

- Pieza → después `FIN` cuando el único productor termina.
- Vacía con un productor vivo → `WAITING` (no `FIN`).
- 3 dormidos y 2 productores: el primer `productorTermina` no los despierta del todo;
  el segundo hace que los tres reciban `FIN`.
- Parada: los tres despiertan con `FIN`; después de la parada, aunque haya piezas → `FIN`.
- Un `notifyAll()` espurio no termina la espera.

## Predicción

Si `productorTermina()` no hace `notifyAll()`, ¿quién despertaría a los empaquetadores
dormidos? ¿Bastaría con que el último `meter()` avise?

## Comprobar

Tarea **PSP: comprobar una sesión → S22**.

## Variante sin copiar

Hazlo con capacidad máxima (los productores esperan si está llena). ¿Qué debe hacer
`meter()` tras una parada de emergencia para que los productores también terminen?
