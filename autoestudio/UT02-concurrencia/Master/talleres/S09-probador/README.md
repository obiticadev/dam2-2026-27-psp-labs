# S09 · Probador: `tryAcquire` y capacidad

Bloque 3 · tryAcquire y N permisos · [Teoría 03](../../teoria/03-tryacquire-y-n-permisos.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

S05/S06: ¿qué representa un permiso en un semáforo de capacidad? ¿Es lo mismo que el
permiso del contador de S01? Escribe una frase para cada uno.

## Contexto

Una tienda tiene `K` cabinas; el semáforo tiene `K` permisos y cada permiso **es** una
cabina. Ningún cliente quiere quedarse parado en la puerta: si no hay cabina, se aleja,
espera un poco y vuelve a intentarlo.

## Objetivo de aprendizaje

`tryAcquire()` frente a `acquire()`: intentar sin esperar. Retener un permiso de
**capacidad** mientras se usa el recurso es correcto. En cambio, la espera entre
intentos se hace **sin** ningún permiso.

## Qué implementas — `Probador.java`

| Método | Qué hace |
|---|---|
| `intentarEntrar()` | ocupa una cabina si la hay, sin esperar |
| `salir()` | libera la cabina |
| `probarseConReintentos(int)` | recorrido completo del cliente |

## Contrato

**`ResultadoProbador intentarEntrar()`**
- `DENTRO`: ha conseguido **un** permiso, que conserva al volver.
- `OCUPADO`: no había cabina en ese instante; no conserva nada.
- **Nunca espera.**

**`void salir()`**
- Devuelve **un** permiso. Precondición: quien llama obtuvo `DENTRO`. No lo comprueba.

**`boolean probarseConReintentos(int maxIntentos)`**
- Hace como máximo `maxIntentos` intentos.
- Al conseguir cabina: `Pausa.dormir(DURACION_PRUEBA_MS)` **dentro**, sale y devuelve `true`.
- Tras un intento fallido, si quedan intentos: `Pausa.dormir(ESPERA_REINTENTO_MS)`
  **sin permisos**. Tras el último intento fallido no se pausa: devuelve `false`.
- No hay alternativa ni cierre.
- Estado final: el cliente no conserva ningún permiso.

## Restricciones

- **Recorrido de examen:** bucle con condición de salida (`while (!probado && …)`),
  sin `break` ni `while(true)`, un único `return`. Las pausas, con `Pausa.dormir(ms)`.
- **Java general:** `tryAcquire(tiempo, unidad)` espera con tiempo límite; aquí no
  se usa, porque el contrato pide reintentos explícitos.

## Criterios de aceptación

- Con todas las cabinas ocupadas, `intentarEntrar` responde `OCUPADO` sin bloquearse.
- Con la única cabina ocupada por la prueba: el cliente pausa sin cabina y, cuando la
  prueba la suelta, entra. La pausa de 500 ms es la única que retiene cabina.
- 3 intentos fallidos → exactamente 3 `tryAcquire` y 2 pausas.
- 10 clientes con 3 cabinas: todos se prueban; los permisos cuadran.

## Predicción

Si `probarseConReintentos` usara `acquire()` en vez de `tryAcquire()`, ¿qué cambiaría
para el cliente? ¿Y en la prueba «agota los intentos»?

## Comprobar

Tarea **PSP: comprobar una sesión → S09**.

## Variante sin copiar

Un **probador familiar** ocupa 2 cabinas a la vez: `intentarEntrarFamilia()`. Decide
cuántos permisos pide, cuántos devuelve y qué ocurre si solo hay una libre.
