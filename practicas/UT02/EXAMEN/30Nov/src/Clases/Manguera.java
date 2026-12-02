package Clases;

import java.time.Duration;
import java.util.Random;

public class Manguera {
    private final Random random = new Random();
    private final Tiempo tiempo;
    private boolean esUsada = false;

    public Manguera(Tiempo tiempo) {
        this.tiempo = tiempo;
    }

    public synchronized boolean cargarGlobo() {
        boolean cargada = false;
        tiempo.semaphoreTiempo.acquireUninterruptibly();
        while (!tiempo.gameOver && !cargada) {
            tiempo.semaphoreTiempo.release();
            if (!esUsada) {
                dormir(random.nextLong(1500, 3001));
                cargada = true;
                System.out.println("Globo cargado");
            } else {
                dormir(random.nextLong(2000));
                System.out.println("Esperando manguera...");
            }
            tiempo.semaphoreTiempo.acquireUninterruptibly();
        }
        tiempo.semaphoreTiempo.release();
        return cargada;
    }

    public void dormir(long ms) {
        try {
            Thread.sleep(Duration.ofSeconds(ms));
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

}
