# S26 · Consolidación: el mismo contrato con `Lock` y con monitor

Bloque 6 · ReentrantLock · [Teoría 07](../../teoria/07-comparativa.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min) · repaso espaciado de S16

Sin mirar: dibuja los dos `finally` anidados de `obtenerOlla()` y qué libera cada uno.

## Contexto

La taquilla de S03 con cierre. La implementas dos veces: con `ReentrantLock` y con
`synchronized`. La misma batería de pruebas comprueba las dos versiones.

## Objetivo de aprendizaje

Separar el **contrato** del **mecanismo**. La lógica de decisión es idéntica; cambia
cómo se obtiene y se libera la exclusión.

## Qué implementas

| Método | Archivo |
|---|---|
| `vender()` | `TaquillaLock.java` |
| `vender()` | `TaquillaMonitor.java` |

## Contrato (las dos versiones)

- Con exclusión (espera si otro la tiene), en este orden:
  1. cerrada → `CERRADA` (prioridad sobre todo);
  2. quedan entradas → descuenta 1 → `VENDIDA`;
  3. si no → `AGOTADA`.
- Sin reintentos ni alternativa. Al volver, la exclusión está libre.

## Restricciones

- Lock: `lock()` antes del `try` y `unlock()` en `finally`.
- Monitor: `synchronized` (método o bloque sobre `this`).
- Las dos con un único `return`.

## Criterios de aceptación

- Las tres salidas en cada versión, con `CERRADA` por encima de `AGOTADA`.
- Cada versión espera si otro hilo tiene su cerrojo o monitor.
- 8 vendedoras × 50 con 100 entradas: exactamente 100 vendidas.

## Tabla para completar (PROGRESO.md o papel)

| | Semáforo de N (S14) | `ReentrantLock` | `synchronized` |
|---|---|---|---|
| Lecturas concurrentes | | | |
| Intento sin esperar | | | |
| Espera dormida a una condición | | | |
| Liberación ante excepción | | | |
| Quién puede liberar | | | |
| Error típico | | | |

## Predicción

¿Qué versión seguiría funcionando si añadieras dentro una llamada que lanzara una
excepción y no tocaras nada más?

## Comprobar

Tarea **PSP: comprobar una sesión → S26**.

## Variante sin copiar

Implementa la tercera versión con el protocolo de N permisos y un `OCUPADO` explícito.
¿Qué decisiones nuevas aparecen?
