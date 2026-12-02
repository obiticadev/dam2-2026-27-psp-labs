package estudio.s30;

import java.util.concurrent.Semaphore;

public class Demo {
    public static void main(String[] args) throws InterruptedException {
        int n = 8;
        Rocodromo r = new Rocodromo(2, 2, new Semaphore(n), new Semaphore(n), new Semaphore(1), n);
        for (int i = 1; i <= 6; i++) {
            int id = i;
            new Thread(() -> System.out.println("Escalador " + id + ": " + r.obtenerActividad())).start();
        }
        Thread.sleep(3000);
        r.cerrar();
        System.out.println("Cerrado. Cuerdas en el almacén: " + r.cuerdas);
    }
}
