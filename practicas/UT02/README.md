# UT02 — Programación multihilo

[Prácticas](../README.md) · [Teoría principal](<../../../dam2-2026-27/04-programacion-servicios-procesos/temario/UT02 - Programación multihilo.md>)

> **Chuleta de consulta:** [cuándo usar `Lock`, semáforos o `synchronized`, cuántos permisos y cómo los usa el profesor](00_Chuleta/Chuleta-concurrencia.md)
> ([PDF](00_Chuleta/Chuleta-concurrencia.pdf)). Las plantillas probadas están en `00_Chuleta/plantillas/`.
> La carpeta `00_` no es un ejercicio del aula.

## Organización: numerada en el orden del aula, una subcarpeta por mecanismo

El prefijo `01_`…`11_` sigue el orden de arriba abajo de la sección
«Programación multihilo» del aula (comprobado con sesión autenticada el
2026-11-28), según la primera actividad de cada ejercicio. Los tres extras
`04`–`06` vienen juntos en el ZIP «Ejercicios extra» y se ordenan por su código.
La columna «Código» es la numeración del propio profesor (`02e03`…); Herrería y
Pizzería solo indican «4º» en su imagen, y los ejemplos no llevan número.

```text
UT02/
├── NN_<Ejercicio>/
│   ├── README.md        orden, código, actividades del aula, versiones y autoría
│   ├── Enunciado.md     (y imagenes/ si el aula lo publicó como imagen)
│   ├── Lock/
│   ├── Semaforos/
│   ├── Synchronized/
│   └── Sin_sincronizar/ solo si alguna versión no usa ningún mecanismo
```

Solo existen las subcarpetas con alguna versión. Los proyectos se han movido
completos y **sin cambiar ningún archivo interno**. Mapas de rutas:
[agrupación](../../documentacion/traslados-ut02-ejercicios-20261128.json) y
[numeración](../../documentacion/traslados-ut02-numeracion-20261128.json).
«Aula» significa copia literal del profesor, no solución perfecta.

| N.º | Ejercicio | Código | Sin sincronizar | `Lock` | Semáforos | `synchronized` |
|---|---|---|---|---|---|---|
| 01 | [Estados de un hilo](01_Estados_de_hilos/README.md) | ejemplo, sin número | [aula](01_Estados_de_hilos/Sin_sincronizar/Estados_de_hilos-aula/README.md) | — | — | — |
| 02 | [Heladería](02_Heladeria/README.md) | `02e03` | — | [tuyo](02_Heladeria/Lock/Heladería/README.md) · [aula](02_Heladeria/Lock/Heladería-solucion-aula/README.md) | — | [aula](02_Heladeria/Synchronized/Heladería-solucion-aula-synchronized/README.md) · [añadida](02_Heladeria/Synchronized/Heladería-solucion-anadida/README.md) |
| 03 | [Gallinas, pulardas, hurracas y buitres](03_Gallinas_y_Buitres/README.md) | `02e05` | — | [tuyo](03_Gallinas_y_Buitres/Lock/Gallinas_y_Buitres/README.md) · [aula](03_Gallinas_y_Buitres/Lock/Gallinas_y_Buitres-solucion-aula/README.md) | [tuyo](03_Gallinas_y_Buitres/Semaforos/Gallinas_y_Buitres_con_Semaforos/README.md) · [aula](03_Gallinas_y_Buitres/Semaforos/Gallinas_y_Buitres-solucion-aula-semaforos/README.md) | — |
| 04 | [Tuercas y tornillos — extra](04_Tuercas_y_tornillos/README.md) | `02e06` | — | — | [añadida](04_Tuercas_y_tornillos/Semaforos/Tuercas_y_tornillos-solucion-anadida/README.md) | — |
| 05 | [ZampaBombones — extra](05_ZampaBombones/README.md) | `02e11` | — | — | — | [añadida](05_ZampaBombones/Synchronized/ZampaBombones-solucion-anadida/README.md) |
| 06 | [Sopa de letras — extra](06_Sopa_de_letras/README.md) | `02e17` | — | — | — | [añadida](06_Sopa_de_letras/Synchronized/Sopa_de_letras-solucion-anadida/README.md) |
| 07 | [Cafetería](07_Cafeteria/README.md) | `02e13` | — | — | — | [añadida](07_Cafeteria/Synchronized/Cafeteria-solucion-anadida/README.md) |
| 08 | [Contador y condición de carrera](08_Contador/README.md) | ejemplo, sin número | [aula](08_Contador/Sin_sincronizar/Hilos-base-aula/README.md) | [tuyo](08_Contador/Lock/Ejercicio_2_Hilos_Ejemplo/README.md) | — | [aula](08_Contador/Synchronized/Synchronized_estatico-aula/README.md) · comparativa: [añadida](08_Contador/Comparativa_Lock_Semaforos_Synchronized/Contadores-solucion-anadida/README.md) |
| 09 | [Herrería](09_Herreria/README.md) | «4º» en la imagen | — | — | [tuyo](09_Herreria/Semaforos/Herreria/README.md) · [aula](09_Herreria/Semaforos/Herreria-solucion-aula-semaforos/README.md) | — |
| 10 | [Sinc y wait](10_Sinc_y_wait/README.md) | ejemplo, sin número | — | — | — | [aula](10_Sinc_y_wait/Synchronized/Synchronized_y_wait-aula/README.md) |
| 11 | [Pizzería](11_Pizzeria/README.md) | «4º» en la imagen | [tuyo](11_Pizzeria/Sin_sincronizar/Pizzeria/README.md) | — | — | [añadida](11_Pizzeria/Synchronized/Pizzeria-solucion-anadida/README.md) |

