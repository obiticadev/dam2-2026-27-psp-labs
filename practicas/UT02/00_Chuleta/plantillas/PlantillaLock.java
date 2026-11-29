import java.util.Stack;
import java.util.concurrent.locks.ReentrantLock;

// Plantilla Lock: 2 productores x 10 datos, 3 consumidores, almacén de 5, fin natural.
// Cada clase iría en su propio archivo, como hace el profesor (Main, Recurso, Actores).
public class PlantillaLock {                                   // == Main.java
    public static void main(String[] args) throws InterruptedException {
        int productores = 2, consumidores = 3;
        Almacen almacen = new Almacen(productores);            // nº de productores fijado ANTES de arrancar
        Thread[] hilos = new Thread[productores + consumidores];
        for (int i = 0; i < productores; i++) hilos[i] = new Thread(new Productor(i, almacen));
        for (int i = 0; i < consumidores; i++) hilos[productores + i] = new Thread(new Consumidor(i, almacen));
        for (Thread t : hilos) t.start();                      // start(), nunca run()
        for (Thread t : hilos) t.join();                       // solo para comprobar el balance al final
        System.out.println("FIN: sacados=" + almacen.getSacados() + " de 20");
    }
    static void dormir(int ms) { try { Thread.sleep(ms); } catch (InterruptedException e) { } }
}

class Almacen {                                                // == Almacen.java: el recurso compartido
    static final Integer FIN = -1;
    private static final int MAX = 5;
    private final Stack<Integer> pila = new Stack<>();
    private final ReentrantLock lock = new ReentrantLock();    // un lock por recurso compartido
    private int productoresVivos, sacados;

    Almacen(int productores) { productoresVivos = productores; }

    boolean meter(int dato) {
        lock.lock();
        try {
            if (pila.size() >= MAX) return false;              // lleno: el productor reintenta fuera
            pila.push(dato);
            return true;
        } finally { lock.unlock(); }                           // unlock garantizado
    }

    Integer sacar() {                                          // dato, null (reintentar) o FIN
        lock.lock();
        try {
            if (!pila.isEmpty()) { sacados++; return pila.pop(); }
            return productoresVivos == 0 ? FIN : null;         // decisión de fin con el MISMO lock
        } finally { lock.unlock(); }
    }

    void productorTermina() { lock.lock(); try { productoresVivos--; } finally { lock.unlock(); } }
    int getSacados() { lock.lock(); try { return sacados; } finally { lock.unlock(); } }
}

class Productor implements Runnable {                          // == Productor.java
    private final int id; private final Almacen almacen;
    Productor(int id, Almacen almacen) { this.id = id; this.almacen = almacen; }
    public void run() {
        for (int i = 1; i <= 10; i++) {
            while (!almacen.meter(i)) PlantillaLock.dormir(20); // espera SIN tener el lock
            PlantillaLock.dormir(5);
        }
        almacen.productorTermina();
    }
}

class Consumidor implements Runnable {                         // == Consumidor.java
    private final int id; private final Almacen almacen;
    Consumidor(int id, Almacen almacen) { this.id = id; this.almacen = almacen; }
    public void run() {
        boolean fin = false;
        while (!fin) {                                         // salida natural, sin break
            Integer dato = almacen.sacar();
            if (dato == Almacen.FIN) {
                fin = true;
            } else if (dato == null) {
                PlantillaLock.dormir(20);                      // vacío, pero aún hay productores
            }
        }
    }
}
