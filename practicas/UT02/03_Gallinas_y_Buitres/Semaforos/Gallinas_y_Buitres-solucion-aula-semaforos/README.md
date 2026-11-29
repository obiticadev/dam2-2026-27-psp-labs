# Gallinas solo semáforos — Código del aula

Descargado con Playwright el 2026-11-28, actividad 223192. Código original sin modificaciones.

## Modelo y pasos

Mismos actores y capacidad 12 del enunciado. Hay un semáforo de 20 permisos para la huevera y otro para el granjero; escribir requiere los 20 de la huevera.

Los animales toman un permiso para consultar y `Huevera` intenta obtener otros 19 para modificar. Si está llena o vacía, devuelve permisos, duerme 100 ms y vuelve a comprobar. El granjero pide sus 20 permisos después de 7 s y anuncia la salida.

## Lectura crítica

La comprobación de capacidad/vacío precede a la adquisición de exclusión completa y no se repite después: otro escritor puede cambiar el estado. `meterHuevo()` no reintenta ni informa al productor si `tryAcquire(19)` falla; el huevo puede perderse sin ser insertado. Los `release()` no están garantizados con `finally`. Las pulardas siguen generando 40–119 g en lugar de 80–120. Los consumidores nuevos sí comprueban `null`. Que una ejecución termine no demuestra que no existan carreras o pérdidas.

## Entrada y ejecución

JDK 17+, UTF-8, sin dependencias. Compilar todos los `.java` de `src/` a un directorio temporal y ejecutar `gallinasbuitre202526.GallinasBuitre202526`. Mantener separado de otras soluciones con el mismo paquete. **No lanzar sin límite los main infinitos**: Sinc y wait, sync a nivel de clase y Heladería con sync no tienen final natural.

## Comprobación

Compilación: correcta con `javac --release 17` (OpenJDK 25.0.5, Linux, 2026-11-28). **Main original ejecutado sin cambios**, con límite de 45 s: terminó solo, código 0, sin trazas de excepción. stderr contiene solo «SOY EL GRANJERO TODO EL MUNDO FUERA», el aviso normal del granjero. Salida registrada: 22 huevos metidos, 10 sacados por el registro de la huevera, tres hurracas que comen un huevo cada una y dos buitres que se marchan con 227 g y 252 g (superan 200 g porque la comprobación se hace después de comer). Una pasada no demuestra ausencia de interbloqueos ni de comprobaciones no atómicas.

Las pruebas de los originales están en `documentacion/ut02-originales-nuevos-20261128.json`, desde la raíz del laboratorio. Las pruebas finitas de clases no se presentan como ejecución completa del main. No se atribuye corrección por compilar o por terminar una vez.
