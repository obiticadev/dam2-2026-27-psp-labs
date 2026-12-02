// MUTANTE S30/pierde-cuerda-al-cerrar: no devuelve la cuerda si cierra durante el calentamiento
package estudio.s30;

import estudio.comun.Pausa;
import java.util.concurrent.Semaphore;

/** Reconstrucción sin plantilla. Solo tienes atributos, constructor, firmas y README.md. */
public class Rocodromo {
    static final long CALENTAMIENTO_MS = 2000;
    static final long PAUSA_MS = 25;
    final Semaphore semCuerdas;   // N permisos
    final Semaphore semCierre;    // N permisos
    final Semaphore mutexBoulder; // 1 permiso
    final int permisos;
    int cuerdas;
    int plazasBoulder;
    boolean cerrado = false;

    public Rocodromo(int cuerdas, int plazasBoulder, Semaphore semCuerdas, Semaphore semCierre, Semaphore mutexBoulder,
            int permisos) {
        this.cuerdas = cuerdas;
        this.plazasBoulder = plazasBoulder;
        this.semCuerdas = semCuerdas;
        this.semCierre = semCierre;
        this.mutexBoulder = mutexBoulder;
        this.permisos = permisos;
    }

    public boolean estaCerrado() {
        boolean valor;
        semCierre.acquireUninterruptibly();
        valor = cerrado;
        semCierre.release();
        return valor;
    }

    public void cerrar() {
        semCierre.acquireUninterruptibly(permisos);
        cerrado = true;
        semCierre.release(permisos);
    }

    public ResultadoActividad obtenerActividad() {
        ResultadoActividad resultado = null;
        while (resultado == null) {
            if (estaCerrado()) {
                resultado = ResultadoActividad.CERRADO;
            } else {
                Intento intento = intentarCogerCuerda();
                if (intento == Intento.CONSEGUIDA) {
                    Pausa.dormir(CALENTAMIENTO_MS);
                    if (estaCerrado()) {
                        resultado = ResultadoActividad.CERRADO;
                    } else {
                        resultado = ResultadoActividad.CUERDA;
                    }
                } else if (intento == Intento.NO_QUEDAN && entrarBoulder()) {
                    resultado = ResultadoActividad.BOULDER;
                } else {
                    Pausa.dormir(PAUSA_MS);
                }
            }
        }
        return resultado;
    }

    public void devolverCuerda() {
        boolean devuelta = false;
        while (!devuelta) {
            semCuerdas.acquireUninterruptibly();
            if (semCuerdas.tryAcquire(permisos - 1)) {
                cuerdas++;
                devuelta = true;
                semCuerdas.release(permisos - 1);
            }
            semCuerdas.release();
            if (!devuelta) {
                Pausa.dormir(PAUSA_MS);
            }
        }
    }

    private enum Intento {
        CONSEGUIDA, OCUPADA, NO_QUEDAN
    }

    private Intento intentarCogerCuerda() {
        Intento intento;
        semCuerdas.acquireUninterruptibly();
        if (cuerdas == 0) {
            intento = Intento.NO_QUEDAN;
        } else if (semCuerdas.tryAcquire(permisos - 1)) {
            cuerdas--;
            intento = Intento.CONSEGUIDA;
            semCuerdas.release(permisos - 1);
        } else {
            intento = Intento.OCUPADA;
        }
        semCuerdas.release();
        return intento;
    }

    private boolean entrarBoulder() {
        boolean dentro = false;
        mutexBoulder.acquireUninterruptibly();
        if (plazasBoulder > 0) {
            plazasBoulder--;
            dentro = true;
        }
        mutexBoulder.release();
        return dentro;
    }
}
