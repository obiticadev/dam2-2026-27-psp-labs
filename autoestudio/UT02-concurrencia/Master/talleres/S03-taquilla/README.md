# S03 · Taquilla: comprobar y actuar

Bloque 1 · Estado compartido · [Teoría 01](../../teoria/01-estado-compartido.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

Reescribe `registrarVisita()` de S01 sin mirarla. Después responde: ¿por qué la
lectura también necesitaba el permiso?

## Contexto

Diez vendedoras venden entradas de un concierto a la vez. Si dos ven «queda 1» y
las dos venden, se vende una entrada que no existe.

## Objetivo de aprendizaje

Hacer que **comprobar** (¿quedan?) y **actuar** (descontar) sean una sola operación
indivisible. Devolver un enum en lugar de un `boolean` ambiguo.

## Qué implementas — `Taquilla.java`

| Método | Qué hace |
|---|---|
| `venderEntrada()` | vende una entrada si quedan |

`entradasRestantes()` ya está escrito como modelo de lectura trivial.

## Contrato

**`ResultadoVenta venderEntrada()`**
- `VENDIDA`: quedaba al menos una y se ha descontado **exactamente una**.
- `AGOTADA`: no quedaba ninguna. **No se modifica nada.**
- Si otro hilo tiene el permiso, **espera**. No reintenta: con el permiso, la respuesta es definitiva.
- No hay alternativa ni cierre.
- La comprobación y el descuento ocurren **sin soltar el permiso entre medias**.
- Adquiere 1 permiso y devuelve 1, en los dos resultados.
- Estado final: `entradas` nunca es negativo; ventas + restantes = iniciales.

## Restricciones

- **Recorrido de examen:** semáforo de 1 permiso, un único `return` al final.
- **Java general:** `AtomicInteger` con un bucle `compareAndSet` haría lo mismo sin
  semáforo; no es el objetivo.

## Criterios de aceptación

- 3 entradas → tres `VENDIDA` y quedan 0.
- Sin entradas → `AGOTADA`, nada cambia y el permiso vuelve.
- **Intercalación forzada:** la prueba detiene a la vendedora A justo cuando libera
  por primera vez y deja vender a B. Con 1 entrada solo una puede vender.
- 10 vendedoras × 5 intentos con 20 entradas → exactamente 20 `VENDIDA`.

## Predicción

Imagina esta versión: «adquirir, leer si quedan, liberar; adquirir, descontar,
liberar». Cada acceso está protegido. ¿Puede fallar? Escribe una secuencia concreta
de dos hilos que la rompa.

## Comprobar

Tarea **PSP: comprobar una sesión → S03**.

## Variante sin copiar

`venderVarias(int n)` → `VENDIDAS` / `INSUFICIENTES`: vende las `n` o ninguna.
Diseña tú el enum.
