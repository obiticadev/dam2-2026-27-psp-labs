# Enunciado del aula — Gallinas y Buitres

Transcripción conservada de la descarga del 2026-10-28. No es un enunciado nuevo.

## 02e05 Gallinas, pulardas, hurracas y buitres

*Archivo: `02e05_GallinasyBuitres (1).pdf`. Solución del aula: [GallinasBuitre202526](<../../../../dam2-2026-27/04-programacion-servicios-procesos/recursos/edicion-20261028/UT2/05 - Código y soluciones de hilos.md#gallinasbuitre202526--solución-de-gallinas-y-buitres>).*

Los huevos contienen un número y una string , cuando se ponen hay que dar valor a ambos. La string guardará el nombre del animal que lo ha puesto y el número es el peso del huevo .

La huevera contiene hasta 12 huevos.

La gallina pone un huevo, lo coloca en la huevera y espera un poco hasta poner otro huevo y colocarlo. Si la huevera está llena esperará. El peso del huevo de gallina varía entre 25 y 75 gramos. Entre huevo y huevo las gallinas esperan un ratito ( 1 segundo ).

Las pulardas ponen huevos igual que las gallinas . El huevo de pularda es más grande y el peso oscila entre 80 y 120 gramos. Entre huevo y huevo las pulardas esperan un ratito el doble de largo que las gallinas ( 2 segundos ).

Los buitres cogerán un huevo, si hay ; sino esperarán . El huevo cogido será roto y en una string concatenará el nombre del animal que lo ha puesto y en un número sumará el peso del huevo , acumulando el peso de todos los huevos comidos. Cuando el buitre haya comido más de 200 gramos de huevo , levanta el vuelo y se marcha ; haciendo eco de la string de animales y del peso de huevos comidos. Entre huevo y huevo , el bruitre descansa un poquito ( 1 segundo ) .

La hurraca actúa igual que el buitre, salvo que cuando coge un huevo se marcha.

El buitre es un animal que no se marcha hasta que llega el granjero y le manda un aviso o bien come 200 gramos de huevos .

El granjero es un poco despistado, echa una siesta ( 7 segundos ) y acude al gallinero , si hay buitres y hurracas los echa y las gallinas y pulardas las mete en el corral ( finalizan la ejecución con la ejecución del granjero )

En la granja hay un granjero , 5 pulardas, 10 gallinas, 2 buitres y 3 hurracas.

