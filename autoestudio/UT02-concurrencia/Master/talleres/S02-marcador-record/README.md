# S02 · Marcador de récord

Bloque 1 · Estado compartido · [Teoría 01](../../teoria/01-estado-compartido.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

Reescribe `leerVisitas()` de S01 de memoria. ¿Por qué el `return` va después del `release`?

## Contexto

En una recreativa juegan varios jugadores a la vez. Al terminar cada partida, el
jugador propone su puntuación. Si supera el récord, pasa a ser el nuevo récord.

## Objetivo de aprendizaje

Comparar y asignar como **una sola operación**. Es el mismo problema que
`agregarPuntuacion()` de tu 30Nov, aquí con un semáforo de 1 permiso.

## Qué implementas — `Marcador.java`

| Método | Qué hace |
|---|---|
| `leerRecord()` | devuelve el récord |
| `proponerRecord(int)` | lo actualiza si se supera |

## Contrato

**`int leerRecord()`**: devuelve el valor leído con el permiso. Espera si otro hilo lo tiene.

**`ResultadoPropuesta proponerRecord(int puntos)`**
- `NUEVO_RECORD` si `puntos > record` (estrictamente) y el récord pasa a ser `puntos`.
- `NO_SUPERA` si es menor o igual: no cambia nada.
- Espera por el permiso; no reintenta. Sin alternativa ni cierre.
- La comparación y la asignación ocurren sin soltar el permiso.
- Adquiere 1 y devuelve 1 en los dos recorridos.
- Estado final: el récord es el máximo de todo lo propuesto.

## Restricciones

- **Recorrido de examen:** semáforo de 1 permiso y un único `return`.
- **Java general:** `AtomicInteger.accumulateAndGet(puntos, Math::max)` lo resuelve sin
  semáforo; no es el objetivo.

## Criterios de aceptación

- 5 → `NUEVO_RECORD`; 3 → `NO_SUPERA`; 5 → `NO_SUPERA` (empate); 8 → `NUEVO_RECORD`.
- **Intercalación forzada:** A propone 7 y B propone 10 a la vez; el récord final es 10.
- 8 jugadores × 5000 propuestas: el récord final es el máximo.

## Predicción

Si comparas con el permiso, lo sueltas y lo vuelves a pedir para asignar, ¿qué
secuencia de A(7) y B(10) deja el récord en 7?

## Comprobar

Tarea **PSP: comprobar una sesión → S02**.

## Variante sin copiar

Guarda también el nombre del poseedor del récord (`String`). ¿Puede un lector ver el
nombre nuevo con la puntuación antigua? ¿Cómo lo evitas?
