package estudio.s28;

import java.util.concurrent.Semaphore;

/** Cuidado: en la versión sin reparar, las pausas duran 1000 veces más de lo previsto. */
public class Demo {
    public static void main(String[] args) throws InterruptedException {
        int n = 6;
        Reloj reloj = new Reloj(new Semaphore(n), n);
        Lanzador l = new Lanzador(2, new Semaphore(n), n, reloj, new CanonNieve(reloj));
        for (int i = 1; i <= 4; i++) {
            int id = i;
            new Thread(() -> System.out.println("Niño " + id + ": " + l.obtenerBola())).start();
        }
        Thread.sleep(4000);
        reloj.terminar();
        System.out.println("Fin del juego. Bolas en el montón: " + l.bolas);
    }
}
