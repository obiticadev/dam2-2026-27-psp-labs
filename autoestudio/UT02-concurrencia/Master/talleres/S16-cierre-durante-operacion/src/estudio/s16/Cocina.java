package estudio.s16;

import estudio.comun.Pausa;
import java.util.concurrent.Semaphore;

/** Concurso de cocina: ollas compartidas con el protocolo de N permisos. */
public class Cocina {
    static final long PREPARACION_MS = 1500;   // 1,5 segundos
    static final long PAUSA_REINTENTO_MS = 40;
    final Semaphore semaforoOllas; // N permisos
    final int permisos;
    final Cierre cierre;
    final Registro registro;
    int ollas;

    public Cocina(int ollas, Semaphore semaforoOllas, int permisos, Cierre cierre, Registro registro) {
        this.ollas = ollas;
        this.semaforoOllas = semaforoOllas;
        this.permisos = permisos;
        this.cierre = cierre;
        this.registro = registro;
    }

    /** Consigue una olla preparada. @return OLLA, AGOTADAS o CERRADA según README.md */
    public ResultadoOlla obtenerOlla() {
        // TODO S16: contrato en README.md (fíjate en el registro y en el cierre tras preparar).
        throw new UnsupportedOperationException("S16 obtenerOlla pendiente");
    }

    /** Devuelve una olla; reintenta hasta conseguir los N. Siempre termina devolviéndola. */
    public void devolverOlla() {
        // TODO S16: contrato en README.md.
        throw new UnsupportedOperationException("S16 devolverOlla pendiente");
    }
}
