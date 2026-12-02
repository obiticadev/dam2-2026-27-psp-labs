// MUTANTE S24/lock-bloqueante: usa lock() en lugar de tryLock()
package estudio.s24;

import estudio.comun.Pausa;
import java.util.concurrent.locks.ReentrantLock;

/** Impresora compartida. Nadie espera en la cola: o imprime ya, o vuelve más tarde. */
public class Impresora {
    static final long IMPRESION_MS = 300;
    static final long ESPERA_MS = 100;
    final ReentrantLock cerrojo;
    int paginasImpresas = 0;

    public Impresora(ReentrantLock cerrojo) {
        this.cerrojo = cerrojo;
    }

    /** Un intento sin esperar. @return IMPRESO u OCUPADA */
    public ResultadoImpresion intentarImprimir(int paginas) {
        ResultadoImpresion resultado;
        cerrojo.lock();
        if (true) {
            try {
                Pausa.dormir(IMPRESION_MS); // usar la impresora: retener el cerrojo es el objetivo
                paginasImpresas += paginas;
            } finally {
                cerrojo.unlock();
            }
            resultado = ResultadoImpresion.IMPRESO;
        } else {
            resultado = ResultadoImpresion.OCUPADA; // no se tiene el cerrojo: no hay nada que liberar
        }
        return resultado;
    }

    /** @return true si llegó a imprimir antes de agotar maxIntentos */
    public boolean imprimirConReintento(int paginas, int maxIntentos) {
        boolean impreso = false;
        int intentos = 0;
        while (!impreso && intentos < maxIntentos) {
            intentos++;
            if (intentarImprimir(paginas) == ResultadoImpresion.IMPRESO) {
                impreso = true;
            } else if (intentos < maxIntentos) {
                Pausa.dormir(ESPERA_MS); // fuera del recurso
            }
        }
        return impreso;
    }
}
