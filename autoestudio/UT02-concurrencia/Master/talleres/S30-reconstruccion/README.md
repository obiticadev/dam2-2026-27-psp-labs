# S30 · Reconstrucción sin plantilla: rocódromo

Bloque 7 · Integradores · Sin pistas en el código.

Sesión de **reconstrucción**. Tienes los atributos, el constructor, las firmas públicas y
este contrato. Puedes añadir métodos privados y enums auxiliares. Intenta no abrir
ninguna sesión anterior hasta que pasen las pruebas.

## Calentamiento (10 min)

Escribe en una hoja, de memoria, las cinco reglas que te parezcan más importantes del
máster. Al terminar la sesión, compruébalas.

## Contexto

Un rocódromo presta cuerdas (protocolo de N). Si no quedan, el escalador puede ir al
boulder (plazas limitadas con un mutex). Antes de escalar con cuerda calienta 2 s. El
rocódromo cierra a una hora.

## Qué implementas — `Rocodromo.java`

`estaCerrado()`, `cerrar()`, `obtenerActividad()`, `devolverCuerda()` y los auxiliares que decidas.

## Contrato

**`estaCerrado()`**: lee `cerrado` con 1 permiso de `semCierre`.

**`cerrar()`**: escribe `cerrado = true` con los N permisos de `semCierre` (puede esperar).

**`ResultadoActividad obtenerActividad()`** — en cada vuelta:
1. Cerrado → `CERRADO`, sin consumir nada.
2. Leer `cuerdas` con 1 permiso de `semCuerdas`.
   - Si quedan, ampliar a N−1 **sin esperar**: si lo consigue, `cuerdas--`.
   - Todos los permisos de cuerdas se devuelven antes de seguir.
3. Con cuerda: `Pausa.dormir(CALENTAMIENTO_MS)` sin permisos. Después, si cerró →
   `devolverCuerda()` y `CERRADO`; si no → `CUERDA` (la cuerda se consume).
4. Quedaban cuerdas pero no consiguió los N−1 → pausa `PAUSA_MS` y otra vuelta, **sin boulder**.
5. No quedaban cuerdas: intentar boulder con `mutexBoulder` (si `plazasBoulder > 0`,
   `plazasBoulder--` → `BOULDER`). Si no hay plaza → pausa y otra vuelta.

**`void devolverCuerda()`**: protocolo de N con reintento (pausa `PAUSA_MS` sin permisos)
hasta sumar 1 a `cuerdas`.

**Estado final:** todos los semáforos en su valor inicial. Cuerdas y plazas conservadas,
salvo las consumidas por `CUERDA`/`BOULDER`.

## Restricciones

Recorrido de examen completo: un único `return` por método; sin `break`, `continue`,
`while(true)`, `volatile`, `interrupt` ni `Executor`; condición antes de `tryAcquire`;
nada de pausas con permisos.

## Criterios de aceptación

- Cierre: lectura con 1 y escritura con N.
- Los tres resultados.
- Calentamiento de 2000 ms sin permisos.
- Cierre durante el calentamiento → `CERRADO` y la cuerda **vuelve**.
- Ocupado → no usa boulder y no retiene permisos.
- Sin nada → espera al cierre.
- 8 escaladores con 3 cuerdas y 2 plazas → 3 + 2 + 3.

## Después de pasar las pruebas

1. Explica en voz alta el recorrido de un escalador que encuentra la cuerda ocupada,
   después la consigue y durante el calentamiento cierran.
2. Compara tu solución con la de referencia: no tiene por qué ser igual. ¿Qué
   decisiones tomaste de otra forma?
3. Marca **Dominado** en PROGRESO.md solo si lo has resuelto sin consultar y puedes repetirlo otro día.
