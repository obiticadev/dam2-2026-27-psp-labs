# Heladería con synchronized — Código del aula

Descargado con Playwright el 2026-11-28, actividad 223937. Código original sin modificaciones.

## Modelo y pasos

Cinco heladeros finitos y diez niños sobre una `Nevera` de 25. El monitor integra pila y esperas con `while`, `wait()` y `notifyAll()`.

Los heladeros fabrican de 1 a 10 helados, esperan de 1 a 5 s y llaman a `meterHelado()`. Los niños retiran mediante `sacarHelado()` y repiten indefinidamente. Las operaciones del monitor esperan con `while` y notifican tras cambiar la pila.

## Lectura crítica

El monitor protege correctamente la condición de capacidad y vacío de una única nevera. Pero falta un estado de productores activos o cierre: los niños tienen `while(true)` y cuando se acaba la producción quedan esperando para siempre. No es la referencia de cierre natural. `Helado` elige solo tres de los cinco sabores por usar `Math.random()*3`. Se conserva el original y se contrasta con la solución añadida que sí termina.

## Entrada y ejecución

JDK 17+, UTF-8, sin dependencias. Compilar todos los `.java` de `src/` a un directorio temporal y ejecutar `helado.Iniciador`. Mantener separado de otras soluciones con el mismo paquete. **No lanzar sin límite los main infinitos**: Sinc y wait, sync a nivel de clase y Heladería con sync no tienen final natural.

## Comprobación

Compilación: correcta con `javac --release 17` (OpenJDK 25.0.5, Linux, 2026-11-28). **Main no ejecutado** (`Iniciador` lanza niños sin final natural). Arnés finito con las clases originales: un hilo mete 40 `Helado` en la `Nevera` y otro los saca. Resultado: 40 líneas «SOy el niño y he sacado el helado …» y `FIN_TEST: 40 helados transferidos`, código 0, sin stderr. Prueba el monitor con un productor y un consumidor, no el cierre del programa completo.

Las pruebas de los originales están en `documentacion/ut02-originales-nuevos-20261128.json`, desde la raíz del laboratorio. Las pruebas finitas de clases no se presentan como ejecución completa del main. No se atribuye corrección por compilar o por terminar una vez.
