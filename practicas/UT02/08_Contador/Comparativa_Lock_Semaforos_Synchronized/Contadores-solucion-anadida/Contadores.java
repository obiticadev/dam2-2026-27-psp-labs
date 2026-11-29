import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;

/** Elaboración añadida: mismo trabajo protegido con tres mecanismos distintos. */
public class Contadores {
    interface Contador {
        void sumar() throws InterruptedException;
        int valor(); // Solo se consulta después de unir todos los hilos.
    }

    static class ConLock implements Contador {
        private int numero;
        private final ReentrantLock cierre = new ReentrantLock();
        public void sumar() {
            cierre.lock();
            try { numero++; }
            finally { cierre.unlock(); }
        }
        public int valor() { return numero; }
    }

    static class ConSemaforo implements Contador {
        private int numero;
        private final Semaphore permiso = new Semaphore(1);
        public void sumar() throws InterruptedException {
            permiso.acquire(); // El finally empieza SOLO si se adquirió.
            try { numero++; }
            finally { permiso.release(); }
        }
        public int valor() { return numero; }
    }

    static class ConMonitor implements Contador {
        private int numero;
        public synchronized void sumar() { numero++; }
        public int valor() { return numero; }
    }

    public static void main(String[] args) throws InterruptedException {
        String[] nombres = {"Lock", "Semaphore", "synchronized"};
        Contador[] casos = {new ConLock(), new ConSemaforo(), new ConMonitor()};
        for (int caso = 0; caso < casos.length; caso++) {
            Contador contador = casos[caso];
            List<Thread> hilos = new ArrayList<>();
            for (int i = 0; i < 8; i++) {
                hilos.add(new Thread(() -> {
                    try {
                        for (int n = 0; n < 10_000; n++) contador.sumar();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }));
            }
            for (Thread hilo : hilos) hilo.start();
            for (Thread hilo : hilos) hilo.join();
            if (contador.valor() != 80_000) throw new AssertionError("Actualización perdida");
            System.out.println(nombres[caso] + ": " + contador.valor());
        }
    }
}
