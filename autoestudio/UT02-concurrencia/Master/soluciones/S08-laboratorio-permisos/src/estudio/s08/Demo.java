package estudio.s08;

import java.util.concurrent.Semaphore;

/** 3 lavadoras; 4 clientes normales y 2 con edredón. Mira si al final quedan 3 libres. */
public class Demo {
    public static void main(String[] args) throws InterruptedException {
        Semaphore lavadoras = new Semaphore(3);
        Lavanderia l = new Lavanderia(lavadoras);
        Thread[] hilos = new Thread[6];
        for (int i = 0; i < hilos.length; i++) {
            boolean edredon = i >= 4;
            int id = i + 1;
            hilos[i] = new Thread(() -> System.out.println("Cliente " + id + (edredon ? " (edredón): " : ": ")
                    + (edredon ? l.lavarEdredon() : l.lavar())));
            hilos[i].start();
        }
        for (Thread h : hilos) {
            h.join();
        }
        System.out.println("Lavadoras libres al cerrar: " + lavadoras.availablePermits() + " de 3");
    }
}
