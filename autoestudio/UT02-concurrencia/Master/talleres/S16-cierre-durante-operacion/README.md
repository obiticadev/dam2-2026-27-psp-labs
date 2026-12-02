# S16 · Cierre durante la operación y `finally` en la ampliación

Bloque 4 · Patrón central · [Teoría 04](../../teoria/04-patron-central.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

S15: escribe `intentarRetirarPortatil()` sin mirar. Después piensa: si dentro hubiera una
llamada que pudiera lanzar, ¿qué permisos quedarían sin devolver?

## Contexto

Concurso de cocina con ollas compartidas. Tras retirar una olla, el concursante la
**prepara durante 1,5 s**; si mientras tanto el concurso cierra, la olla **se devuelve**.
Antes de descontar, un registro anota el suceso y **puede fallar**.

Es el tramo final de `obtenerArmaCargada()` (dormir y volver a mirar el fin), con una
decisión que en 30Nov no estaba escrita: qué pasa con la unidad.

## Objetivo de aprendizaje

- Escribir un contrato completo para el cierre en mitad de la operación.
- Proteger los N−1 y el permiso de lectura con dos `finally` anidados, liberando cada
  cosa **exactamente una vez**.

## Qué implementas — `Cocina.java`

| Método | Qué hace |
|---|---|
| `obtenerOlla()` | consigue y prepara una olla |
| `devolverOlla()` | devuelve una olla (reintentando) |

## Contrato

**`ResultadoOlla obtenerOlla()`** — en cada vuelta:
1. Si está cerrado → `CERRADA`, sin consumir nada.
2. Adquiere 1 permiso de ollas.
   - Si `ollas == 0` → `AGOTADAS`. No hay alternativa ni reintento.
   - Si hay ollas, intenta los N−1 sin esperar. Si los consigue: `registro.anotar(...)`
     y **después** `ollas--`.
   - Si `anotar` lanza: la excepción **se propaga**, `ollas` no cambia y se devuelven
     **todos** los permisos.
   - Si no consigue los N−1: pausa `PAUSA_REINTENTO_MS` **sin permisos** y otra vuelta.
3. Con la olla conseguida: `Pausa.dormir(PREPARACION_MS)` **sin permisos** (el valor ya
   está en milisegundos).
4. Tras preparar, vuelve a mirar el cierre:
   - cerrado → `devolverOlla()` y `CERRADA`: la unidad **vuelve** al almacén;
   - abierto → `OLLA`: la unidad se **consume**.

**`void devolverOlla()`**
- Leer con 1 y ampliar a N−1. Si lo consigue, `ollas++`; si no, suelta el permiso,
  pausa y reintenta.
- Siempre termina (salvo que alguien retenga permisos para siempre).
- No hay límite de capacidad.

**Estado final:** ollas + ollas consumidas = iniciales, y todos los permisos devueltos.

## Restricciones

- Un `try/finally` para el permiso de lectura y otro, **anidado**, para los N−1. Sin
  `release` duplicados.
- Un único `return` y sin `break`.

## Criterios de aceptación

- Normal: `OLLA`, una sola pausa de **1500 ms** y ningún permiso durante la pausa.
- `AGOTADAS` sin pausas. Cerrado antes: `CERRADA` sin consumir.
- Cierre durante la preparación: `CERRADA` y la olla **vuelve**.
- Registro que lanza: la excepción llega, ollas intactas y permisos completos.
- Ocupado: reintenta sin retener. `devolverOlla` también progresa cuando se libera.

## Predicción

En 30Nov, `dormir(random.nextLong(1000, 2001))` llama a `Thread.sleep(Duration.ofSeconds(ms))`.
¿Cuánto dura de verdad la pausa? ¿Y si el juego termina durante esa pausa, qué pasa
con la pistola?

## Comprobar

Tarea **PSP: comprobar una sesión → S16**.

## Variante sin copiar

Cambia el contrato: «si cierra durante la preparación, la olla se queda sucia y **no** se
devuelve, pero se anota en el registro como `PERDIDA`». ¿Qué resultado nuevo necesita el
enum? ¿Qué invariante cambia?
