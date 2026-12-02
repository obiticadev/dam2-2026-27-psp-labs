// MUTANTE S09/acquire-bloqueante: intentarEntrar espera en lugar de intentar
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
        ResultadoProbador resultado;
        cabinas.acquireUninterruptibly();
        if (true) {
            resultado = ResultadoProbador.DENTRO;
        } else {
            resultado = ResultadoProbador.OCUPADO;
        }
        return resultado;
    }

    /** Deja libre la cabina. Solo la llama quien obtuvo DENTRO. */
    public void salir() {
        cabinas.release();
    }

    /**
     * Recorrido completo de un cliente: intenta entrar como máximo maxIntentos veces.
     *
     * @param maxIntentos intentos permitidos (al menos 1)
     * @return true si llegó a probarse; false si agotó los intentos
     */
    public boolean probarseConReintentos(int maxIntentos) {
        boolean probado = false;
        int intentos = 0;
        while (!probado && intentos < maxIntentos) {
            intentos++;
            if (intentarEntrar() == ResultadoProbador.DENTRO) {
                Pausa.dormir(DURACION_PRUEBA_MS); // dentro de la cabina: retener el permiso es el objetivo
                salir();
                probado = true;
            } else if (intentos < maxIntentos) {
                Pausa.dormir(ESPERA_REINTENTO_MS); // fuera: sin permisos
            }
        }
        return probado;
    }
}
