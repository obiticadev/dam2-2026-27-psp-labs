package estudio.comun;

/**
 * Pausa común a todas las sesiones. Equivale al método dormir(ms) que escribes en
 * clase: Thread.sleep con su try/catch. El argumento son MILISEGUNDOS.
 *
 * Las pruebas instalan un observador para no esperar de verdad, anotar cuánto se
 * pidió y comprobar si el hilo duerme reteniendo permisos, cerrojos o monitores.
 * Tu código no debe usar el observador: solo llama a dormir.
 */
public final class Pausa {

    /** Uso exclusivo de las pruebas. Si no es null, sustituye a la espera real. */
    public static java.util.function.LongConsumer observador = null;

    private Pausa() {
    }

    /**
     * Duerme el hilo actual. Recuerda: sleep NO libera semáforos, cerrojos ni monitores.
     *
     * @param milisegundos duración en milisegundos (1 s = 1000 ms)
     */
    public static void dormir(long milisegundos) {
        java.util.function.LongConsumer actual = observador;
        if (actual != null) {
            actual.accept(milisegundos);
        } else {
            try {
                Thread.sleep(milisegundos);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
