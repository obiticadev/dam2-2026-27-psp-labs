package estudio.s16;

import java.util.concurrent.Semaphore;

/** 5 concursantes, 3 ollas; el concurso cierra a los 2 segundos. */
public class Demo {
    public static void main(String[] args) throws InterruptedException {
        int n = 6;
        Cierre cierre = new Cierre(new Semaphore(n), n);
        Cocina cocina = new Cocina(3, new Semaphore(n), n, cierre, s -> System.out.println("[registro] " + s));
        for (int i = 1; i <= 5; i++) {
            int id = i;
            new Thread(() -> System.out.println("Concursante " + id + ": " + cocina.obtenerOlla())).start();
        }
        Thread.sleep(2000);
        cierre.cerrar();
        System.out.println("Fin del concurso");
    }
}
