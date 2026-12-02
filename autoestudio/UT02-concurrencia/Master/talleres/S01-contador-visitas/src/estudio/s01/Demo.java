package estudio.s01;

import java.util.concurrent.Semaphore;

/** Pulsa Run: compara el contador sin proteger con tu versión protegida. */
public class Demo {
    static final int HILOS = 4;
    static final int VECES = 100_000;

    public static void main(String[] args) throws InterruptedException {
        Contador sinProteger = new Contador(new Semaphore(1));
        lanzar(sinProteger::registrarSinProteger);
        System.out.println("Sin proteger: " + sinProteger.visitas + " de " + HILOS * VECES);

        Contador protegido = new Contador(new Semaphore(1));
        lanzar(protegido::registrarVisita);
        System.out.println("Con semáforo: " + protegido.leerVisitas() + " de " + HILOS * VECES);
    }

    static void lanzar(Runnable accion) throws InterruptedException {
        Thread[] hilos = new Thread[HILOS];
        for (int i = 0; i < HILOS; i++) {
            hilos[i] = new Thread(() -> {
                for (int j = 0; j < VECES; j++) {
                    accion.run();
                }
            });
            hilos[i].start();
        }
        for (Thread h : hilos) {
            h.join(); // solo para leer el resultado al final
        }
    }
}
