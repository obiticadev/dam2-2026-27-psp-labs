# Enunciado del aula — ZampaBombones

Transcripción conservada de la descarga del 2026-10-28. No es un enunciado nuevo.

### 02e11 ZampaBombones

*Archivo: `02e11_ZampaBombones (1).pdf`. Encabezado: «DAM2. PSP. Curso 2014-15 · Tm2. Hilos . Java · 2014-11-21».*

**Ejercicio2. Una o varias clases. C02_...**

En Alcalá hay un zampa bombones que no cesa de comer bombones. En un rincón de la rinconada hay una pequeña bomboneria con dos chefs bomboneros.

Los chefs hacen bombones y los ponen en una bombonera si la bombonera está vacía; si está llena esperan a que la vacíe el zampa bombones. Los chefs hacen un número limitado de bombones (aleatorio entre 0 y 99) , si finalizan y la bombonera no está llena la marcan como si estuviera llena para que el zampa bombones la zampe.

El zampa bombones coge la bombonera llena y la vacía, entonces pueden llenarla los chefs. Esto lo hace indefinidamente y tiene una cuenta secreta para contabilizar los bombones zampados aunque no es revelada a nadie.

En la bombonera caben doce bombones. Permite meter bombones y sacar bombones. Cada vez que un chef o el zampa la usan escriben un mensaje con su nombre, indicando si sacan o meten un bombón. Sólo puede ser utilizada por uno, los demás han de esperar a que finalice. Los mensajes han de permitir verificar el uso sincronizado de la bombonera.

El bombón ha de tener un número único para identificarlo y un sabor. El número identificador lo proporcionará el chef bombonero y el sabor se tomará aleatoriamente de una lista (fresa, coco, cacao, frambuesa) y se guardará en una string. El chef primero identificará desde 100,.... y el chef segundo desde 200, …

**versión 2**

El zampa bombones acaba cuando los chefs han acabado y la bombonera está vacía.

- ¿ cómo ? Zampa sea hilo demonio , ….
- ¿ cuándo finaliza hilo main ?
  - Hilo main espera fin de hilos chef – join() –
  - Si la bombonera
    - está llena – espera pasiva –
    - está vacía – acaba – ¿zampa es demonio ?

**versión 3**

El zampa bombones acaba cuando los chefs han acabado y la bombonera está vacía , por interrupción de main .

