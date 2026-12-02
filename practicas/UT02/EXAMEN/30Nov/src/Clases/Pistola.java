package Clases;

import java.time.Duration;
import java.util.Random;
import java.util.concurrent.Semaphore;

public class Pistola {
    private final int NUM_PISTOLAS = 3;
    private final int NUM_PERMISOS = 5;
    private final Random random = new Random();
    private final Tiempo tiempo;
    private final Manguera manguera;
    private final Semaphore semaphorePistola = new Semaphore(NUM_PERMISOS);
    private int pistolasDisponibles = NUM_PISTOLAS;
    private boolean esDisponible;

    public Pistola(Manguera manguera, Tiempo tiempo) {
        this.tiempo = tiempo;
        this.manguera = manguera;
    }

    public ResultadoArma obtenerArmaCargada() {
        ResultadoArma resultado = null;

        while (resultado == null) {
            if (haTerminado()) {
                resultado = ResultadoArma.JUEGO_TERMINADO;
            } else {
                boolean pistolaConseguida = false;
                boolean quedanPistolas;

                semaphorePistola.acquireUninterruptibly();
                quedanPistolas = pistolasDisponibles > 0;

                if (quedanPistolas
                        && semaphorePistola.tryAcquire(NUM_PERMISOS - 1)) {
                    try {
                        pistolasDisponibles--;
                        pistolaConseguida = true;
                    } finally {
                        semaphorePistola.release(NUM_PERMISOS);
                    }
                } else {
                    semaphorePistola.release();
                }

                if (pistolaConseguida) {
                    dormir(random.nextLong(1000, 2001));

                    if (haTerminado()) {
                        resultado = ResultadoArma.JUEGO_TERMINADO;
                    } else {
                        resultado = ResultadoArma.PISTOLA_CARGADA;
                    }
                } else if (!quedanPistolas) {
                    boolean globoCargado = manguera.cargarGlobo();

                    if (haTerminado()) {
                        resultado = ResultadoArma.JUEGO_TERMINADO;
                    } else if (globoCargado) {
                        resultado = ResultadoArma.GLOBO_CARGADO;
                    }
                }
            }
        }

        return resultado;
    }

    private boolean haTerminado() {
        tiempo.semaphoreTiempo.acquireUninterruptibly();
        boolean terminado = tiempo.gameOver;
        tiempo.semaphoreTiempo.release();
        return terminado;
    }

    public void dormir(long ms) {
        try {
            Thread.sleep(Duration.ofSeconds(ms));
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

}
