package Clases;

import java.time.Duration;
import java.util.concurrent.Semaphore;

public class Ciclo implements Runnable {
    private final int MAX_PERMISOS = 4;

    Semaphore semaphoreEsDeDia = new Semaphore(MAX_PERMISOS);
    boolean esDeDia = true;

    private final int MAX_CICLOS = 3;
    private int numCiclo = 0;

    public Ciclo() {
    }

    public boolean getEstadoDelDia() {
        boolean estadoDelDia;
        semaphoreEsDeDia.acquireUninterruptibly();
        estadoDelDia = esDeDia;
        semaphoreEsDeDia.release();
        return estadoDelDia;
    }

    public int getNumCiclo() {
        semaphoreEsDeDia.acquireUninterruptibly();
        int resultado = numCiclo;
        semaphoreEsDeDia.release();
        return resultado;
    }

    @Override
    public void run() {
        while (numCiclo < MAX_CICLOS) {
            try {
                Thread.sleep(Duration.ofSeconds(5));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            semaphoreEsDeDia.acquireUninterruptibly(MAX_PERMISOS);
            esDeDia = false;
            semaphoreEsDeDia.release(MAX_PERMISOS);
            try {
                Thread.sleep(Duration.ofSeconds(5));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            semaphoreEsDeDia.acquireUninterruptibly(MAX_PERMISOS);
            ++numCiclo;
            esDeDia = true;
            semaphoreEsDeDia.release(MAX_PERMISOS);
        }
    }

}
