# S21 · Bandeja: `wait` y `notifyAll`

Bloque 5 · synchronized · [Teoría 05](../../teoria/05-synchronized-y-monitores.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

S14: ¿en qué rama de `obtenerBici` se reintenta con una pausa? Aquí no habrá pausas:
el hilo **dormirá hasta que lo avisen**. Escribe una diferencia entre `sleep` y `wait`.

## Contexto

En la bandeja de un comedor caben `capacidad` platos. Los cocineros no pueden dejar
platos si está llena y los camareros no pueden coger si está vacía. Ninguno debe
reintentar en bucle: **esperan dormidos**.

## Objetivo de aprendizaje

Monitor = `this` con métodos `synchronized`; `wait()` dentro de un `while` que
comprueba la condición; `notifyAll()` después de cambiar el estado.

## Qué implementas — `Bandeja.java`

| Método | Qué hace |
|---|---|
| `meter(String)` | añade al final; espera si está llena |
| `sacar()` | quita el primero; espera si está vacía |

## Contrato

**`void meter(String plato)`**
- Mientras `platos.size() >= capacidad` → `wait()`: suelta el monitor y duerme.
- Al haber hueco: añade **al final** y avisa con `notifyAll()` a quienes esperen platos.
- No hay resultado ni alternativa. Si te interrumpen, la `InterruptedException` se propaga.

**`String sacar()`**
- Mientras esté vacía → `wait()`.
- Al haber plato: quita **el primero**, avisa con `notifyAll()` a quienes esperen hueco y lo devuelve. Nunca devuelve `null`.

Además:
- **Al despertar, la condición se vuelve a comprobar:** un aviso no garantiza que se
  cumpla (otro hilo pudo adelantarse, o fue un aviso para otra condición).
- Esta sesión no tiene cierre: un camarero esperaría para siempre si nadie mete más.
  La terminación se resuelve en S22.

## Restricciones

- **Recorrido de examen:** `synchronized`, `while` + `wait()`, `notifyAll()`.
  Sin `sleep` dentro del método, sin `volatile` y sin colecciones concurrentes.
- `wait()`/`notifyAll()` solo sobre el monitor que tienes: aquí, `this`.

## Criterios de aceptación

- Orden de llegada respetado.
- `sacar()` en vacía queda **WAITING** (no en espera activa) y otro hilo puede entrar
  en el monitor mientras tanto.
- Un `notifyAll()` sin platos **no** hace que `sacar()` termine.
- `meter()` en llena espera y despierta cuando alguien saca.
- 3 cocineros + 3 camareros × 200 platos: ninguno nulo, repetido ni perdido.

## Predicción

Con un `if` en lugar del `while`: dos camareros esperan, llega **un** plato y se hace
`notifyAll()`. ¿Qué devuelve el segundo camarero en despertar?

## Comprobar

Tarea **PSP: comprobar una sesión → S21**.

## Variante sin copiar

Una **mesa de autoservicio** con dos tipos de plato (frío/caliente) y una capacidad
por tipo. `sacar(tipo)` espera solo por su tipo. ¿Sirve `notify()` en vez de `notifyAll()`?
