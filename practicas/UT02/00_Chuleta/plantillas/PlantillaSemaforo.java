import java.util.Stack;
import java.util.concurrent.Semaphore;

// Plantilla semáforos al estilo del profesor (Gallinas/Herrería), con sus fallos corregidos.
// PERMISOS = nº de hilos que pueden usar el recurso a la vez. Leer: acquire(). Escribir: acquire(PERMISOS).
public class PlantillaSemaforo {                               // == Main.java
    static final int GALLINAS = 3, BUITRES = 2;
    static final int HILOS = GALLINAS + BUITRES;               // todos leen la bandera y usan la huevera

    public static void main(String[] args) throws InterruptedException {
        Granjero granjero = new Granjero(HILOS);
        Huevera huevera = new Huevera(HILOS);
        Thread[] hilos = new Thread[HILOS];
        for (int i = 0; i < GALLINAS; i++) hilos[i] = new Thread(new Gallina(granjero, huevera));
        for (int i = 0; i < BUITRES; i++) hilos[GALLINAS + i] = new Thread(new Buitre(granjero, huevera));
        for (Thread t : hilos) t.start();
        Thread g = new Thread(granjero); g.start();
        g.join(); for (Thread t : hilos) t.join();             // solo para comprobar el balance
        System.out.println("FIN: metidos=" + huevera.metidos + " sacados=" + huevera.sacados
                + " quedan=" + huevera.quedan() + " balance=" + (huevera.metidos == huevera.sacados + huevera.quedan()));
    }
    static void dormir(int ms) { try { Thread.sleep(ms); } catch (InterruptedException e) { } }
}

class Granjero implements Runnable {                           // == Granjero.java: la bandera de fin
    private final Semaphore semaforo;
    private final int permisos;
    private boolean dormido = true;
    Granjero(int permisos) { this.permisos = permisos; semaforo = new Semaphore(permisos); }

    boolean estaDormido() {                                    // LECTURA: 1 permiso, varios a la vez
        semaforo.acquireUninterruptibly();
        try { return dormido; } finally { semaforo.release(); }
    }
    public void run() {
        PlantillaSemaforo.dormir(300);
        semaforo.acquireUninterruptibly(permisos);             // ESCRITURA: todos los permisos de una vez
        try { dormido = false; } finally { semaforo.release(permisos); }
    }
}

class Huevera {                                                // == Huevera.java: el recurso compartido
    private static final int MAX = 4;
    private final Stack<Integer> pila = new Stack<>();
    private final Semaphore semaforo;
    private final int permisos;
    int metidos, sacados;                                      // se leen al final, tras join()
    Huevera(int permisos) { this.permisos = permisos; semaforo = new Semaphore(permisos); }

    boolean meter(int huevo) {                                 // leer con 1; ampliar a N solo si hay hueco
        boolean metido = false;
        semaforo.acquireUninterruptibly();                     // 1: leer
        if (pila.size() < MAX) {
            if (semaforo.tryAcquire(permisos - 1)) {           // tryAcquire: acquire aquí interbloquearía
                pila.push(huevo);
                metidos++;
                metido = true;
                semaforo.release(permisos - 1);
            }
        }
        semaforo.release();
        return metido;                                         // false: llena u ocupada, reintentar
    }
    Integer sacar() {
        Integer huevo = null;
        semaforo.acquireUninterruptibly();
        if (!pila.isEmpty()) {
            if (semaforo.tryAcquire(permisos - 1)) {
                huevo = pila.pop();
                sacados++;
                semaforo.release(permisos - 1);
            }
        }
        semaforo.release();
        return huevo;                                          // el que llama comprueba null
    }
    int quedan() { return pila.size(); }
}

class Gallina implements Runnable {                            // == Gallina.java
    private final Granjero granjero; private final Huevera huevera;
    Gallina(Granjero g, Huevera h) { granjero = g; huevera = h; }
    public void run() {
        while (granjero.estaDormido()) {                       // leer bandera, soltar, trabajar
            if (!huevera.meter(1)) PlantillaSemaforo.dormir(10); // llena: reintentar sin permisos
            PlantillaSemaforo.dormir(5);
        }
    }
}

class Buitre implements Runnable {                             // == Buitre.java
    private final Granjero granjero; private final Huevera huevera;
    Buitre(Granjero g, Huevera h) { granjero = g; huevera = h; }
    public void run() {
        while (granjero.estaDormido()) {
            Integer huevo = huevera.sacar();
            if (huevo == null) PlantillaSemaforo.dormir(10);   // vacía: reintentar
        }
    }
}
