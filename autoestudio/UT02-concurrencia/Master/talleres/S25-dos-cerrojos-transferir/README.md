# S25 · Dos cerrojos: transferencias sin interbloqueo

Bloque 6 · ReentrantLock · [Teoría 06](../../teoria/06-reentrantlock.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

S17: ¿qué orden usaban `obtenerEquipo` y `devolverEquipo`? Aquí no puedes fijar «primero
cascos» porque las dos cuentas son del mismo tipo.

## Contexto

Cada cuenta tiene su cerrojo. Una transferencia necesita **los dos**. Hay
transferencias en sentidos opuestos a la vez.

## Objetivo de aprendizaje

Ordenar los cerrojos por un **criterio global** (el `id`), no por el papel en la llamada
(origen/destino). Usar dos `try/finally` anidados.

## Qué implementas — `Banco.java`

| Método | Qué hace |
|---|---|
| `transferir(origen, destino, cantidad)` | mueve dinero si hay saldo |

## Contrato

- Si `origen == destino` → `IllegalArgumentException` sin bloquear nada.
- Adquiere los dos cerrojos en orden de `id` creciente (puede esperar por cada uno).
- Si `origen.saldo >= cantidad` → mueve el dinero → `TRANSFERIDA`.
- Si no → `SALDO_INSUFICIENTE`, sin cambios.
- Libera los dos en orden inverso, en `finally`.
- Sin reintento, alternativa ni cierre.
- Estado final: el dinero total se conserva y ningún saldo es negativo.

## Restricciones

`lock()`/`unlock()` en `finally`; un único `return`. Sin `synchronized`.

## Criterios de aceptación

- Transfiere y rechaza correctamente; la misma cuenta lanza la excepción.
- **Intercalación forzada:** A (1→2) tiene su primer cerrojo y la prueba deja a B (2→1)
  intentar coger uno. Con el orden por `id`, ambos terminan.
- 6 cajeros × 3000 transferencias aleatorias entre 4 cuentas: el total se conserva.

## Predicción

Si bloqueas «origen y después destino», ¿qué secuencia de A(1→2) y B(2→1) los deja
bloqueados para siempre?

## Comprobar

Tarea **PSP: comprobar una sesión → S25**.

## Variante sin copiar

Sin orden global: `tryLock()` de los dos. Si falta alguno, se suelta lo conseguido y se
devuelve `OCUPADO`. ¿Qué ventaja tiene? ¿Qué problema de S13 puede reaparecer?
