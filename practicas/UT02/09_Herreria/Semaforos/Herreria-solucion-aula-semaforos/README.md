# Herrería solo semáforos — Código del aula

Descargado con Playwright el 2026-11-28, actividad 223191. Código original sin modificaciones.

## Modelo y pasos

Dos herreros, un ladrón diurno, otro nocturno, ciclo día/noche y guardia. Cofre de 20 armas; semáforos distintos para cofre, fase y estado del guardia.

`Inicio` arranca ciclo, guardia, dos herreros y dos ladrones. El ciclo alterna fases de cinco segundos tres veces. Los herreros intentan introducir armas durante el día; el ladrón diurno retira una y el nocturno se lleva el cofre. Tras treinta segundos el guardia calcula los valores y devuelve armas.

## Lectura crítica

`Arma` usa `Math.random()*2`: nunca genera el martillo de índice 2. Las pausas de herreros son 100–299 ms, no 200–400; las del ladrón diurno 100–799, no 700–800. Las condiciones encadenadas pueden adquirir los dos permisos restantes y después fallar por fase o guardia, sin devolverlos. `retirarTodasArmas()` cambia el cofre sin el mismo protocolo. `devolverTodas()` hace `pop()` hasta llenar 20 sin comprobar que queden armas robadas: puede lanzar `EmptyStackException`. El guardia devuelve ambos cofres sin distinguir la condena y muestra el total diurno también en el mensaje del nocturno. No espera a la finalización de los ladrones antes de recorrer sus colecciones. Se conserva como solución docente con defectos, no como patrón corregido.

## Entrada y ejecución

JDK 17+, UTF-8, sin dependencias. Compilar todos los `.java` de `src/` a un directorio temporal y ejecutar `herreriasemaforosolo.Inicio`. Mantener separado de otras soluciones con el mismo paquete. **No lanzar sin límite los main infinitos**: Sinc y wait, sync a nivel de clase y Heladería con sync no tienen final natural.

## Comprobación

Compilación: correcta con `javac --release 17` (OpenJDK 25.0.5, Linux, 2026-11-28). **Main original ejecutado sin cambios**, con límite de 45 s: terminó solo, código 0, sin stderr ni trazas de excepción. Se observaron tres ciclos «Inicio del dia»/«Se hace de noche»; cada noche el ladrón cauto se llevó las 20 armas del cofre. Al final se imprimió «El ladron osado tiene un valor total robado de108Ejecutado» y la misma cifra, 108, para el cauto: coincide con el defecto de impresión descrito (el total diurno aparece también en el mensaje nocturno). «Se devolvieron todas las armas (las que caben)» aparece dos veces; en esta pasada `devolverTodas()` no lanzó `EmptyStackException`, lo que no elimina ese riesgo.

Las pruebas de los originales están en `documentacion/ut02-originales-nuevos-20261128.json`, desde la raíz del laboratorio. Las pruebas finitas de clases no se presentan como ejecución completa del main. No se atribuye corrección por compilar o por terminar una vez.
