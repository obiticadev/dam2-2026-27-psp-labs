package estudio.s06;

import java.util.concurrent.Semaphore;

/** Restaurante con 'sillas' sillas; los grupos se sientan juntos o esperan. */
public class Restaurante {
    final Semaphore sillas; // tantos permisos como sillas
    final int totalSillas;

    public Restaurante(int totalSillas, Semaphore sillas) {
        this.totalSillas = totalSillas;
        this.sillas = sillas;
    }

    /**
     * Sienta a un grupo completo; espera hasta que haya sillas para todos a la vez.
     *
     * @param comensales personas del grupo
     * @throws IllegalArgumentException si comensales < 1 o > totalSillas (no se
     *                                  adquiere nada)
     */
    public void reservarMesa(int comensales) {
        // TODO S06: contrato en README.md.
        if (comensales < 1 || comensales > totalSillas) {
            throw new IllegalArgumentException("Comensales menores de 1 o mayores que totalSillas");
        }
        sillas.acquireUninterruptibly(comensales);

    }

    /**
     * Libera las sillas de un grupo que se va.
     *
     * @param comensales las mismas personas con las que reservó
     */
    public void liberarMesa(int comensales) {
        // TODO S06: contrato en README.md.
        sillas.release(comensales);
    }
}
