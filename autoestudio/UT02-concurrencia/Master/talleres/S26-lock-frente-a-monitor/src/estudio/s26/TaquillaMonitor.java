package estudio.s26;

/** La misma taquilla con synchronized (monitor = this). */
public class TaquillaMonitor {
    int entradas;
    boolean cerrada = false;

    public TaquillaMonitor(int entradas) {
        this.entradas = entradas;
    }

    /** Ya escrito. */
    public synchronized void cerrar() {
        cerrada = true;
    }

    /** @return CERRADA (prioridad), VENDIDA o AGOTADA */
    public ResultadoVenta vender() {
        // TODO S26: contrato en README.md. Elige método o bloque synchronized.
        throw new UnsupportedOperationException("S26 vender (monitor) pendiente");
    }
}
