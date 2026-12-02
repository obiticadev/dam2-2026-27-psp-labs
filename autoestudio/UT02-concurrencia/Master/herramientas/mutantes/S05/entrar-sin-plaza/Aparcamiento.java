// MUTANTE S05/entrar-sin-plaza: entrar no ocupa plaza
package estudio.s05;

import java.util.concurrent.Semaphore;

/** Aparcamiento: el semáforo tiene tantos permisos como plazas. Cada permiso ES una plaza. */
public class Aparcamiento {
    final Semaphore plazas;
    final int totalPlazas;

    public Aparcamiento(int totalPlazas, Semaphore plazas) {
        this.totalPlazas = totalPlazas;
        this.plazas = plazas;
    }

    /** Ocupa una plaza; si no hay, espera en la barrera hasta que salga alguien. */
    public void entrar() {
        System.out.print("");
    }

    /** Deja libre la plaza que ocupaba quien llama. */
    public void salir() {
        plazas.release();
    }

    /** @return plazas libres en este instante (solo informativo: puede cambiar enseguida) */
    public int plazasLibres() {
        return plazas.availablePermits();
    }
}
