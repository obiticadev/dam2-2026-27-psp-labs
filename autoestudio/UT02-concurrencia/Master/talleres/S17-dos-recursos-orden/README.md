# S17 · Dos recursos: orden de adquisición

Bloque 4 · Patrón central · [Teoría 04](../../teoria/04-patron-central.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

S07: ¿por qué `subir` no podía coger el mutex antes que la plaza? Escribe la regla general.

## Contexto

Para alquilar hace falta **casco y bici**. Cada recurso tiene su propio mutex. Hay quien
obtiene y quien devuelve a la vez. Es el «dos locks a la vez, SIEMPRE en el mismo
orden» de la chuleta (Herrería: `semaforoDia` → `semaforoGuardia`).

## Objetivo de aprendizaje

- Acordar un **orden global** de adquisición y respetarlo en **todos** los métodos.
- Comprobar todas las condiciones antes de modificar nada (todo o nada).

## Qué implementas — `Alquiler.java`

| Método | Qué hace |
|---|---|
| `obtenerEquipo()` | casco + bici, o nada |
| `devolverEquipo()` | devuelve uno de cada |

## Contrato

**`ResultadoEquipo obtenerEquipo()`**
- Adquiere `mutexCascos` y después `mutexBicis` (puede esperar por cada uno).
- Si hay casco **y** bici → consume uno de cada → `EQUIPO`.
- Si falta alguno → `SIN_EQUIPO` **sin consumir nada**. No hay reintento ni alternativa.
- Libera en orden inverso.

**`void devolverEquipo()`**: mismo orden de adquisición; suma uno de cada.

**Estado final:** cascos y bicis conservados (consumidos + disponibles = iniciales).

## Restricciones

Recorrido de examen: semáforos de 1 permiso y un único `return`. No uses `tryAcquire`
para esquivar el problema: aquí el objetivo es el orden.

## Criterios de aceptación

- Casco sin bici → `SIN_EQUIPO` y el casco sigue ahí.
- **Intercalación forzada:** cuando A (obtener) tiene su primer mutex, la prueba lanza a
  B (devolver) y le da tiempo a coger un mutex. Con el mismo orden, B espera y ambos
  terminan. Con el orden cruzado, se bloquean para siempre.
- 6 clientes × 500 alquileres: las unidades se conservan.

## Predicción

Dibuja los dos hilos con el orden cruzado: ¿qué tiene cada uno y qué espera? ¿Qué
condición de Coffman se rompe al imponer un orden global?

## Comprobar

Tarea **PSP: comprobar una sesión → S17**.

## Variante sin copiar

Sin imponer orden: coger el primero con `acquire`, intentar el segundo con
`tryAcquire()` y, si falla, soltar el primero, pausar y reintentar. ¿Qué resultado nuevo
aparece? ¿Qué riesgo de S13 reaparece?
