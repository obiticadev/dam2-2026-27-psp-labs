// MUTANTE S12/lectura-antigua: lee las unidades una vez y reintenta con ese dato antiguo
package estudio.s12;

import estudio.comun.Pausa;
import java.util.concurrent.Semaphore;

/** Almacén de paquetes con el protocolo de N permisos de S11. */
public class Almacen {
    static final long PAUSA_REINTENTO_MS = 50;
    final Semaphore semaforo; // N permisos
    final int permisos;
    int unidades;

    public Almacen(int unidades, Semaphore semaforo, int permisos) {
        this.unidades = unidades;
        this.semaforo = semaforo;
        this.permisos = permisos;
    }

    /**
     * Retira una unidad, reintentando mientras haya unidades pero no se consiga
     * acceso exclusivo.
     *
     * @return RETIRADA o VACIO según README.md
     */
    public ResultadoRetirada retirarConReintento() {
        ResultadoRetirada resultado = null;
        semaforo.acquireUninterruptibly();
        boolean quedan = unidades > 0;
        semaforo.release();
        while (resultado == null) {
            semaforo.acquireUninterruptibly();
            if (!quedan) {
                resultado = ResultadoRetirada.VACIO;
                semaforo.release();
            } else if (semaforo.tryAcquire(permisos - 1)) {
                unidades--;
                resultado = ResultadoRetirada.RETIRADA;
                semaforo.release(permisos);                 // los N juntos
            } else {
                semaforo.release();                         // soltar ANTES de esperar
                Pausa.dormir(PAUSA_REINTENTO_MS);
            }
        }
        return resultado;
    }
}
