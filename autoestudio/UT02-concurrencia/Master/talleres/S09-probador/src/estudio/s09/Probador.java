package estudio.s09;

import estudio.comun.Pausa;
import java.util.concurrent.Semaphore;

/** Probadores de una tienda: el semáforo tiene tantos permisos como cabinas. */
public class Probador {
    static final long DURACION_PRUEBA_MS = 500;
    static final long ESPERA_REINTENTO_MS = 100;
    final Semaphore cabinas;

    public Probador(Semaphore cabinas) {
        this.cabinas = cabinas;
    }

    /**
     * Intenta ocupar una cabina sin esperar.
     *
     * @return DENTRO si se consigue una cabina; OCUPADO si todas estaban ocupadas
     */
    public ResultadoProbador intentarEntrar() {
        // TODO S09: contrato en README.md. No debe quedarse esperando.
        throw new UnsupportedOperationException("S09 intentarEntrar pendiente");
    }

    /** Deja libre la cabina. Solo la llama quien obtuvo DENTRO. */
    public void salir() {
        // TODO S09: contrato en README.md.
        throw new UnsupportedOperationException("S09 salir pendiente");
    }

    /**
     * Recorrido completo de un cliente: intenta entrar como máximo maxIntentos veces.
     *
     * @param maxIntentos intentos permitidos (al menos 1)
     * @return true si llegó a probarse; false si agotó los intentos
     */
    public boolean probarseConReintentos(int maxIntentos) {
        // TODO S09: contrato en README.md (cuándo pausar, cuánto y con qué en la mano).
        throw new UnsupportedOperationException("S09 probarseConReintentos pendiente");
    }
}
