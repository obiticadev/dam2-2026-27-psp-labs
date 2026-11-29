# Sinc y wait — Código del aula

Descargado con Playwright el 2026-11-28, actividad 222934. Código original sin modificaciones.

## Modelo y pasos

Un `Almacen` compartido, un productor `HiloA` y un consumidor `HiloB`. El dato es una cadena con el contador del productor.

`WaitSync` crea un almacén y arranca ambos trabajadores. `añadir()` espera si la pila no está vacía; `sacar()` espera si está vacía. La modificación y la notificación ocurren dentro del monitor del almacén.

## Lectura crítica

Los trabajadores tienen `while (true)` y carecen de cierre. `wait()` está protegido por `if`, no `while`: un despertar espurio o más consumidores puede invalidar la condición. `notify()` no distingue qué tipo de hilo debe continuar. Además, `pila` es estática y pública, pero los monitores son de instancia: dos almacenes compartirían la pila sin compartir cierre. Las excepciones de interrupción se registran y el bucle sigue.

## Entrada y ejecución

JDK 17+, UTF-8, sin dependencias. Compilar todos los `.java` de `src/` a un directorio temporal y ejecutar `waitsync.WaitSync`. Mantener separado de otras soluciones con el mismo paquete. **No lanzar sin límite los main infinitos**: Sinc y wait, sync a nivel de clase y Heladería con sync no tienen final natural.

## Comprobación

Compilación: correcta con `javac --release 17` (OpenJDK 25.0.5, Linux, 2026-11-28). **Main no ejecutado** (`WaitSync` es infinito). Arnés finito con las clases originales: un `HiloA`-equivalente mete 20 cadenas en `Almacen` y otro hilo las saca. Resultado: se alternan «Soy hilo A y he metido :n» y «Soy hilo B y he sacado :n» de 0 a 19, la pila queda vacía y ambos hilos terminan en menos de 3 s (`FIN_TEST: 20 mensajes transferidos`, código 0, sin stderr).

Las pruebas de los originales están en `documentacion/ut02-originales-nuevos-20261128.json`, desde la raíz del laboratorio. Las pruebas finitas de clases no se presentan como ejecución completa del main. No se atribuye corrección por compilar o por terminar una vez.
