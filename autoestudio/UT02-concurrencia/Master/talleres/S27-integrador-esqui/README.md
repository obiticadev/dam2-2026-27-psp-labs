# S27 · Integrador de semáforos: estación de esquí

Bloque 7 · Integradores · [Teoría 04](../../teoria/04-patron-central.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

Repasa tu 30Nov: localiza en `Tiempo.agregarPuntuacion()` el permiso de lectura, la
ampliación, el `finally` y la condición de repetición.

## Contexto

En una estación de esquí, el esquiador consigue esquís (o raquetas si no quedan),
compite y registra su puntuación. La estación cierra a una hora. Es el ejercicio de
30Nov completo, en otro dominio.

## Objetivo de aprendizaje

Integrar tres usos del protocolo de N permisos (existencias, récord y cierre) y una
alternativa con mutex. Decides tú la estructura interna.

## Qué implementas — `EstacionEsqui.java`

| Método | Qué hace |
|---|---|
| `haCerrado()` | consulta el cierre |
| `obtenerEquipo()` | esquís, raquetas o cierre |
| `registrarPuntuacion(int)` | actualiza el récord si lo supera |

`cerrar()` y `prestarRaquetas()` ya están escritos.

## Contrato

**`haCerrado()`**: 1 permiso de `semCierre`.

**`obtenerEquipo()`**: el contrato de S14 con esquís → raquetas.
- Ocupado con esquís → pausa `PAUSA_MS` y reintento, **sin raquetas**.
- Sin esquís ni raquetas → pausa hasta el cierre.
- Las unidades se consumen.

**`registrarPuntuacion(int puntos)`**
- Lee el récord con 1 permiso.
- Si `puntos <= record` → termina **sin ampliar**.
- Si lo supera: intenta los N−1 sin esperar. Si los consigue, guarda y los devuelve; si
  no, devuelve su permiso de lectura, pausa `PAUSA_MS` y repite **desde la lectura**.
- El permiso de lectura se devuelve en todos los recorridos (`finally`).
- No consulta el cierre: una puntuación obtenida se registra aunque la estación haya cerrado.

## Restricciones

Recorrido de examen completo: un único `return`, sin `break`, `continue` ni
`while(true)`, pausas sin permisos y condición antes de `tryAcquire`.

## Criterios de aceptación

- Los tres resultados; ocupado no usa raquetas.
- `registrarPuntuacion` con valores que no superan el récord: un único permiso por llamada.
- Récord con un lector dentro: pausa sin retener permisos y progresa al quedar libre.
- 8 esquiadores × 200 puntuaciones con cierre: 3 esquís, 2 raquetas y 3 cerradas;
  récord 7199 y todos los semáforos equilibrados.

## Predicción

En `agregarPuntuacion` de 30Nov, si `tryAcquire(9)` falla, el `do/while` repite
**inmediatamente**. ¿Qué cambia si añades una pausa? ¿Es un error repetir sin pausa o
solo una ineficiencia?

## Comprobar

Tarea **PSP: comprobar una sesión → S27**.

## Variante sin copiar

Añade un tercer recurso: forfaits (protocolo de N). Un esquiador necesita forfait **y**
esquís. ¿En qué orden? ¿Qué devuelves si consigue uno y no el otro? (S17.)
