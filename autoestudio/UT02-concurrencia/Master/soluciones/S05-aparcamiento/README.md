# Solución razonada S05 · Aparcamiento

```java
public void entrar()      { plazas.acquireUninterruptibly(); }
public void salir()       { plazas.release(); }
public int plazasLibres() { return plazas.availablePermits(); }
```

## Razonamiento

- Un semáforo **no pertenece** a ningún hilo y no comprueba quién libera. Si alguien
  llama a `salir()` sin haber entrado, aparece una plaza que no existe. Es el mutante
  `salir-libera-dos`: el semáforo acaba con más permisos de los iniciales.
- **Capacidad frente a exclusión.** Aquí el permiso se retiene mientras dura la visita,
  y eso es el objetivo. En S01 retenerlo más de lo imprescindible bloqueaba a todos.
- `availablePermits()` es una foto instantánea: entre leerla y actuar puede cambiar.
  Úsala para informar, nunca para decidir.

## ¿Y si hay que contar los coches?

Un contador `dentro++` modificado por varios coches a la vez **necesita exclusión
aparte**: el semáforo de plazas deja pasar a 3 a la vez. Es S07.
