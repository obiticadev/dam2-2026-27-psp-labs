package estudio.s29;

public class VestuarioMonitor implements Vestuario {
    int libres;
    boolean cerrado = false;

    public VestuarioMonitor(int libres) {
        this.libres = libres;
    }

    @Override
    public ResultadoTaquilla ocupar() {
        // TODO S29
        throw new UnsupportedOperationException("S29 ocupar (monitor) pendiente");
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
