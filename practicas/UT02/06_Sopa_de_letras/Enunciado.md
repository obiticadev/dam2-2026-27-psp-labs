# Enunciado del aula — Sopa de letras

Transcripción conservada de la descarga del 2026-10-28. No es un enunciado nuevo.

### 02e17 Sopa de letras

*Archivo: `02e17_sopaDeLetras (3).pdf`.*

**02e17 Sopa de letras . Varias clases.**

En un sistema hay tres hilos , dos generan letras (a .. z ) aleatoriamente y las ponen en un recurso compartido , cuando lo llenan paran ; el tercer hilo busca una combinación de letras en el recurso compartido , si no la encuentra vacía el recurso compartido y lo deja para que sea llenado por los otros hilos ; si encuentra la combinación , avisa a los otros hilos para que acaben y él también acaba .

El recurso compartido contiene dos letras .

La combinación buscada es el par (az) .

Dos versiones :

- v1) Con el método interrupt() .
- v2) No puede utilizarse el método interrupt() .
