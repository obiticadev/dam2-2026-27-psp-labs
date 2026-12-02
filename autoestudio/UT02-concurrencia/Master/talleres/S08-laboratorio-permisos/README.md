# S08 · Laboratorio: permisos que se pierden o se inventan

Bloque 2 · Varios permisos · [Teoría 02](../../teoria/02-varios-permisos.md) · Pistas: [PISTAS.md](PISTAS.md)

Sesión de **laboratorio de errores**: el código existe, compila y está mal. Tu trabajo
es diagnosticar **antes** de ejecutar las pruebas y después repararlo.

## Calentamiento (10 min)

S03 (repaso espaciado): ¿qué pasaba si `AGOTADA` no devolvía el permiso? Ejecuta
`Demo` de esta sesión y apunta cuántas lavadoras «quedan» al cerrar.

## Contexto

Una lavandería tiene K lavadoras (un permiso cada una). Nadie espera: si no hay
lavadora, el cliente se va. Un edredón necesita **dos lavadoras a la vez**.

## Objetivo de aprendizaje

Reconocer **sobreliberación** (devolver lo que no se adquirió) y **pérdida** (no devolver
todo lo adquirido), y repararlas con un único `return`.

## Qué reparas — `Lavanderia.java`

| Método | Síntoma |
|---|---|
| `lavar()` | tras muchos clientes hay **más** lavadoras que al principio |
| `lavarEdredon()` | tras muchos clientes hay **menos** |

## Contrato

**`ResultadoLavado lavar()`**
- Intenta **1** lavadora sin esperar.
- `LAVADO`: la consigue, `Pausa.dormir(LAVADO_MS)` **con** ella (está usándola) y la devuelve.
- `SIN_LAVADORA`: no la consigue y **no devuelve nada**.

**`ResultadoLavado lavarEdredon()`**
- Necesita **2 a la vez**.
- `LAVADO`: consigue las dos, lava y devuelve **las dos**.
- `SIN_LAVADORA`: si no hay dos libres, **no se queda ninguna**.

Sin cierre ni alternativa. Estado final: el semáforo vuelve a K.

## Restricciones

Un único `return` por método. Sin `try/finally`: aquí nada lanza (piensa por qué).

## Criterios de aceptación

- `lavar` sin lavadoras → `SIN_LAVADORA` sin devolver nada.
- Edredón con 2 libres → lava con 2 retenidas y las devuelve.
- Edredón con 1 libre → `SIN_LAVADORA` y sigue habiendo 1 libre.
- 8 clientes × 100 lavados: el semáforo acaba exactamente en K.

En este taller las pruebas **fallan** hasta que repares (no salen como PENDIENTE).

## Predicción

Antes de ejecutar las pruebas, escribe para cada método un recorrido concreto que
rompa el balance y cuántos permisos gana o pierde.

## Comprobar

Tarea **PSP: comprobar una sesión → S08**.

## Variante sin copiar

`lavarEdredonEsperando()`: espera hasta tener las dos. ¿`acquire(2)` o dos `acquire()`?
Justifícalo con S06.
