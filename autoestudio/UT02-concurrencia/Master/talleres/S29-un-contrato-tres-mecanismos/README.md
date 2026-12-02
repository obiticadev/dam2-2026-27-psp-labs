# S29 · Un contrato, tres mecanismos

Bloque 7 · Integradores · [Teoría 07](../../teoria/07-comparativa.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

S26: escribe de memoria la tabla «semáforo / lock / monitor». Hoy la pondrás a prueba
con una misma batería para las tres implementaciones.

## Contexto

Las taquillas de un vestuario de piscina. La interfaz `Vestuario` fija el contrato y hay
tres implementaciones: semáforo de N permisos, `ReentrantLock` y `synchronized`.

## Objetivo de aprendizaje

Resolver el **mismo contrato** con mecanismos distintos y ver qué decisiones aparecen
solo con uno de ellos (la rama `OCUPADO` del semáforo).

## Qué implementas

| Método | Archivo |
|---|---|
| `ocupar()` | `VestuarioSemaforo.java` |
| `ocupar()` | `VestuarioLock.java` |
| `ocupar()` | `VestuarioMonitor.java` |

`liberar`, `cerrar` y `libres` ya están escritos en las tres.

## Contrato común de `ocupar()`

- `CERRADO` si está cerrado (prioridad); `LLENO` si no queda ninguna; si no, `libres--`
  → `ASIGNADA`.
- Nunca espera a que haya taquillas. Solo espera para conseguir la exclusión.
- **Semáforo:** leer con 1 y ampliar a N. Si no consigue los N, `OCUPADO` **no se
  devuelve**: suelta su permiso, pausa `PAUSA_MS` y reintenta **desde la lectura**.
  Para quien llama, la interfaz es la misma que en las otras dos.
- Estado final: exclusión libre y taquillas conservadas.

## Restricciones

Las de cada bloque (finally con Lock, `synchronized` sobre `this`, protocolo de N con
condición antes de `tryAcquire`). Un único `return`.

## Criterios de aceptación

La misma batería para las tres:
- Tres resultados con `CERRADO` primero.
- Estrés con 8 nadadores × 500: nunca más de 3 asignadas y vuelven a quedar 3.

Además, una prueba propia de cada mecanismo:
- **Semáforo:** con un lector dentro reintenta sin retener y asigna.
- **Lock / monitor:** espera a la exclusión.

## Predicción

¿Por qué en el semáforo `OCUPADO` no puede convertirse en `LLENO`? ¿Por qué en los otros
dos mecanismos no existe?

## Comprobar

Tarea **PSP: comprobar una sesión → S29**.

## Variante sin copiar

Cambia el contrato a «si está lleno, espera dormido hasta que haya taquilla o cierre».
¿Cuál de las tres implementaciones se adapta mejor? Escríbela.
