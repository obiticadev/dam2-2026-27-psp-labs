package estudio.s18;

import java.util.concurrent.Semaphore;

/** Mismo reparto que el Demo de S11, sin OCUPADO. Compara los tiempos. */
public class Demo {
    public static void main(String[] args) throws InterruptedException {
        DispensadorMutex d = new DispensadorMutex(4, 0, new Semaphore(1));
        long inicio = System.nanoTime();
        Thread[] hilos = new Thread[6];
        for (int i = 0; i < 6; i++) {
            boolean repone = i < 3;
            hilos[i] = new Thread(() -> {
                int hechos = 0;
                while (hechos < 20_000) {
                    if ((repone ? d.meter() : d.sacar()) == ResultadoOperacion.HECHO) {
                        hechos++;
                    }
                }
            });
            hilos[i].start();
        }
        for (Thread h : hilos) {
            h.join();
        }
        System.out.println("Unidades: " + d.leerUnidades() + " · " + (System.nanoTime() - inicio) / 1_000_000 + " ms");
    }
}
