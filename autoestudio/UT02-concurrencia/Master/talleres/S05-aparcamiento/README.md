# S05 · Aparcamiento: el semáforo como capacidad

Bloque 2 · Varios permisos · [Teoría 02](../../teoria/02-varios-permisos.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

S04: ¿por qué `inscribirSiAbierto` no podía llamar a `estaCerrado()`? Explícalo en
dos frases.

## Contexto

Un aparcamiento tiene `totalPlazas` plazas. El semáforo empieza con ese número de
permisos y **cada permiso es una plaza**. Si está lleno, el coche espera en la barrera.

## Objetivo de aprendizaje

Distinguir un permiso de **capacidad** (S05–S07) de un permiso de **exclusión** (S01–S04).
Aquí varios coches están dentro a la vez y eso es lo correcto.

## Qué implementas — `Aparcamiento.java`

| Método | Qué hace |
|---|---|
| `entrar()` | ocupa una plaza |
| `salir()` | libera una plaza |
| `plazasLibres()` | consulta informativa |

## Contrato

- **`entrar()`**: adquiere **1** permiso. Si no hay, **espera**. Sin reintento, alternativa ni cierre.
- **`salir()`**: devuelve **1** permiso. Puede llamarlo un hilo distinto del que entró:
  la plaza no pertenece a ningún hilo.
- **`plazasLibres()`**: devuelve los permisos disponibles en ese instante. Es
  informativo: no sirve para decidir «entro si hay plaza» (sería una lectura antigua).
- **Estado final:** con todos los coches fuera, el semáforo vuelve a `totalPlazas`.

## Restricciones

Semáforo de capacidad, sin contadores propios. `availablePermits()` solo en
`plazasLibres()`.

## Criterios de aceptación

- 3 plazas: entrar → 2 libres; salir → 3.
- Lleno: el siguiente coche espera hasta que sale uno.
- 10 coches × 50 visitas: nunca hay más de 3 dentro.

## Predicción

Si `salir()` lo llamara un coche que nunca entró, ¿cuántas plazas tendría el
aparcamiento? ¿El semáforo lo impide?

## Comprobar

Tarea **PSP: comprobar una sesión → S05**.

## Variante sin copiar

Una sala de estudio con `entrarGrupo(int personas)` y `salirGrupo(int personas)`. Es la
base de S06.
