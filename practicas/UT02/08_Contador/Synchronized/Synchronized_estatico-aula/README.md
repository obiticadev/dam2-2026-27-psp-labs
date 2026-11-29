# Sync a nivel de clase — Código del aula

Descargado con Playwright el 2026-11-28, actividad 223175. Código original sin modificaciones.

## Modelo y pasos

`ClaseA.valor` es estático. Los dos tipos de trabajador utilizan el mismo monitor: `ClaseA.class`.

`ClaseA.run()` incrementa; `ClaseB.run()` decrementa. Ambos protegen la operación completa mediante `synchronized (ClaseA.class)`. `Sync` crea parejas de hilos sin límite.

## Lectura crítica

El cierre elegido para el estado estático es coherente y compartido por ambos trabajadores. El problema de ejecución está en `Sync.main()`: crea hilos indefinidamente y puede agotar recursos. No se ejecuta ese main; la prueba finita usa las clases originales sin modificarlas.

## Entrada y ejecución

JDK 17+, UTF-8, sin dependencias. Compilar todos los `.java` de `src/` a un directorio temporal y ejecutar `sync.Sync`. Mantener separado de otras soluciones con el mismo paquete. **No lanzar sin límite los main infinitos**: Sinc y wait, sync a nivel de clase y Heladería con sync no tienen final natural.

## Comprobación

Compilación: correcta con `javac --release 17` (OpenJDK 25.0.5, Linux, 2026-11-28). **Main no ejecutado** (`Sync` es infinito). Arnés finito: ocho hilos (cuatro `ClaseA`, cuatro `ClaseB`) ejecutan cada uno 100 veces `run()`. Resultado: 800 líneas «valor n» y valor final `0` (`FIN_TEST: 800 operaciones, valor=0`, código 0). Es coherente con que ambos tipos usen el monitor `ClaseA.class`, pero una pasada no demuestra ausencia de carreras.

Las pruebas de los originales están en `documentacion/ut02-originales-nuevos-20261128.json`, desde la raíz del laboratorio. Las pruebas finitas de clases no se presentan como ejecución completa del main. No se atribuye corrección por compilar o por terminar una vez.
