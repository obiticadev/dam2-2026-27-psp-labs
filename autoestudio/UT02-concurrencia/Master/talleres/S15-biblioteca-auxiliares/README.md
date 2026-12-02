# S15 · Biblioteca: el mismo contrato, tus auxiliares

Bloque 4 · Patrón central · [Teoría 04](../../teoria/04-patron-central.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

Sin mirar S14, escribe en papel la tabla «conseguida / quedaban → acción».

## Contexto

Una biblioteca presta portátiles. Si no quedan, presta una tablet. Cierra a una hora.
Ahora **tú** escribes también los auxiliares y decides cómo repartir la lógica.

## Objetivo de aprendizaje

Descomponer el patrón central en métodos pequeños sin perder el contrato. En
particular, un auxiliar que devuelve **tres** resultados (`RETIRADO/OCUPADO/AGOTADO`)
hace explícita la distinción entre ocupado y vacío.

## Qué implementas — `Biblioteca.java`

| Método | Qué hace |
|---|---|
| `haCerrado()` | lectura con 1 permiso de cierre |
| `intentarRetirarPortatil()` | un intento con el protocolo de N |
| `prestarTablet()` | alternativa con su mutex |
| `obtenerPortatil()` | recorrido completo |

`cerrar()` ya está escrito.

## Contrato

- **`haCerrado()`**: 1 permiso de `semaforoCierre`. Varios hilos pueden consultarlo a la vez.
- **`intentarRetirarPortatil()`**: igual que `sacar()` de S11.
  - `AGOTADO`: no quedaban portátiles; no pide los N−1.
  - `RETIRADO`: se ha retirado uno con los N.
  - `OCUPADO`: había portátiles, pero el intento de ampliar falló.
  - Nunca espera los N−1 y devuelve todo lo adquirido.
- **`prestarTablet()`**: con el mutex, `true` y `tablets--` si queda alguna; si no, `false`.
- **`obtenerPortatil()`**: en cada vuelta, primero el cierre (`CERRADA`).
  - `RETIRADO` → `PORTATIL`.
  - `AGOTADO` → intenta tablet: si la consigue, `TABLET`; si no, pausa y otra vuelta.
  - `OCUPADO` → pausa `PAUSA_MS` y otra vuelta, **sin tocar las tablets**.
  - El préstamo **consume** la unidad (no se devuelve) y nadie duerme con permisos.

## Restricciones

Recorrido de examen: un único `return` por método, sin `break`/`while(true)`, la
condición antes de `tryAcquire`. No llames a `prestarTablet()` con permisos de portátiles.

## Criterios de aceptación

Primero se prueba cada auxiliar por separado y después el recorrido completo:
- Las tres salidas.
- Con un portátil ocupado no se usa la tablet.
- Sin nada, espera al cierre.
- 8 estudiantes con 3 portátiles y 2 tablets: 3 + 2 + 3 cerradas.

## Predicción

¿Qué ganas al devolver `IntentoPortatil` en lugar de `boolean`? Escribe la versión con
`boolean` y señala dónde se pierde información.

## Comprobar

Tarea **PSP: comprobar una sesión → S15**.

## Variante sin copiar

Añade `devolverPortatil()` con el protocolo de N y reintento: siempre debe acabar
devolviendo la unidad. ¿Qué resultados necesita? (Lo usarás en S16.)
