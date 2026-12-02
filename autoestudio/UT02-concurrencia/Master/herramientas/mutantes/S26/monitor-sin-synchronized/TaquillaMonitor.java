// MUTANTE S26/monitor-sin-synchronized: vender sin synchronized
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
        ResultadoVenta resultado;
        {
            if (cerrada) {
                resultado = ResultadoVenta.CERRADA;
            } else if (entradas > 0) {
                entradas--;
                resultado = ResultadoVenta.VENDIDA;
            } else {
                resultado = ResultadoVenta.AGOTADA;
            }
        }
        return resultado;
    }
}
