package Clases;

import java.time.Duration;
import java.util.concurrent.Semaphore;

public class Tiempo implements Runnable {
    private final int MAX_TIME = 20;
    private final int MAX_PERMISSIONS = 10;
    private int puntuacionGanadora = 0;
    Semaphore semaphoreTiempo = new Semaphore(MAX_PERMISSIONS);
    boolean gameOver = false;

    public Tiempo() {
    }

    public void agregarPuntuacion(int puntuacion) {
        boolean repetir;
        do {
            repetir = false;
            semaphoreTiempo.acquireUninterruptibly();
            try {
                if (puntuacionGanadora < puntuacion) {
                    if (semaphoreTiempo.tryAcquire(MAX_PERMISSIONS - 1)) {
                        puntuacionGanadora = puntuacion;
                        semaphoreTiempo.release(MAX_PERMISSIONS - 1);
                    } else {
                        repetir = true;
                    }
                }

            } finally {
                semaphoreTiempo.release();

            }
        } while (repetir);
    }

    @Override
    public void run() {
        try {
            Thread.sleep(Duration.ofSeconds(MAX_TIME));
            semaphoreTiempo.acquireUninterruptibly(MAX_PERMISSIONS);
            gameOver = true;
            System.out.println("Juego terminado, y la máxima nota fue de " + puntuacionGanadora);
            semaphoreTiempo.release(MAX_PERMISSIONS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

}
