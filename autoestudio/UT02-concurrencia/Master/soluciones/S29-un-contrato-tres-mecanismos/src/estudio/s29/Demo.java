package estudio.s29;

import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;

/** La misma simulación contra las tres implementaciones. */
public class Demo {
    public static void main(String[] args) throws InterruptedException {
        Vestuario[] vs = {new VestuarioSemaforo(3, new Semaphore(7), 7), new VestuarioLock(3, new ReentrantLock()),
                new VestuarioMonitor(3)};
        for (Vestuario v : vs) {
            Thread[] h = new Thread[6];
            for (int i = 0; i < h.length; i++) {
                h[i] = new Thread(() -> {
                    for (int r = 0; r < 1000; r++) {
                        if (v.ocupar() == ResultadoTaquilla.ASIGNADA) {
                            v.liberar();
                        }
                    }
                });
                h[i].start();
            }
            for (Thread t : h) {
                t.join();
            }
            System.out.println(v.getClass().getSimpleName() + ": libres al final = " + v.libres() + " (debe ser 3)");
        }
    }
}
