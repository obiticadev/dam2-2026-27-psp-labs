// MUTANTE S27/record-sin-pausa-reteniendo: repite la ampliación sin soltar el permiso de lectura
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
        boolean valor;
        semCierre.acquireUninterruptibly();
        valor = cerrada;
        semCierre.release();
        return valor;
    }

    /** @return ESQUIS, RAQUETAS o CERRADA (contrato de S14 con estos recursos) */
    public ResultadoEsqui obtenerEquipo() {
        ResultadoEsqui resultado = null;
        while (resultado == null) {
            if (haCerrado()) {
                resultado = ResultadoEsqui.CERRADA;
            } else {
                boolean conseguido = false;
                boolean quedan;
                semEsquis.acquireUninterruptibly();
                quedan = esquis > 0;
                if (quedan) {
                    if (semEsquis.tryAcquire(permisos - 1)) {
                        esquis--;
                        conseguido = true;
                        semEsquis.release(permisos - 1);
                    }
                }
                semEsquis.release();
                if (conseguido) {
                    resultado = ResultadoEsqui.ESQUIS;
                } else if (!quedan && prestarRaquetas()) {
                    resultado = ResultadoEsqui.RAQUETAS;
                } else {
                    Pausa.dormir(PAUSA_MS);
                }
            }
        }
        return resultado;
    }

    /** Guarda la puntuación si supera estrictamente el récord (como Tiempo.agregarPuntuacion de 30Nov). */
    public void registrarPuntuacion(int puntos) {
        boolean repetir = true;
        while (repetir) {
            repetir = false;
            semRecord.acquireUninterruptibly();
            try {
                if (puntos > record) {
                    while (!semRecord.tryAcquire(permisos - 1)) {
                        Pausa.dormir(PAUSA_MS);
                    }
                    record = puntos;
                    semRecord.release(permisos - 1);
                }
            } finally {
                semRecord.release();
            }
            if (repetir) {
                Pausa.dormir(PAUSA_MS); // sin permisos
            }
        }
    }
}
