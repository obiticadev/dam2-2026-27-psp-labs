# S28 · Diagnóstico: un código como el de 30Nov

Bloque 7 · Integradores · [Teoría 07](../../teoria/07-comparativa.md) · Pistas: [PISTAS.md](PISTAS.md)

Sesión de **diagnóstico**. El código reproduce la estructura de tu 30Nov
(`Pistola` → `Lanzador`, `Manguera` → `CanonNieve`, `Tiempo` → `Reloj`) en otro dominio.
Compila y «parece funcionar», pero tiene tres problemas reales.

## Calentamiento (10 min)

Antes de abrir el código, escribe en papel el contrato completo que debería tener
`obtenerBola()`: resultados, cuándo reintenta, cuándo usa el cañón, qué pasa al terminar
durante la preparación y qué ocurre con la bola.

## Contexto

Guerra de bolas de nieve: hay un montón de bolas preparadas (protocolo de N) y un cañón
que fabrica bolas de una en una (alternativa). El juego termina a una hora.

## Objetivo de aprendizaje

Leer código ajeno con criterio. Separar el **fallo observado** de la **causa** y reparar
sin reescribir lo que está bien.

## Qué reparas

| # | Método | Síntoma |
|---|---|---|
| 1 | `Lanzador.dormir(long)` | la demo «se cuelga» |
| 2 | `CanonNieve.fabricarBola()` | con dos niños sin bolas, el segundo no hace pausas de espera: se queda bloqueado |
| 3 | `Lanzador.obtenerBola()` | al acabar el juego faltan bolas; con bolas ocupadas, el bucle gira sin pausa |

## Contrato reparado

- **`dormir(long ms)`**: duerme `ms` **milisegundos**.
- **`fabricarBola()`**: en cada vuelta, si el juego terminó → `false`.
  - Si el cañón está libre: reservarlo (`enUso = true`) con el monitor, fabricar
    (`FABRICAR_MS`) **sin el monitor** y liberarlo con el monitor → `true`.
  - Si está en uso: pausa `ESPERA_MS` sin el monitor y otra vuelta.
- **`obtenerBola()`**:
  - Como el original en todo lo demás.
  - Si tras `PREPARAR_MS` el juego terminó, la bola **vuelve al montón**
    (`devolverBola()`, ya escrito) y el resultado es `JUEGO_TERMINADO`.
  - Si quedaban bolas pero no consiguió los N, pausa `REINTENTO_MS` sin permisos.

## Restricciones

Repara solo lo necesario. Mantén el estilo: un `return` y salida natural de los bucles.

## Criterios de aceptación

- `dormir(1500)` pide 1500 ms.
- Al fabricar no se tiene el monitor; mientras A fabrica, B hace pausas de espera.
- Terminar durante la preparación conserva las bolas.
- Con bolas ocupadas hay al menos una pausa antes de reintentar.

En este taller las pruebas **fallan** hasta que repares.

## Predicción

Para cada síntoma, escribe **dos** causas posibles y qué prueba distinguiría entre
ellas. Después mira la salida del verificador: ¿qué te dice el «Observado» y qué
el «Causa posible»?

## Comprobar

Tarea **PSP: comprobar una sesión → S28**.

## Variante sin copiar

Aplica el mismo diagnóstico a tu 30Nov **en papel**, sin modificar sus archivos. Anota
cada fallo con su línea y la reparación que propondrías.
