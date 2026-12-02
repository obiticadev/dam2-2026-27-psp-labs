package estudio.s27;

import java.util.Random;
import java.util.concurrent.Semaphore;

/** 8 esquiadores; 3 pares de esquís, 2 de raquetas; cierra a los 600 ms. */
public class Demo {
    public static void main(String[] args) throws InterruptedException {
        int n = 9;
        EstacionEsqui e = new EstacionEsqui(3, 2, new Semaphore(n), new Semaphore(n), new Semaphore(n), new Semaphore(1), n);
        for (int i = 1; i <= 8; i++) {
            int id = i;
            new Thread(() -> {
                ResultadoEsqui r = e.obtenerEquipo();
                System.out.println("Esquiador " + id + ": " + r);
                if (r != ResultadoEsqui.CERRADA) {
                    e.registrarPuntuacion(new Random().nextInt(100));
                }
            }).start();
        }
        Thread.sleep(600);
        e.cerrar();
        Thread.sleep(200);
        System.out.println("Récord: " + e.record);
    }
}
