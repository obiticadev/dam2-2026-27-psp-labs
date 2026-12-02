# 08 · Ampliaciones de Java (fuera del recorrido de examen)

Tu profesor no usa estas herramientas en UT02: `volatile`, `interrupt()`, `Executor`,
`while(true)`/`break`/`continue` en hilos. Son **restricciones de la asignatura**, no
prohibiciones de Java. En proyectos reales se usan constantemente. Aquí solo se citan
para que las reconozcas.

| Herramienta | Para qué sirve | Por qué no está en el recorrido |
|---|---|---|
| `AtomicInteger`, `LongAdder` | contadores sin cerrojo | resolverían S01–S02 sin practicar semáforos |
| `ReentrantReadWriteLock` | lectores/escritor directamente | sustituiría el protocolo de N permisos |
| `Condition` (`lock.newCondition()`) | `wait`/`notify` con `Lock` | no se ha dado en clase |
| `BlockingQueue`, `ConcurrentHashMap` | colecciones ya sincronizadas | esconderían el mecanismo que se practica |
| `ExecutorService`, `CompletableFuture` | gestionar hilos y tareas | el profesor pide `new Thread(...).start()` |
| `volatile` | visibilidad de una variable sin exclusión | no sustituye a la exclusión en comprobar-y-actuar |
| `interrupt()` | pedir a un hilo que pare | el profesor quiere terminación natural por estado |

## Patrón E de la chuleta: contar huecos con semáforos

```java
Semaphore huecos = new Semaphore(MAX), items = new Semaphore(0), mutex = new Semaphore(1);
// productor: huecos.acquire(); mutex.acquire(); push; mutex.release(); items.release();
// consumidor: items.acquire(); mutex.acquire(); pop; mutex.release(); huecos.release();
```

Es el productor-consumidor clásico. Es correcto, pero en tu chuleta figura como **fuera
de examen**. Si lo usas fuera del examen, recuerda que los permisos de `items` los
libera un hilo distinto del que los adquiere: ahí el semáforo actúa como **señal**, no
como cerrojo.
