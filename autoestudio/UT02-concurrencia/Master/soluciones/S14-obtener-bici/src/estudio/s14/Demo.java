package estudio.s14;

import java.util.concurrent.Semaphore;

/** 8 usuarios, 3 bicis y 2 patinetes. La estación cierra al cabo de 1 segundo. */
public class Demo {
    public static void main(String[] args) throws InterruptedException {
        int n = 9; // 8 usuarios + quien cierra
        Cierre cierre = new Cierre(new Semaphore(n), n);
        Estacion estacion = new Estacion(3, new Semaphore(n), n, cierre, new Patinetes(2, new Semaphore(1)));
        for (int i = 1; i <= 8; i++) {
            int id = i;
            new Thread(() -> System.out.println("Usuario " + id + ": " + estacion.obtenerBici())).start();
        }
        Thread.sleep(1000);
        cierre.cerrar();
        System.out.println("Estación cerrada");
    }
}
