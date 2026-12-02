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
        // TODO S12: contrato en README.md. Fíjate en qué se conserva entre vueltas (nada).
        throw new UnsupportedOperationException("S12 retirarConReintento pendiente");
    }
}
