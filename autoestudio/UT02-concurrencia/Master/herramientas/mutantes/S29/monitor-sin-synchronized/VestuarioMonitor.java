// MUTANTE S29/monitor-sin-synchronized: ocupar sin synchronized
package estudio.s29;

public class VestuarioMonitor implements Vestuario {
    int libres;
    boolean cerrado = false;

    public VestuarioMonitor(int libres) {
        this.libres = libres;
    }

    @Override
    public ResultadoTaquilla ocupar() {
        ResultadoTaquilla resultado;
        {
            if (cerrado) {
                resultado = ResultadoTaquilla.CERRADO;
            } else if (libres == 0) {
                resultado = ResultadoTaquilla.LLENO;
            } else {
                libres--;
                resultado = ResultadoTaquilla.ASIGNADA;
            }
        }
        return resultado;
    }

    @Override
    public synchronized void liberar() {
        libres++;
    }

    @Override
    public synchronized void cerrar() {
        cerrado = true;
    }

    @Override
    public synchronized int libres() {
        return libres;
    }
}
