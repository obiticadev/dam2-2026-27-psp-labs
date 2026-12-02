package estudio.s28;

import estudio.comun.Pausa;

/** La alternativa: un cañón que fabrica bolas de nieve de una en una (equivale a Manguera). */
public class CanonNieve {
    static final long FABRICAR_MS = 1500;
    static final long ESPERA_MS = 200;
    final Reloj reloj;
    boolean enUso = false;

    public CanonNieve(Reloj reloj) {
        this.reloj = reloj;
    }

    /**
     * REPARAR 2: fabrica una bola; si el cañón está en uso, espera (pausas) y reintenta.
     *
     * @return true si fabricó; false si el juego terminó antes
     */
    public boolean fabricarBola() {
        boolean fabricada = false;
        while (!reloj.haTerminado() && !fabricada) {
            boolean reservado;
            synchronized (this) {
                reservado = !enUso;
                if (reservado) {
                    enUso = true;
                }
            }
            if (reservado) {
                Pausa.dormir(FABRICAR_MS); // fabricar sin el monitor
                synchronized (this) {
                    enUso = false;
                }
                fabricada = true;
            } else {
                Pausa.dormir(ESPERA_MS);
            }
        }
        return fabricada;
    }
}