El mecanismo se ha clasificado leyendo el código, no el nombre de la carpeta. Casos
mixtos: Tuercas usa `Semaphore` para la capacidad y un `ReentrantLock` para la
contabilidad; las soluciones del aula con semáforos o `synchronized` conservan
`import` y comentarios de `ReentrantLock` sin usarlo. La Pizzería propia aún no
sincroniza nada, por eso está en `Sin_sincronizar/`.

## Ejemplos del aula

- [Estados de hilos](01_Estados_de_hilos/Sin_sincronizar/Estados_de_hilos-aula/README.md): dos puntos de entrada independientes.
- [Ejemplo base original](08_Contador/Sin_sincronizar/Hilos-base-aula/README.md): crea hilos indefinidamente;
  se conserva para analizar el fallo, **no ejecutarlo sin límite**.
- [Sinc y wait](10_Sinc_y_wait/Synchronized/Synchronized_y_wait-aula/README.md): productor-consumidor de un hueco
  con `wait()`/`notify()`; main infinito.
- [`synchronized` a nivel de clase](08_Contador/Synchronized/Synchronized_estatico-aula/README.md): monitor
  `ClaseA.class` para un contador estático; main infinito.
- [Revisión de tus proyectos](REVISION-PROYECTOS.md): decisiones y problemas concretos,
  sin aplicar correcciones sobre tus archivos.

## Elegir qué contrastar

- **`Lock`:** el contador añadido muestra `lock()` y `unlock()` en `finally`;
  Gallinas conserva tu diseño con `Condition` para analizar espera y cierre.
- **`Semaphore`:** el contador añadido usa un permiso como exclusión; Tuercas
  reserva capacidad antes de fabricar. Un permiso de capacidad no es un mutex.
- **`synchronized`:** Heladería, Cafetería, ZampaBombones y Sopa separan estado,
  condición de espera, notificación y fin natural.

Las soluciones añadidas usan JDK 17, sin dependencias. No se mezclan clases de
proyectos diferentes en una compilación. La salida intermedia puede variar:
se comprueban **invariantes y finalización**, no el orden exacto entre hilos.
Las variantes históricas con `interrupt()` siguen documentadas en los enunciados;
no están implementadas como si fueran el diseño recomendado del examen actual.

## Comprobaciones reproducibles

Desde la raíz del repositorio:

```bash
python herramientas/comprobar_ut02.py --repeticiones 20
```

Última pasada: seis referencias añadidas, **120 ejecuciones correctas** en Linux
con JDK 25.0.5 y compilación `--release 17`. En Heladería se prueba también
capacidad 1; los otros casos parametrizados usan semillas 0–19. Las fuentes
previas se comparan por SHA-256 tras el traslado: 388 archivos idénticos, sin
cambios dentro de los proyectos. Evidencia en `../../documentacion/`:
`ut02-ejecuciones-20261128.json` y `ut02-integridad-20261128.json`.

Pasada actual con la Pizzería añadida: siete referencias, **140 ejecuciones
correctas** (`ut02-actualizacion-ejecuciones-20261128.json`).

Las soluciones originales de Heladería y Gallinas terminan con código cero en
la ejecución registrada; sus mensajes de despedida en stderr son normales.
Eso no elimina los defectos latentes descritos. Los ejemplos infinitos no se
ejecutan y tus intentos solo se compilan, sin aplicar correcciones.

Los cinco proyectos docentes nuevos se comprueban con
`python herramientas/comprobar_originales_nuevos_ut02.py --largos`
(evidencia `ut02-originales-nuevos-20261128.json`): todos compilan con
`--release 17`; los main de Herrería y Gallinas solo semáforos terminan con
código cero en esa pasada; Sinc y wait, `synchronized` estático y Heladería
`synchronized` tienen main infinito y solo se probaron sus clases con arneses
finitos. Ninguna de estas pruebas demuestra ausencia de defectos.

## Procedencia y límites

Recursos del aula: descarga del 2026-10-28 y contraste autenticado del
2026-11-28 (repositorio central, `recursos/aula-20261128/`). La teoría HTML de
UT2 no cambió; se añadieron los enunciados de Herrería y Pizzería y cinco
proyectos docentes. Las carpetas `*-aula*` son del profesor; las `*-anadida`
son elaboración añadida. El foro anuncia RA2 (programación multihilo) para el
**lunes 30 de noviembre de 2026**; el formato concreto no está confirmado.
