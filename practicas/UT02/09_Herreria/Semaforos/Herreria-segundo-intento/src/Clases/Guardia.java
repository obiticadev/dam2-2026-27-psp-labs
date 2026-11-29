package Clases;

import java.util.concurrent.Semaphore;

public class Guardia implements Runnable {
    private final static int MAX_PERMISOS_GUARDIA = 4;
    static Semaphore semaphoreGuardiaEsDespierto = new Semaphore(MAX_PERMISOS_GUARDIA);
    static boolean esDespierto = false;
    private final Ciclo ciclo;

    public Guardia(Ciclo ciclo) {
        this.ciclo = ciclo;
    }

    public static boolean getEsDespierto() {
        boolean estado;
        Guardia.semaphoreGuardiaEsDespierto.acquireUninterruptibly();
        estado = esDespierto;
        Guardia.semaphoreGuardiaEsDespierto.release();
        return estado;
    }

    @Override
    public void run() {
        boolean continuar = true;
        while (continuar) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            if (ciclo.getNumCiclo() == 3) {
                semaphoreGuardiaEsDespierto.acquireUninterruptibly(MAX_PERMISOS_GUARDIA);
                esDespierto = true;
                semaphoreGuardiaEsDespierto.release(MAX_PERMISOS_GUARDIA);
                continuar = false;
            }
        }
        System.out.println("SOY EL GUARDIA - MANOS ARRIBA");
    }

}
