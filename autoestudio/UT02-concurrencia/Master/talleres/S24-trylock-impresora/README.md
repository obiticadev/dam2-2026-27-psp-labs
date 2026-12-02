# S24 · `tryLock` y reintento fuera del recurso

Bloque 6 · ReentrantLock · [Teoría 06](../../teoria/06-reentrantlock.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

S09: reescribe `probarseConReintentos` de memoria. Hoy harás lo mismo con un cerrojo.

## Contexto

Una impresora compartida. Nadie hace cola: si está ocupada, el oficinista vuelve a su
mesa, espera un poco y lo intenta de nuevo.

## Objetivo de aprendizaje

`tryLock()` + `try/finally` **solo si se consiguió**. El reintento ocurre **fuera** del
cerrojo. Un `ReentrantLock` solo lo puede abrir su propietario.

## Qué implementas — `Impresora.java`

| Método | Qué hace |
|---|---|
| `intentarImprimir(int)` | un intento |
| `imprimirConReintento(int, int)` | hasta `maxIntentos` |

## Contrato

**`ResultadoImpresion intentarImprimir(int paginas)`**
- Si consigue el cerrojo sin esperar: `Pausa.dormir(IMPRESION_MS)` **con** el cerrojo
  (está usando la impresora), suma las páginas y lo libera en `finally` → `IMPRESO`.
- Si no: `OCUPADA`. **No** libera nada, porque no tiene nada.

**`boolean imprimirConReintento(int paginas, int maxIntentos)`**
- Como S09: pausa `ESPERA_MS` **sin cerrojo** entre intentos, sin pausa tras el último
  fallido. `true` si imprimió.

Sin cierre ni alternativa. Al volver, el cerrojo está libre.

## Restricciones

`tryLock()` sin tiempo; un único `return`; sin `break`.

## Criterios de aceptación

- Libre → `IMPRESO` y la impresión se hace con el cerrojo.
- Ocupada (lo tiene otro hilo) → `OCUPADA` al instante.
- Reintenta sin el cerrojo y progresa cuando se libera.
- 3 intentos fallidos → 3 `tryLock` y 2 pausas.

## Predicción

¿Qué pasa si llamas a `unlock()` cuando `tryLock()` devolvió `false`? Compáralo con
`release()` de más en un semáforo (S08): ¿cuál de los dos errores es más fácil de detectar?

## Comprobar

Tarea **PSP: comprobar una sesión → S24**.

## Variante sin copiar

Con `tryLock(200, TimeUnit.MILLISECONDS)`: ¿qué cambia en el bucle? ¿Qué excepción
comprobada aparece y qué haces con ella?
