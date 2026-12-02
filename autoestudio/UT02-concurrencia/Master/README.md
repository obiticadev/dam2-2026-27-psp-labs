# Máster práctico de concurrencia · PSP UT02

30 sesiones de una hora para dominar semáforos (eje del recorrido), `synchronized` y
`ReentrantLock`. En cada sesión implementas uno o varios métodos de un proyecto
pequeño y los compruebas con pruebas que ejecutan Java real.

## Empieza aquí

1. Requisitos: **JDK 17 o posterior** en el PATH y VS Code con *Extension Pack for Java*.
2. En VS Code: **Archivo → Abrir carpeta… → `Master`**. Abre esta carpeta, no la raíz del
   repositorio, porque la configuración de `.vscode/` indica dónde están tus fuentes.
3. Abre [`INDICE.md`](INDICE.md) y entra en la sesión del día (`talleres/S01-…/README.md`).
4. Sigue la hora:
   - **10 min** · calentamiento: recuperar un patrón anterior.
   - **35 min** · implementar los métodos con `TODO` en `talleres/SNN-…/src/`.
   - **15 min** · predecir, ejecutar el `Demo` (botón *Run*), comprobar y explicar.
5. Comprobar: **Terminal → Ejecutar tarea… → «PSP: comprobar una sesión»** y elige la sesión.
   Es la tarea de prueba predeterminada (`Tasks: Run Test Task`).
6. Si te atascas: `PISTAS.md` de la sesión, de una en una. La solución razonada está en
   `soluciones/SNN-…/README.md`: ábrela **después** de intentarlo.

Sin VS Code, desde `Master`: `herramientas/comprobar.sh talleres S01` (Linux) o
`herramientas\comprobar.cmd talleres S01` (Windows).

## Qué significa cada resultado

| Escenario | Significado |
|---|---|
| `ok` | el escenario se cumple |
| `pendiente` | sigue el `UnsupportedOperationException` del `TODO` |
| `FALLO` | `Observado:` lo que la prueba ha medido · `Causa posible:` una hipótesis, no un veredicto |
| `BLOQUEO` | no terminó a tiempo; se muestran los hilos y dónde esperan |

**PASS = Resuelto.** No significa *Comprendido* (puedes explicar el protocolo) ni
*Dominado* (lo reconstruyes otro día y resuelves la variante). Eso lo anotas tú en
[`PROGRESO.md`](PROGRESO.md).

En las sesiones de **laboratorio** (S04, S08, S13, S20, S28) el código ya existe y está
mal: las pruebas salen `FALLO` hasta que lo reparas.

## Estructura

```
Master/
  INDICE.md  PROGRESO.md  VERIFICACION.md  FUENTES.md
  teoria/          8 documentos breves con diagramas
  talleres/        TUS intentos: README (enunciado y contrato), PISTAS.md, src/
  soluciones/      referencias razonadas (nunca se copian sobre talleres/)
  comun/src/       Pausa.dormir(ms), común a todas las sesiones
  herramientas/    Verificar.java, pruebas/, mutantes/, comprobar.sh/.cmd
  target/          compilaciones y evidencias de cada comprobación (regenerable)
```

Las herramientas **no escriben** en `talleres/` ni en `soluciones/`: compilan copias en
`target/verificacion/`.

## Recorrido de examen y Java general

Cada enunciado separa dos cosas:

- **Recorrido de examen.** Las restricciones del profesor: sin `while(true)`, `break`,
  `continue`, `volatile`, `interrupt()` ni `Executor`; bucles con salida por su
  condición; `start()`, nunca `run()`.
- **Java general.** Herramientas válidas fuera de la asignatura (atómicos, colecciones
  concurrentes, `ReadWriteLock`…), resumidas en [teoría 08](teoria/08-ampliaciones-java.md).

El estilo del máster es: un único `return` al final, liberar exactamente lo adquirido y
no dormir con recursos que otros necesitan. El `finally` se usa cuando el flujo **puede
salir** entre la adquisición y la liberación, no según sea lectura o escritura.

## Sobre las pruebas

Combinan **escenarios controlados**, en los que la prueba retiene permisos o detiene un
hilo en un punto exacto, con **estrés repetido**. Cada escenario corre en una JVM propia
con tiempo límite. Superar la batería no demuestra la corrección para todas las
planificaciones posibles. Detalles y evidencias en [`VERIFICACION.md`](VERIFICACION.md).
