# S07 · Ascensor: capacidad y exclusión, dos semáforos

Bloque 2 · Varios permisos · [Teoría 02](../../teoria/02-varios-permisos.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

S05: ¿por qué en el aparcamiento no hacía falta exclusión? ¿Qué cambia si además hay
que guardar la **lista** de quién está dentro?

## Contexto

En el ascensor caben `K` personas y se guarda una lista con sus nombres. Hay dos
semáforos con **papeles distintos**:

- `plazas` (K permisos): capacidad. Se retiene **durante todo el viaje**.
- `mutex` (1 permiso): exclusión sobre la lista. Se retiene **lo mínimo**.

## Objetivo de aprendizaje

No confundir los dos papeles y elegir un **orden de adquisición** que no deje a nadie
esperando con un recurso que otros necesitan.

## Qué implementas — `Ascensor.java`

| Método | Qué hace |
|---|---|
| `subir(String)` | ocupa plaza y se apunta |
| `bajar(String)` | se borra y deja la plaza |

## Contrato

**`void subir(String nombre)`**
- Consigue **1 plaza** (si está lleno, espera) y añade `nombre` a la lista con el `mutex`.
- **No espera nunca una plaza teniendo el `mutex`.**

**`void bajar(String nombre)`**
- Quita `nombre` de la lista con el `mutex` y devuelve la plaza.
- Bajar nunca espera por plazas, así que siempre puede terminar.

Además:
- `pasajeros.size()` ≤ capacidad en todo momento.
- **Estado final:** lista vacía y semáforos en su valor inicial.

## Restricciones

Dos semáforos. `ArrayList` normal protegida por el mutex: sin colecciones concurrentes
y sin `synchronized`.

## Criterios de aceptación

- Si la prueba tiene el mutex, `subir` no toca la lista.
- Con el ascensor lleno, quien espera para subir **no impide** que otro baje.
- 8 personas × 100 viajes con capacidad 3: nunca más de 3 y la lista acaba vacía.

## Predicción

Si `subir` cogiera primero el mutex y después la plaza, con el ascensor lleno, ¿quién
puede bajar? Dibuja los dos hilos y qué espera cada uno.

## Comprobar

Tarea **PSP: comprobar una sesión → S07**.

## Variante sin copiar

Un probador (S09) que guarda un **registro** de quién usó cada cabina. ¿Qué semáforo
retienes durante la prueba de ropa y cuál solo al anotar?
