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
        // REPARAR S08: compara con el contrato de README.md.
        ResultadoLavado resultado = ResultadoLavado.LAVADO;
        if (!lavadoras.tryAcquire()) {
            resultado = ResultadoLavado.SIN_LAVADORA;
        } else {
            Pausa.dormir(LAVADO_MS);
        }
        lavadoras.release();
        return resultado;
    }

    /** REPARAR 2: un edredón necesita DOS lavadoras a la vez. */
    public ResultadoLavado lavarEdredon() {
        // REPARAR S08: compara con el contrato de README.md.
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
