// MUTANTE S16/segundos-por-milisegundos: convierte a segundos lo que ya son milisegundos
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
        ResultadoOlla resultado = null;
        while (resultado == null) {
            if (cierre.estaCerrado()) {
                resultado = ResultadoOlla.CERRADA;
            } else {
                boolean agotadas = false;
                boolean conseguida = false;
                semaforoOllas.acquireUninterruptibly();
                try {
                    if (ollas == 0) {
                        agotadas = true;
                    } else if (semaforoOllas.tryAcquire(permisos - 1)) {
                        try {
                            registro.anotar("olla retirada"); // puede lanzar: no se ha tocado nada aún
                            ollas--;
                            conseguida = true;
                        } finally {
                            semaforoOllas.release(permisos - 1); // solo los N-1 aquí
                        }
                    }
                } finally {
                    semaforoOllas.release(); // el de lectura, una sola vez, en todos los recorridos
                }
                if (agotadas) {
                    resultado = ResultadoOlla.AGOTADAS;
                } else if (conseguida) {
                    Pausa.dormir(java.time.Duration.ofSeconds(PREPARACION_MS).toMillis());
                    if (cierre.estaCerrado()) {
                        devolverOlla();
                        resultado = ResultadoOlla.CERRADA;
                    } else {
                        resultado = ResultadoOlla.OLLA;
                    }
                } else {
                    Pausa.dormir(PAUSA_REINTENTO_MS);
                }
            }
        }
        return resultado;
    }

    /** Devuelve una olla; reintenta hasta conseguir los N. Siempre termina devolviéndola. */
    public void devolverOlla() {
        boolean devuelta = false;
        while (!devuelta) {
            semaforoOllas.acquireUninterruptibly();
            if (semaforoOllas.tryAcquire(permisos - 1)) {
                ollas++;
                devuelta = true;
                semaforoOllas.release(permisos - 1);
            }
            semaforoOllas.release();
            if (!devuelta) {
                Pausa.dormir(PAUSA_REINTENTO_MS);
            }
        }
    }
}
