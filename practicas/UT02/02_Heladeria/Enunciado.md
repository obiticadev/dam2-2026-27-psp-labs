# Enunciado del aula — Heladería

Transcripción conservada de la descarga del 2026-10-28. No es un enunciado nuevo.

## 02e03 Heladería

*Archivo: `02e03_Heladería(3) (2).pdf`. Solución del aula: [Heladeria2627](<../../../../dam2-2026-27/04-programacion-servicios-procesos/recursos/edicion-20261028/UT2/05 - Código y soluciones de hilos.md#heladeria2627--solución-de-la-heladería>).*

En una heladería se elaboran helados que colocan en una nevera isoterma que contiene hasta 25 unidades.

Los helados estás etiquetados con un sabor y un precio. Los sabores son: naranja, limón, almendra, nata y chocolate. Los precios varían en el rango (0.45, …, 3 ) €.

Los heladeros elaboran un helado , lo dejan en la nevera y esperan ( 1 .. 5 ) segundos . Si la nevera está llena los heladeros esperan.

Los niños están encantados con los helados, cogen un helado de la nevera, hacen eco del sabor y del precio del helado , esperan ( 1..5 ) segundos y cogen otro helado. Si la nevera está vacía esperan.

En la heladería hay cinco heladeros y diez niños.

Los heladeros elaboran un número aleatorio de helados y se marchan.

Los niños se van de la heladería cuando todos los heladeros se han marchado y no hay helados en la nevera.

**Versión 1.** Al correr esta versión comprobaréis que la aplicación nunca acaba la ejecución . Buscad una explicación.

**Versión 2 .** Modificad el código para que el número de helados fabricados por los heladeros sea el mismo que el de helados consumidos por los niños . Corred la aplicación , observad lo que ocurre y explicad porqué.

**Versión 3.** Modificad el código de main , niños y heladeros para que transcurrido un tiempo de espera , main interrumpa a todos los hilos. Corred la aplicación , observad lo que ocurre y explicad porqué.

