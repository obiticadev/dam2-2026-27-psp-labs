# S11 · Dispensador: leer con 1, ampliar a N

Bloque 3 · tryAcquire y N permisos · [Teoría 03](../../teoria/03-tryacquire-y-n-permisos.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

S10: ¿por qué varios hilos pueden leer a la vez con un semáforo de N permisos y por qué
un escritor con `acquire(N)` excluye a todos? Dibuja los permisos en una línea.

## Contexto

Un dispensador de cápsulas lo usan N hilos (reponedores y clientes). Mirar si hay
hueco o cápsulas es **leer**: con 1 permiso, y varios a la vez. Solo cuando de verdad
hay que modificar, el hilo pide los **N−1 que le faltan sin soltar el suyo**.

## Objetivo de aprendizaje

El patrón C de la chuleta, que tu profesor usa en Gallinas y en Herrería y que tú usas
en `obtenerArmaCargada`. Este protocolo **solo es válido si todas las escrituras
toman los N permisos**: es una convención entre los métodos de la clase, no algo que
haga el semáforo.

## Qué implementas — `Dispensador.java`

| Método | Qué hace |
|---|---|
| `meter()` | un intento de reponer una cápsula |
| `sacar()` | un intento de retirar una cápsula |

`leerUnidades()` ya está escrito (lectura con 1 permiso).

## Contrato (los dos métodos, cambiando la condición)

- Adquiere **1 permiso** (puede esperar por él) y mira la condición:
  `meter` → `unidades < capacidad`; `sacar` → `unidades > 0`.
- Si la condición **no se cumple** → `LLENO` / `VACIO`. **No pide** los N−1 y no modifica nada.
- Si se cumple, intenta los **N−1 restantes sin esperar**:
  - lo consigue → modifica en 1, devuelve los N−1 → `HECHO`;
  - no lo consigue → `OCUPADO`. No modifica, no reintenta y no consulta alternativas.
- Siempre devuelve el permiso de lectura antes de terminar.
- Balance: en todos los recorridos, lo adquirido = lo devuelto.
- No hay cierre. Reintentar es cosa de quien llama (S12).

**Importante:** conservar el permiso de lectura **no reserva** ninguna cápsula. Solo
garantiza que nadie modifica mientras lo tienes.

## Restricciones

- **Recorrido de examen:** `acquireUninterruptibly()`, `tryAcquire(permisos - 1)`,
  `release(...)`. La condición, antes del `tryAcquire` y en otro `if`. Un único `return`.
- **Java general:** `ReentrantReadWriteLock` implementa lectores/escritor directamente;
  queda fuera del recorrido.

## Criterios de aceptación

- Secuencia: tres `HECHO`, después `LLENO`; tres `HECHO`, después `VACIO`.
- Con un **lector externo** que conserva 1 permiso: `meter` y `sacar` devuelven
  `OCUPADO` al instante, sin modificar y devolviendo su permiso.
- Con lleno o vacío se adquiere **solo 1** permiso y se devuelve.
- 4 reponedores + 4 clientes, 300 operaciones cada uno: un observador nunca ve valores
  fuera de rango; el total cuadra y no se pierde ningún permiso.

## Predicción

Tu profesor escribe `if (semaforo.tryAcquire(N - 1) && hayHueco)`. Con el dispensador
lleno y sin competencia, ¿cuántos permisos quedan disponibles después de una llamada?
¿Y después de N llamadas?

## Comprobar

Tarea **PSP: comprobar una sesión → S11**.

## Variante sin copiar

`meterVarias(int k)`: mete `k` si caben las `k`; si no, `LLENO` sin meter ninguna. ¿Cambia
algo del protocolo de permisos o solo la condición?
