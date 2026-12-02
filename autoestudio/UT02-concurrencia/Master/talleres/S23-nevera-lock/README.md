# S23 · Nevera con `ReentrantLock`

Bloque 6 · ReentrantLock · [Teoría 06](../../teoria/06-reentrantlock.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

S21: ¿qué hace un hilo en `wait()` con el monitor? Escribe la respuesta y después
compárala con lo que hace `lock()` cuando el cerrojo está ocupado.

## Contexto

Heladería de clase: los heladeros meten y los niños sacan. Si no se puede, el método
**no espera**: responde y quien llama reintenta. Antes de guardar un helado, un
inspector lo revisa y puede **rechazarlo con una excepción**.

## Objetivo de aprendizaje

`lock()` + `try { … } finally { unlock(); }`. Aquí el `finally` es necesario porque
hay una llamada que **puede lanzar** entre el `lock` y el `unlock`.

## Qué implementas — `Nevera.java`

| Método | Qué hace |
|---|---|
| `meter(Helado)` | guarda si hay hueco |
| `sacar()` | saca el más antiguo si hay |

## Contrato

**`boolean meter(Helado helado)`**
- Con el cerrojo: si hay hueco, `inspector.revisar(helado)`; si no lanza, lo añade al
  final → `true`.
- Llena → `false`, sin revisar ni modificar.
- Si `revisar` lanza `IllegalStateException`: el helado **no** se guarda, la excepción
  **llega a quien llama** y el cerrojo **queda libre**.
- Espera solo para conseguir el cerrojo; nunca espera a que haya hueco.

**`Helado sacar()`**
- Con el cerrojo, quita el primero; si está vacía → `null`. No espera a que haya helados.

Al terminar cualquier recorrido, el cerrojo está abierto.

## Restricciones

- **Recorrido de examen:** `lock()` antes del `try` y `unlock()` en `finally`. Un único
  `return` al final, fuera del `try`.
- Reintentar es cosa de quien llama (mira `Demo`): con `sleep` **sin** el cerrojo.

## Criterios de aceptación

- Orden de llegada; lleno → `false`; vacío → `null`.
- El inspector lanza → la excepción se propaga, la nevera no cambia y el cerrojo queda libre.
- Si la prueba tiene el cerrojo, `meter` y `sacar` esperan.
- 4 heladeros + 4 niños × 250 → 1000 comidos y nevera vacía.

## Predicción

Sin `finally`, el inspector lanza en el hilo A. ¿Quién puede abrir después ese cerrojo?
¿Qué le pasa al siguiente heladero?

## Comprobar

Tarea **PSP: comprobar una sesión → S23**.

## Variante sin copiar

Una **taquilla de guardarropa** con `dejar(Prenda)` → número de ticket o `-1` si está
llena, y `recoger(int ticket)` que puede lanzar `IllegalArgumentException` si el
ticket no existe. ¿Dónde va el `finally`?
