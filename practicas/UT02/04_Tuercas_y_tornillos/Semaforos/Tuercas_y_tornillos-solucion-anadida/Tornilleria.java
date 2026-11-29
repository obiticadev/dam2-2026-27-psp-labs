import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;

/** Reserva de espacio antes de fabricar; caja de 25 blísteres de 100 piezas. */
public class Tornilleria {
    record Blister(String tipo, int centimos, int diametro, int longitud, List<Integer> piezas) { }
    static class Caja {
        final Semaphore huecos = new Semaphore(25);
        final ReentrantLock cierre = new ReentrantLock();
        final List<Blister> blisters = new ArrayList<>();
        int siguiente;
        int identificador() {
            cierre.lock();
            try { return ++siguiente; }
            finally { cierre.unlock(); }
        }
        void guardar(Blister blister) {
            cierre.lock();
            try { blisters.add(blister); }
            finally { cierre.unlock(); }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Caja caja = new Caja();
        CountDownLatch fin = new CountDownLatch(5);
        List<Thread> obreros = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            int numero = i;
            obreros.add(new Thread(() -> {
                int hechos = 0;
                java.util.Random azar = new java.util.Random(numero);
                try {
                    // El permiso reserva un lugar que no se devuelve: no se retiran blísteres.
                    while (caja.huecos.tryAcquire()) {
                        List<Integer> piezas = new ArrayList<>();
                        for (int p = 0; p < 100; p++) piezas.add(caja.identificador());
                        Thread.sleep(azar.nextInt(3));
                        caja.guardar(new Blister(numero % 2 == 0 ? "tuerca" : "tornillo",
                                100 + numero * 25, 6 + numero, 20 + numero, piezas));
                        hechos++;
                    }
                    System.out.println("Tornillero-" + numero + ": " + hechos + " blísteres");
                } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                finally { fin.countDown(); }
            }));
        }
        Thread contable = new Thread(() -> {
            try {
                fin.await(); // No basta con que no queden permisos: pueden estar fabricando.
                HashSet<Integer> ids = new HashSet<>();
                int total = 0;
                for (Blister blister : caja.blisters) {
                    if (blister.piezas().size() != 100) throw new AssertionError("Blíster incompleto");
                    ids.addAll(blister.piezas());
                    total += blister.centimos(); // Precio del blíster, supuesto explícito.
                }
                if (caja.blisters.size() != 25 || ids.size() != 2500 || caja.siguiente != 2500)
                    throw new AssertionError("Capacidad o identificadores");
                System.out.println("Blísteres=25; piezas=2500; importe=" + total + " céntimos");
            } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }, "Contable");
        contable.start();
        for (Thread hilo : obreros) hilo.start();
        contable.join();
        for (Thread hilo : obreros) hilo.join();
        System.out.println("FIN: main después del contable");
    }
}
