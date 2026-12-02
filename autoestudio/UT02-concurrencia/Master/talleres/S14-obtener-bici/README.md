# S14 · `obtenerBici()`: el patrón central

Bloque 4 · Patrón central · [Teoría 04](../../teoria/04-patron-central.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

Reescribe el bucle de `retirarConReintento()` de S12. Señala en qué rama se reintenta
y en cuál se termina.

## Contexto

Una estación de bicis compartida cierra a una hora. Si quedan bicis, el usuario se
lleva una. Si **no queda ninguna**, va al puesto de patinetes. Es la misma estructura
que `obtenerArmaCargada()`: pistola → bici, globo → patinete, fin del juego → cierre.

## Objetivo de aprendizaje

Combinar cierre, lectura con 1 permiso, ampliación a N, reintento y alternativa,
devolviendo un enum. La distinción clave:

- «**Quedan bicis**, pero no consigo acceso exclusivo» → **reintentar**.
- «**No quedan bicis**» → **alternativa**.

## Qué implementas — `Estacion.java`

| Método | Qué hace |
|---|---|
| `obtenerBici()` | consigue transporte o informa del cierre |

Ya escritos (léelos antes): `Cierre.estaCerrado()`, `Cierre.cerrar()`, `Patinetes.prestar()`.

## Contrato

**`ResultadoPrestamo obtenerBici()`**

En cada vuelta, en este orden:
1. Si `cierre.estaCerrado()` → `CERRADO`. No consume nada.
2. Adquiere 1 permiso de bicis y lee si quedan.
3. Si quedan, intenta los N−1 restantes **sin esperar**. Si los consigue: `bicis--` →
   `BICI`. En todos los casos devuelve **todos** los permisos de bicis antes de lo siguiente.
4. Si quedaban bicis pero el intento falló → `Pausa.dormir(PAUSA_REINTENTO_MS)` sin
   permisos y otra vuelta. **No usa la alternativa.**
5. Si **no quedaban** → `patinetes.prestar()`: `true` → `PATINETE`; `false` → pausa y
   otra vuelta.

Además:
- **Cierre:** se consulta al empezar cada vuelta. Si cierra después de conseguir la
  bici, el resultado sigue siendo `BICI` (en S16 cambiará ese contrato).
- **Recursos:** una bici o un patinete se **consumen** (no se devuelven en esta sesión).
  Los permisos se devuelven siempre.
- **Estado final:** como mucho una unidad consumida y ningún permiso retenido.

## Restricciones

- **Recorrido de examen:** un `while (resultado == null)`, un único `return`, sin
  `break` ni `while(true)`. No duermas con permisos de bicis, cierre ni patinetes.
- No llames a `patinetes.prestar()` teniendo permisos de bicis: así no mezclas
  recursos (ver S17).

## Criterios de aceptación

- Con bicis → `BICI`; sin bicis → `PATINETE`; cerrado → `CERRADO` sin consumir.
- Con 1 bici y un lector externo dentro: reintenta, **no toca los patinetes** y, cuando
  el lector se va, `BICI`.
- Si cierra mientras reintenta → `CERRADO`. Sin bicis ni patinetes → espera hasta el
  cierre y devuelve `CERRADO`.
- 10 usuarios, 4 bicis, 3 patinetes y cierre: 4 `BICI`, 3 `PATINETE` y 3 `CERRADO`.

## Predicción

En `obtenerArmaCargada()`, ¿en qué variable guardas «quedaban pistolas»? ¿La usas
después de liberar el permiso? ¿Es una lectura antigua peligrosa en ese uso concreto?

## Comprobar

Tarea **PSP: comprobar una sesión → S14**.

## Variante sin copiar

Un parque de **kayaks** con alternativa **hidropedal** y un `boolean` de tormenta en
lugar de cierre. Si hay tormenta, devuelve `TORMENTA`, pero solo **antes** de conseguir
nada. Escríbelo en una hoja sin mirar este código.
