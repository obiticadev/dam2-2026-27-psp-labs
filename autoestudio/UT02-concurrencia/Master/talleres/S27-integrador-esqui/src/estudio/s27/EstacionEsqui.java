package estudio.s27;

import estudio.comun.Pausa;
import java.util.concurrent.Semaphore;

/**
 * Integrador. Cuatro recursos compartidos:
 *  - esquis   (protocolo de N con semEsquis)
 *  - record   (protocolo de N con semRecord)
 *  - cerrada  (protocolo de N con semCierre; cerrar() ya escrito)
 *  - raquetas (mutex de 1 permiso; prestarRaquetas() ya escrito)
 */
public class EstacionEsqui {
    static final long PAUSA_MS = 30;
    final Semaphore semEsquis, semRecord, semCierre, mutexRaquetas;
    final int permisos;
    int esquis;
    int raquetas;
    int record = 0;
    boolean cerrada = false;

    public EstacionEsqui(int esquis, int raquetas, Semaphore semEsquis, Semaphore semRecord, Semaphore semCierre,
            Semaphore mutexRaquetas, int permisos) {
        this.esquis = esquis;
        this.raquetas = raquetas;
        this.semEsquis = semEsquis;
        this.semRecord = semRecord;
        this.semCierre = semCierre;
        this.mutexRaquetas = mutexRaquetas;
        this.permisos = permisos;
    }

    /** Ya escrito. */
    public void cerrar() {
        semCierre.acquireUninterruptibly(permisos);
        cerrada = true;
        semCierre.release(permisos);
    }

    /** Ya escrito. @return true si había raquetas y se ha prestado un par */
    public boolean prestarRaquetas() {
        boolean prestadas = false;
        mutexRaquetas.acquireUninterruptibly();
        if (raquetas > 0) {
            raquetas--;
            prestadas = true;
        }
        mutexRaquetas.release();
        return prestadas;
    }

    /** @return true si la estación ha cerrado */
    public boolean haCerrado() {
        throw new UnsupportedOperationException("S27 haCerrado pendiente");
    }

    /** @return ESQUIS, RAQUETAS o CERRADA (contrato de S14 con estos recursos) */
    public ResultadoEsqui obtenerEquipo() {
        throw new UnsupportedOperationException("S27 obtenerEquipo pendiente");
    }

    /** Guarda la puntuación si supera estrictamente el récord (como Tiempo.agregarPuntuacion de 30Nov). */
    public void registrarPuntuacion(int puntos) {
        throw new UnsupportedOperationException("S27 registrarPuntuacion pendiente");
    }
}
