# Enunciado del aula — Cafeteria

Transcripción conservada de la descarga del 2026-10-28. No es un enunciado nuevo.

## 02e13 Cafetería

*Archivo: `02e13_cafeteria (2).pdf`. El aula no incluye solución.*

**Ejercicio1. Cafetería**

En una pequeña cafetería trabajan dos camareras ; venden bocadillos a los clientes. Utilizan una bandeja que caben 50 bocadillos . Junto a la bandeja hay una caja de recaudación. Ambos están compartidos conjuntamente ( evitamos dos recursos compartidos en el ejercicio ).

Los bocadillos pueden ser de jamón (1,5€) ; de bacon (1.0 €) o de salchichas (0,80 €).

Las camareras hacen y meten B bocadillos en la bandeja ( B número aleatorio entre 5 y 50 ) antes de abrir la cafetería.

La puerta de la cafetería se abre y entran N clientes ( N número aleatorio 10-70 ) todos al mismo tiempo , es la hora del recreo. ( N y B son números aleatorios , pueden ser iguales o distintos ).

Cada cliente se comporta así : demora ( 5-10 mseg ) , coge bocadillo , demora ( 5-10 mseg ) , paga ( incrementa la recaudación de la caja ) , demora ( 5-10 mseg ) y marcha por la puerta ( fin de ejecución ).

Si hay más clientes que bocadillos en la bandeja , las camareras harán los bocadillos necesarios para que todos los clientes coman bocadillo y esperarán a que no haya clientes. En ese momento hacen caja ( eco en pantalla de la recaudación diaria ) y finaliza la jornada ( fin de ejecución ).

**V2.**

Las camareras hacen y meten B bocadillos en la bandeja al mismo tiempo que entran N clientes . B será mayor o igual que N , ambos aleatorios .

Las camareras acabarán cuando hagan B bocadillos o cuando sean interrumpidas y no hacen caja.

Los clientes acabarán cuando marchen por la puerta o cuando sean interrumpidos.

Hay un administrador que transcurrido un tiempo ( 20 segundos ) interrumpe a clientes y camareras ; hace caja y calcula el importe de los bocadillos hechos sin vender .

