# Fuentes y decisiones

Elaborado el 2026-12-02. Ninguna de las fuentes locales se ha modificado.

## Referencias locales

| Fuente | Qué se ha tomado |
|---|---|
| `practicas/UT02/EXAMEN/30Nov/src/Clases/` (`Pistola`, `Manguera`, `Tiempo`, `ResultadoArma`) | Estructura de `obtenerArmaCargada`: cierre → lectura con 1 → `tryAcquire(N-1)` → alternativa → enum. `agregarPuntuacion` como modelo de ampliación con `finally`. Fallos detectados (S16, S20, S28): `Duration.ofSeconds(ms)` (duerme segundos en lugar de ms), `synchronized` + `sleep` en `cargarGlobo`, `esUsada` nunca `true`, pistola perdida si el juego termina durante la preparación y reintento sin pausa. |
| `practicas/UT02/00_Chuleta/Chuleta-concurrencia.md` y `plantillas/` | Restricciones del profesor y patrones A–D de semáforos, `Lock` y `synchronized`. Patrón E marcado como fuera de examen. Fallo `if (tryAcquire(N-1) && hayHueco)` del aula (S11, S13, S27). |
| `practicas/UT02/09_Herreria/.../Herreria-solucion-aula-semaforos` | Uso del profesor de varios semáforos-bandera y su orden de adquisición. |
| `autoestudio/UT01-procesos/` (`talleres/`, `soluciones/`, `herramientas/Verificar.java`, `VERIFICACION.md`) | Separación intentos/soluciones, verificador Java sin dependencias, JVM hijas con tiempo límite que solo cierran sus procesos, evidencias en `target/` y documento de límites. No se ha copiado contenido de procesos. |

**Restricciones del profesor:** la chuleta y el README de UT02 (revisados el 2026-12-02)
prohíben en el recorrido `while(true)`, `break`, `continue`, `volatile`, `interrupt()` y
`Executor`, y piden `start()` en lugar de `run()`. Se tratan como **restricciones
docentes**; la [teoría 08](teoria/08-ampliaciones-java.md) recoge las herramientas
generales de Java.

## Referencia externa: obiticadev/DAM-2025-26 · Aprendizaje autodidacta

El 2026-12-02 el enlace era **accesible** a través de la API de GitHub (antes daba 404).
Se revisó la estructura de los 14 másteres (Arrays, Collection, Ordenación, Streams,
Maps, Interfaces/Excepciones, Genéricos+Hilos+CRUD, Estructuras, IO, Collections,
Docker, JDBC/DAO, API REST, Neovim, CachyOS). Se leyeron con detalle
`MASTERCLASS_CREATOR_SKILL.md`, la skill `.claude/skills/mejorar-bloque` y, del máster
06, `COMO_EMPEZAR.md` y el ejercicio `nivel7_sincronizacion/Ejercicio28_WaitNotify.java`.

### Lo que se adopta

- Firmas reales con Javadoc de **contrato** y un *stub* compilable
  (`UnsupportedOperationException`), nunca firmas en comentarios.
- Teoría por bloque con diagramas mermaid, enlazada a sus sesiones.
- Una «zona de ejecución» por ejercicio: aquí, `Demo.java` con *Run*.
- Mapa completo del recorrido (`INDICE.md`) y retos finales integradores.
- Guía de inicio breve y «los tests son la especificación» (de `mejorar-bloque`).

### Lo que se cambia para este caso

- **Pistas fuera del código.** En el máster 06, los `// HINT` de `Ejercicio28` dictan la
  solución línea a línea. Aquí los `TODO` dicen qué decidir y las pistas van aparte, en
  tres niveles.
- **Java puro en lugar de Maven + JUnit.** Una prueba de concurrencia puede bloquearse
  para siempre y JUnit no puede matar ese hilo. Cada escenario corre en una JVM aislada
  con tiempo límite y, si se bloquea, vuelca dónde espera cada hilo.
- **Profundidad en lugar de amplitud.** El máster 06 dedica 4 ejercicios a
  sincronización y salta a atómicos, `Executor` y `CompletableFuture`. Aquí son 30
  sesiones centradas en lo que se evalúa, y lo demás queda como ampliación.
- **Validación del propio verificador:** mutantes con el diagnóstico esperado. Los
  másteres revisados no comprueban que sus tests detecten fallos.
- **Autoevaluación honesta:** distinción entre resuelto, comprendido y dominado, y
  repaso espaciado en lugar de casillas de «completado».

### Mejoras propuestas a futuro (no implementadas)

- Un modo «examen» por sesión: el contrato y un cronómetro, sin pistas ni `Demo`.
- Mutantes como ejercicio: dar al alumno un mutante y pedirle que prediga el diagnóstico
  antes de ejecutarlo.
- Registrar automáticamente la fecha del primer PASS de cada sesión. Se ha descartado
  por ahora para no escribir nada fuera de `target/`.

## Herramienta de construcción

Los talleres, las soluciones y los mutantes se generaron a partir de un único fuente por
sesión con marcadores (taller/solución), para que no puedan divergir. Ese generador no
forma parte del máster: así ninguna herramienta entregada puede sobrescribir `talleres/`.
