# Revisión de los proyectos conservados

[Índice UT02](README.md). Lectura técnica del 2026-11-28; no aplica cambios a tus
archivos. Compilación y ejecución, cuando se hagan, se registran por separado.
Una compilación correcta no prueba ausencia de carreras ni de interbloqueos.

## Contador de hilos

`ClaseA` y `ClaseB` sí usan el mismo `ReentrantLock` para la variable estática.
Falta asegurar `unlock()` con `finally`. `App` crea parejas de hilos sin límite;
no se ejecuta. La referencia añadida es finita y mide el resultado tras `join()`.

## Heladería

La nevera protege la lista con un cierre y los heladeros se cuentan con otro.
Hay un cierre **no atómico**: un niño puede ver vacía la nevera, otro hilo meter
el último helado y terminar, y después el niño ver cero heladeros. Esa decisión
usa dos instantes diferentes; incluso si normalmente queda otro niño, el diseño
no garantiza el vaciado final. Conviene contrastarlo con la referencia cuyo
estado y decisión de fin están bajo el mismo monitor.

`App` también lee `Heladero.numHeladeros` sin el cierre mientras los productores
ya pueden reducirlo. El número de productores debe fijarse antes de arrancar.
`sleep(Duration)` y `ArrayList.removeFirst()` requieren un JDK posterior a 17;
eso no se cambia en tu proyecto. Las pausas de reintento no son `wait()`.

Contrastes disponibles: [solución aula con `Lock`](02_Heladeria/Lock/Heladería-solucion-aula/README.md),
[solución aula con `synchronized`](02_Heladeria/Synchronized/Heladería-solucion-aula-synchronized/README.md)
(actividad 223937, main infinito) y [monitor finito añadido](02_Heladeria/Synchronized/Heladería-solucion-anadida/README.md).

## Gallinas y buitres con Lock

La huevera utiliza `Condition`, apropiada para esperar sin ocupar CPU. Pero
gallinas y pulardas llaman a `agregarHuevo()` **reteniendo `lockGranjero`**. Si
la huevera está llena, esperan soltando solo `lockHuevera`: el granjero no puede
adquirir su cierre para despertar, y los consumidores pueden quedar bloqueados
antes de seguir retirando. Es un interbloqueo posible por retener un cierre ajeno.

Tras `cerrar()`, `retirarHuevo()` hace `pop()` aunque la pila pueda estar vacía:
puede lanzar `NoSuchElementException`. El cierre debe comprobar vacío y devolver
fin antes de retirar. La lectura de `despierto` tampoco se sincroniza dentro de
su getter; depende de que todos los llamantes tengan el cierre externo.

## Gallinas y buitres con semáforos

Contraste disponible: [solución del aula solo con semáforos](03_Gallinas_y_Buitres/Semaforos/Gallinas_y_Buitres-solucion-aula-semaforos/README.md)
(actividad 223192), también con defectos documentados.

Tu adaptación sí comprueba `null` en consumidores. Se conserva íntegra.
En la huevera cada hilo toma un permiso para inspeccionar y trata de obtener
los otros 19 con `tryAcquire(19)`: evita esperar bloqueado por esos 19, pero
puede sufrir reintentos sin progreso y no vuelve a comprobar capacidad/vacío
**después** de obtener exclusión. La condición podría haber cambiado entre la
comprobación inicial y la adquisición completa.

Los permisos no están siempre liberados con `finally`; una interrupción o
excepción puede desequilibrarlos. Las pulardas usan 40–119 g, no 80–120 g.
Contrasta los invariantes de capacidad con la reserva de Tuercas y tornillos.

## Herrería

Es un esqueleto, no una práctica acabada: `App` solo imprime, `Herrero.run()`
lanza `UnsupportedOperationException` y `Guardianes.run()` está vacío.
`Ciclo` pasa a noche, pero no restablece el día en iteraciones posteriores.
En `CofreHerrero` hay caminos que no devuelven permisos y adquisiciones
escalonadas que pueden bloquear a varios escritores entre sí.

Actualización 2026-11-28: el enunciado ya se localizó en el aula (actividad
179982) y está en [enunciados/Herreria.md](09_Herreria/Enunciado.md). El profesor
publicó además una [solución solo con semáforos](09_Herreria/Semaforos/Herreria-solucion-aula-semaforos/README.md)
(actividad 223191), conservada aparte con sus defectos documentados. No se
rellenan tus clases: el diagnóstico anterior sigue valiendo para tu proyecto.

## Pizzería

`Main` carga y reparte ingredientes, pero no crea los cinco pizzeros ni los
diez clientes que describe su comentario; `Pizzero` está vacío. El frigorífico
no está sincronizado y expone su colección mutable. Hay requisitos parciales
en comentarios y una ampliación sobre horno en el README, no un enunciado
completo conservado del aula.

Actualización 2026-11-28: el enunciado real se localizó en el aula (actividad
222948) y está en [enunciados/Pizzeria.md](11_Pizzeria/Enunciado.md). No hay
solución del profesor. La [referencia añadida](11_Pizzeria/Synchronized/Pizzeria-solucion-anadida/README.md)
resuelve ese enunciado base (500 ingredientes, cinco pizzeros, diez clientes,
retirada individual, pizzas parciales y cierre a los 30 s) y declara sus
interpretaciones. La ampliación del horno de tu README no forma parte del
enunciado base y no se ha implementado. Tu proyecto sigue sin modificar.
