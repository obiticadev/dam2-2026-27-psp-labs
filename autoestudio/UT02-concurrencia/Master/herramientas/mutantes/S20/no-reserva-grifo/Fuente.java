// MUTANTE S20/no-reserva-grifo: llena fuera del monitor pero sin marcar el grifo
package estudio.s20;

import estudio.comun.Pausa;

/** Fuente de un parque con un solo grifo. Inspirada en la Manguera de 30Nov. */
public class Fuente {
    static final long LLENADO_MS = 800;
    static int botellasTotales = 0; // de TODAS las fuentes del parque
    boolean grifoOcupado = false;

    /**
     * REPARAR 1: llena una botella si el grifo está libre; si está ocupado, no espera.
     *
     * @return true si llenó; false si el grifo estaba ocupado
     */
    public boolean llenarBotella() {
        boolean puedo;
        synchronized (this) {
            puedo = !grifoOcupado;
            if (puedo) {
                grifoOcupado = false;
            }
        }
        if (puedo) {
            Pausa.dormir(LLENADO_MS); // llenar sin el monitor
            synchronized (this) {
                grifoOcupado = false;
            }
        }
        return puedo;
    }

    /** REPARAR 2: anota una botella en el total del parque. */
    public void anotarBotella() {
        synchronized (Fuente.class) {
            botellasTotales++;
        }
    }
}
