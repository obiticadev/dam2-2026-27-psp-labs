# S04 · Consolidación: bandera de cierre y una reparación

Bloque 1 · Estado compartido · [Teoría 01](../../teoria/01-estado-compartido.md) · Pistas: [PISTAS.md](PISTAS.md)

Sesión de **consolidación**: no sube la dificultad. Junta S01–S03 con la idea que
aparecerá en todo el máster: un servicio que **cierra**.

## Calentamiento (10 min)

Sin mirar: escribe `venderEntrada()` de S03 en papel. Después compáralo con tu solución.

## Contexto

Las inscripciones a una carrera se cierran a una hora. Un corredor solo puede
inscribirse si siguen abiertas **en el momento de inscribirse**.

## Objetivo de aprendizaje

Leer y escribir una bandera con el semáforo. Diagnosticar y reparar un
*comprobar-y-actuar* que usa métodos protegidos por separado.

## Qué implementas — `Inscripciones.java`

| Método | Qué hacer |
|---|---|
| `estaCerrado()` | implementar |
| `cerrar()` | implementar |
| `inscribirSiAbierto()` | **reparar** (ya hay código) |

## Contrato

**`boolean estaCerrado()`**: lee `cerrado` con el permiso. Espera si está ocupado.

**`void cerrar()`**: pone `cerrado = true` con el permiso. Desde que vuelve, **ninguna**
inscripción más puede registrarse. Es idempotente: cerrar dos veces no cambia nada.

**`boolean inscribirSiAbierto()`**
- `true`: estaba abierto **y** se ha inscrito (`inscritos++`), todo sin soltar el permiso.
- `false`: estaba cerrado; no se modifica nada.
- Espera por el permiso; no reintenta.

## Restricciones

Un semáforo de 1 permiso; un único `return`. Puedes llamar a otros métodos de la
clase, pero piensa qué permisos tienes en ese momento.

## Criterios de aceptación

- Básico: abierto → se inscribe; tras `cerrar()` → `false`.
- `cerrar()` espera si otro hilo tiene el permiso.
- **Intercalación forzada:** la prueba detiene al corredor en su primera liberación y
  cierra en ese momento. No puede aparecer ninguna inscripción posterior al cierre.

En este taller, `inscribirSiAbierto` compila pero **fallará** hasta que lo repares.

## Predicción

¿Por qué el código original «casi siempre funciona»? ¿Cuánto dura la ventana en la
que falla? ¿Una batería de 1000 ejecuciones lo detectaría con seguridad?

## Comprobar

Tarea **PSP: comprobar una sesión → S04**.

## Variante sin copiar

`darDeBajaSiAbierto()`: solo si está abierto y hay inscritos. ¿Cuántas condiciones
comprobarás dentro de la misma adquisición?
