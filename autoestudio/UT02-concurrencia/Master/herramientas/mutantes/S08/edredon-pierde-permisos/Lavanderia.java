// MUTANTE S08/edredon-pierde-permisos: versión original del edredón: se queda la primera si falla la segunda y devuelve 1 de 2
package estudio.s08;

import estudio.comun.Pausa;
import java.util.concurrent.Semaphore;

/** Lavandería: el semáforo tiene un permiso por lavadora. Nadie espera: o lava o se va. */
public class Lavanderia {
    static final long LAVADO_MS = 300;
    final Semaphore lavadoras;

    public Lavanderia(Semaphore lavadoras) {
        this.lavadoras = lavadoras;
    }

    /** REPARAR 1: lava una carga normal en una lavadora. */
    public ResultadoLavado lavar() {
        ResultadoLavado resultado;
        if (lavadoras.tryAcquire()) {
            Pausa.dormir(LAVADO_MS); // usar la lavadora: retener su permiso es correcto
            lavadoras.release();
            resultado = ResultadoLavado.LAVADO;
        } else {
            resultado = ResultadoLavado.SIN_LAVADORA;
        }
        return resultado;
    }

    /** REPARAR 2: un edredón necesita DOS lavadoras a la vez. */
    public ResultadoLavado lavarEdredon() {
        ResultadoLavado resultado = ResultadoLavado.SIN_LAVADORA;
        if (lavadoras.tryAcquire()) {
            if (lavadoras.tryAcquire()) {
                Pausa.dormir(LAVADO_MS);
                resultado = ResultadoLavado.LAVADO;
                lavadoras.release();
            }
        }
        return resultado;
    }
}
