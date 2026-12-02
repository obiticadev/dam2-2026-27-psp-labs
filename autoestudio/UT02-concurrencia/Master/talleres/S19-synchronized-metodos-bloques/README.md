# S19 · `synchronized`: métodos, bloques y monitor de clase

Bloque 5 · synchronized · [Teoría 05](../../teoria/05-synchronized-y-monitores.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

S18: rellena de memoria la tabla «protocolo de N frente a mutex». Hoy añadimos una
tercera columna: el monitor de Java.

## Contexto

Cada cuenta de una peña tiene saldo e historial propios. Además hay un contador
`static` de operaciones de **todas** las cuentas.

## Objetivo de aprendizaje

- Método `synchronized` (monitor = `this`).
- Bloque `synchronized (this)` **mínimo**.
- Monitor de clase `synchronized (Cuenta.class)` para un dato `static`.
- La **identidad del monitor**: dos hilos solo se excluyen si sincronizan sobre el
  **mismo objeto**.

## Qué implementas — `Cuenta.java`

| Método | Qué hace |
|---|---|
| `ingresar(int)` | suma al saldo (método synchronized) |
| `registrarMovimiento(String)` | formatea (lento) y añade al historial |
| `contarOperacion()` | suma 1 al contador global |

## Contrato

- **`ingresar`**: suma exacta; espera si otro hilo tiene el monitor de esa cuenta.
- **`registrarMovimiento`**: `formatear(concepto)` (200 ms y no toca nada compartido)
  **fuera** del monitor. Después añade la línea con el monitor de la cuenta.
- **`contarOperacion`**: suma 1 a `operacionesGlobales` con un monitor **común a todas
  las cuentas**.

En todos: sin resultado, alternativa ni cierre. Al salir de cada bloque, el monitor se
libera solo, también si hay una excepción.

## Restricciones

`synchronized` únicamente: sin `Semaphore`, `Lock` ni `Atomic*`. No sincronices sobre
objetos nuevos ni sobre `String` literales.

## Criterios de aceptación

- 8 hilos × 20 000 ingresos → 160 000.
- Mientras formatea, el hilo **no** tiene el monitor; la línea se añade con él.
- Si la prueba tiene `Cuenta.class`, `contarOperacion` espera (BLOCKED).
- 4 cuentas × 2 hilos × 20 000 → 160 000 operaciones globales.

## Predicción

Con `synchronized (this)` en `contarOperacion`, ¿qué pasa con una sola cuenta? ¿Y con
cuatro? ¿Por qué un test con una sola cuenta no lo detectaría?

## Comprobar

Tarea **PSP: comprobar una sesión → S19**.

## Variante sin copiar

`transferir(Cuenta destino, int cantidad)`: dos monitores. ¿Qué orden usarás para no
interbloquear? (Pista: S17; lo resolverás con cerrojos en S25.)
