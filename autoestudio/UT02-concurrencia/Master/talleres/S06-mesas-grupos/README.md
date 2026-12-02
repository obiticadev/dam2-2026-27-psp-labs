# S06 · Mesas por grupos: cantidades exactas

Bloque 2 · Varios permisos · [Teoría 02](../../teoria/02-varios-permisos.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

S03 (repaso espaciado): reconstruye `venderEntrada()`. ¿Qué devolvía y por qué no un `boolean`?

## Contexto

Un restaurante tiene `totalSillas` sillas. Un grupo solo se sienta si caben **todos a
la vez**; si no, espera en la puerta.

## Objetivo de aprendizaje

`acquire(k)` / `release(k)`: pedir y devolver cantidades exactas. Ver por qué pedir de
uno en uno puede bloquear a dos grupos para siempre.

## Qué implementas — `Restaurante.java`

| Método | Qué hace |
|---|---|
| `reservarMesa(int)` | sienta al grupo completo |
| `liberarMesa(int)` | el grupo se va |

## Contrato

**`void reservarMesa(int comensales)`**
- Si `comensales < 1` o `> totalSillas` → `IllegalArgumentException`, **sin adquirir nada**.
  Con más comensales que sillas se esperaría para siempre.
- Adquiere **`comensales` permisos a la vez**: todos o ninguno. Si no hay, espera.
- Sin reintento, alternativa ni cierre.

**`void liberarMesa(int comensales)`**: devuelve exactamente `comensales` permisos.

**Estado final:** cuando se han ido todos, vuelve a haber `totalSillas` sillas.

## Restricciones

Semáforo de capacidad; sin bucles de `acquire()` de uno en uno.

## Criterios de aceptación

- Grupo de 4 en 6 sillas → quedan 2; al irse, 6.
- Un grupo de 3 con 2 libres espera hasta que se va el de 4.
- Grupos de 0 o 7 → excepción sin tocar el semáforo.
- Dos grupos de 4 con 6 sillas a la vez: uno espera al otro y ambos terminan. La prueba
  intenta detener a un hilo a mitad de coger sillas.

## Predicción

Con sillas pedidas de una en una: A coge 3, B coge 3. ¿Qué le pasa a cada uno?
¿Cómo se llama esta situación?

## Comprobar

Tarea **PSP: comprobar una sesión → S06**.

## Variante sin copiar

`intentarReservar(int comensales)` → `SENTADOS` / `SIN_SITIO`, sin esperar. ¿Qué
método del semáforo usarías y qué devolverías si falla?
