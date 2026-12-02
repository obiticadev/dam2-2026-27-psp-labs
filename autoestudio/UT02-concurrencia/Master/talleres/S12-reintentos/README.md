# S12 · Reintentos: soltar, esperar y volver a leer

Bloque 3 · tryAcquire y N permisos · [Teoría 03](../../teoria/03-tryacquire-y-n-permisos.md) · Pistas: [PISTAS.md](PISTAS.md)

## Calentamiento (10 min)

Reescribe `sacar()` de S11 sin mirar. Marca en tu código las tres salidas
(`HECHO`, `VACIO`, `OCUPADO`) y cuántos permisos tienes en cada una.

## Contexto

Los mensajeros quieren un paquete. Si quedan paquetes pero no consiguen acceso
exclusivo, deben **volver a intentarlo**, no rendirse. Si no queda ninguno, se van.

## Objetivo de aprendizaje

Construir el bucle de reintento: soltar el permiso de lectura **antes** de esperar y
**volver a leer** en cada vuelta. «Hay unidades pero estoy ocupado» y «no hay
unidades» son estados distintos.

## Qué implementas — `Almacen.java`

| Método | Qué hace |
|---|---|
| `retirarConReintento()` | retira una unidad o informa de que no hay |

Escríbelo en un único método, sin auxiliares.

## Contrato

**`ResultadoRetirada retirarConReintento()`**

En cada vuelta:
1. Adquiere 1 permiso (puede esperar) y lee `unidades`.
2. Si `unidades == 0` → `VACIO`. Devuelve su permiso y termina **sin reintentar**.
3. Si hay unidades, intenta los N−1 restantes **sin esperar**:
   - lo consigue → `unidades--`, devuelve los N → `RETIRADA`;
   - no lo consigue → devuelve **su permiso de lectura**, después `Pausa.dormir(PAUSA_REINTENTO_MS)`
     y **vuelve al paso 1**. No conserva nada de la vuelta anterior: ni permisos ni lo
     que leyó.

Además:
- No hay alternativa ni cierre: con unidades y sin competencia permanente, siempre
  termina. Si alguien conservara un permiso para siempre, este método no terminaría
  nunca (es una limitación del contrato).
- Al volver, el hilo no retiene permisos y se ha retirado como mucho una unidad.

## Restricciones

- **Recorrido de examen:** `while (resultado == null)` o una bandera; sin `break`,
  `continue` ni `while(true)`; un único `return`.
- No dormir con permisos. No usar el valor leído en una vuelta anterior.

## Criterios de aceptación

- Con unidades y sin competencia: `RETIRADA` sin pausas.
- Vacío: `VACIO`, sin pausas y con **un** solo permiso adquirido.
- Con un lector externo: pausa de 50 ms **sin permisos**, sin acumular permisos, y
  `RETIRADA` cuando el lector se va.
- Si el almacén se vacía mientras el mensajero está en la pausa → `VACIO`, nunca
  `unidades = -1`.
- 8 mensajeros × 5 llamadas con 20 unidades → 20 `RETIRADA` y 20 `VACIO`.

## Predicción

Si en la rama «ocupado» no sueltas el permiso de lectura antes de reintentar, ¿qué
le pasa a un mensajero solo, sin competencia, en la segunda vuelta? ¿Y si hay
otros 3 mensajeros haciendo lo mismo?

## Comprobar

Tarea **PSP: comprobar una sesión → S12**.

## Variante sin copiar

`retirarConPlazo(int maxVueltas)` → `RETIRADA` / `VACIO` / `AGOTADO_PLAZO`: deja de
reintentar tras `maxVueltas` vueltas ocupadas. ¿Qué tres situaciones distingue el enum?
