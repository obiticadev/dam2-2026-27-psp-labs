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
        throw new UnsupportedOperationException("S30 estaCerrado pendiente");
    }

    public void cerrar() {
        throw new UnsupportedOperationException("S30 cerrar pendiente");
    }

    public ResultadoActividad obtenerActividad() {
        throw new UnsupportedOperationException("S30 obtenerActividad pendiente");
    }

    public void devolverCuerda() {
        throw new UnsupportedOperationException("S30 devolverCuerda pendiente");
    }
}
