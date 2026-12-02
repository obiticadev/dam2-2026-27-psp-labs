// MUTANTE S28/original-dormir: versión original de dormir (segundos)
package estudio.s28;

import estudio.comun.Pausa;
import java.util.concurrent.Semaphore;

/** Montón de bolas preparadas (equivale a Pistola de 30Nov). Protocolo de N permisos. */
public class Lanzador {
    static final long PREPARAR_MS = 1000;   // 1 segundo
    static final long REINTENTO_MS = 30;
    final Semaphore semaforo;
    final int permisos;
    final Reloj reloj;
    final CanonNieve canon;
    int bolas;

    public Lanzador(int bolas, Semaphore semaforo, int permisos, Reloj reloj, CanonNieve canon) {
        this.bolas = bolas;
        this.semaforo = semaforo;
        this.permisos = permisos;
        this.reloj = reloj;
        this.canon = canon;
    }

    /** REPARAR 1: duerme los milisegundos indicados. */
    public void dormir(long ms) {
        Pausa.dormir(java.time.Duration.ofSeconds(ms).toMillis());
    }

    /** Ya escrito: devuelve una bola al montón con el protocolo de N y reintento. */
    void devolverBola() {
        boolean devuelta = false;
        while (!devuelta) {
            semaforo.acquireUninterruptibly();
            if (semaforo.tryAcquire(permisos - 1)) {
                bolas++;
                devuelta = true;
                semaforo.release(permisos - 1);
            }
            semaforo.release();
            if (!devuelta) {
                dormir(REINTENTO_MS);
            }
        }
    }

    /** REPARAR 3: consigue una bola. Contrato en README.md. */
    public ResultadoBola obtenerBola() {
        ResultadoBola resultado = null;
        while (resultado == null) {
            if (reloj.haTerminado()) {
                resultado = ResultadoBola.JUEGO_TERMINADO;
            } else {
                boolean conseguida = false;
                boolean quedan;
                semaforo.acquireUninterruptibly();
                quedan = bolas > 0;
                if (quedan && semaforo.tryAcquire(permisos - 1)) {
                    try {
                        bolas--;
                        conseguida = true;
                    } finally {
                        semaforo.release(permisos);
                    }
                } else {
                    semaforo.release();
                }
                if (conseguida) {
                    dormir(PREPARAR_MS);
                    if (reloj.haTerminado()) {
                        devolverBola(); // contrato: la bola vuelve al montón
                        resultado = ResultadoBola.JUEGO_TERMINADO;
                    } else {
                        resultado = ResultadoBola.BOLA_PREPARADA;
                    }
                } else if (!quedan) {
                    boolean fabricada = canon.fabricarBola();
                    if (reloj.haTerminado()) {
                        resultado = ResultadoBola.JUEGO_TERMINADO;
                    } else if (fabricada) {
                        resultado = ResultadoBola.BOLA_FABRICADA;
                    }
                } else {
                    dormir(REINTENTO_MS); // quedaban pero ocupado: pausa sin permisos
                }
            }
        }
        return resultado;
    }
}
