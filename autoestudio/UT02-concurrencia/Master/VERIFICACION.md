# Verificación y límites

Elaborado el 2026-12-02 en Linux con OpenJDK 25.0.5, compilando con `--release 17`.

## Cómo funciona el verificador

`herramientas/Verificar.java` (sin dependencias) hace lo siguiente con cada sesión:

1. Compila en `target/verificacion/<ejecución>/<sesión>/bin` el código del modo elegido
   (`talleres`, `soluciones` o la solución con un mutante superpuesto), más `comun/src` y
   `herramientas/pruebas/`. No escribe nunca en `talleres/` ni en `soluciones/`.
2. Pide a `PruebaSNN --lista` sus escenarios y ejecuta **cada escenario en una JVM propia**.
3. Clasifica cada escenario:
   - `ok`: código de salida 0.
   - `FALLO`: código 1, con «Observado» y «Causa posible».
   - `pendiente`: código 2, porque queda algún `UnsupportedOperationException`.
   - `BLOQUEO`: código 3. Dentro de la JVM hay un vigilante de 8 s que vuelca el estado
     de cada hilo; si no basta, un límite duro de 20 s destruye **solo ese proceso y sus
     descendientes**.
4. Guarda la salida de cada proceso y un `resultado.txt` por ejecución.

### Infraestructura de pruebas (no la usa el alumno)

- `SemaforoVigilado extends Semaphore` y `CerrojoVigilado extends ReentrantLock`. Se
  comportan igual que las clases originales y además anotan, por hilo, qué permisos o
  cerrojos retienen. Detectan liberaciones sin adquisición, reintentos que conservan el
  permiso de lectura y el balance final. Llegan al código del alumno por el constructor;
  no añaden sincronización a su lógica.
- Un gancho opcional detiene un hilo en un punto exacto (por ejemplo, «en su primera
  liberación») para forzar una intercalación. Así se demuestran de forma
  **determinista** comprobar-y-actuar separado, lecturas antiguas, órdenes de adquisición
  incompatibles y unidades perdidas al cerrar.
- `Pausa.dormir(ms)` acepta un observador de pruebas: no espera de verdad, anota los
  milisegundos pedidos (detecta segundos frente a ms), comprueba si se duerme con
  recursos y permite cerrar el servicio en mitad de una operación.
- Los monitores se prueban con `Thread.holdsLock` y con estados `BLOCKED`/`WAITING`. Un
  `notifyAll` espurio desenmascara `if` + `wait`.
- La infraestructura usa `CountDownLatch` y atómicos para **coordinar la prueba**, nunca
  dentro de la lógica que se evalúa.

## Resultados ejecutados (2026-12-02)

| Comprobación | Resultado | Evidencia |
|---|---|---|
| `soluciones`, pasada 1 | **30 PASS**, 145 escenarios ok, 0 fallos, 0 bloqueos | `target/verificacion/soluciones-20261202-122615` |
| `soluciones`, pasada 2 | 30 PASS | `…-122637` |
| `soluciones`, pasada 3 | 30 PASS | `…-122659` |
| `talleres` (plantillas sin tocar) | 26 PENDIENTE y 4 FAIL; ningún PASS | `talleres-20261202-122722` |
| `mutantes` | **67 de 67 detectados** con su diagnóstico esperado | `mutantes-20261202-122844` |
| Compilación conjunta (como VS Code) | todos los talleres + `comun` compilan juntos; también las soluciones | — |
| `Demo` de 16 sesiones (soluciones) | todos terminan con código 0 | — |
| Búsqueda de `break`, `continue`, `while (true)`, `volatile`, `interrupt`, `Executor`, `Atomic`, `Concurrent` en talleres y soluciones | 0 apariciones | — |

En `talleres`, los 4 FAIL son los laboratorios con código ya escrito (S08, S13, S20 y
S28): fallan hasta repararse. S04 es laboratorio, pero sale PENDIENTE porque sus otros
dos métodos están por implementar. En S13, el escenario `tirar-con-unidades` sale `ok` con
el código original, porque ese caso concreto lo resuelve bien; la sesión sigue en FAIL.

`target/` es regenerable y está excluido por el `.gitignore` del repositorio.

### Qué demuestran los mutantes

Cada mutante es la solución con un fallo introducido y un `ESPERADO.txt` con el texto que
el diagnóstico debe contener. Si el verificador no lo encuentra, el mutante cuenta como
NO DETECTADO. Cubren, entre otros:

- pérdida de permisos (incluido `tryAcquire(N-1) && condición` del aula);
- sobreliberación;
- falta de exclusión (modificar con 1 permiso, sin mutex o sin `synchronized`);
- reintento reteniendo el permiso inicial y *livelock* con N = 2;
- lectura antigua tras liberar;
- comprobar-y-actuar separado;
- alternativa con existencias;
- cierre ignorado y unidad perdida al cerrar;
- orden de adquisición incompatible (interbloqueo forzado);
- adquirir de uno en uno;
- `sleep` con monitor o con permisos;
- `synchronized (this)` o `new Object()` para un dato común;
- `if` + `wait` y `notifyAll` ausente;
- segundos frente a milisegundos;
- `unlock` sin `finally` y `unlock` sin propiedad;
- prioridad errónea de CERRADO frente a AGOTADO.

Que los 67 se detecten demuestra que las pruebas **pueden** ver esos fallos concretos, no
que vean cualquier fallo imaginable.

## Límites

- **Ninguna batería demuestra la corrección para todas las planificaciones.** Los
  escenarios controlados fuerzan intercalaciones concretas; las pruebas de estrés
  (miles de operaciones, varias rondas) solo aumentan la probabilidad de ver un fallo.
- **Progreso:** el protocolo de N permisos no garantiza que un escritor avance si siempre
  hay lectores. Las pruebas comprueban el progreso en escenarios donde el lector se va.
  No pueden demostrar ausencia de inanición.
- El escenario de S13 «dos cocineros con N = 2» detecta el *livelock* con casi total
  seguridad, pero depende de la planificación. La detección determinista del mismo fallo
  está en el escenario del lector externo.
- Los diagnósticos «Causa posible» son hipótesis. Solo «Observado» es un hecho medido.
- Las pruebas acceden a atributos sin `private` del mismo paquete para inspeccionar el
  estado. Leen esos valores cuando los hilos están detenidos o han terminado.
- Algunos escenarios esperan a que un hilo esté `WAITING`/`BLOCKED` sondeando su estado
  cada pocos milisegundos. En una máquina muy cargada, un límite de 1–2 s podría no
  bastar. Si ves un fallo aislado que no se repite, vuelve a ejecutar la sesión y
  consulta los archivos `proceso-*.txt`.
- Las pruebas no evalúan el estilo (un único `return`, nombres…). Eso es tarea de la
  revisión con la solución razonada.

## Pendiente de comprobar en Windows

No se ha ejecutado en Windows. Desde `Master`, en CMD:

```bat
herramientas\comprobar.cmd soluciones
```

Resultado esperado: `Resumen: {PASS=30}`. La tarea de VS Code invoca `java` directamente
(tipo `process`), así que no depende de la terminal predeterminada. La salida de las JVM
hijas se fuerza a UTF-8 y el verificador la lee como UTF-8.

## Fuera de alcance

No se han modificado las prácticas, 30Nov, UT01 ni la bóveda de Obsidian. No hay
commits, publicaciones ni sincronización.
