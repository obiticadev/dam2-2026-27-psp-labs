package estudio.s29;

import java.util.concurrent.locks.ReentrantLock;

public class VestuarioLock implements Vestuario {
    final ReentrantLock cerrojo;
    int libres;
    boolean cerrado = false;

    public VestuarioLock(int libres, ReentrantLock cerrojo) {
        this.libres = libres;
        this.cerrojo = cerrojo;
    }

    @Override
    public ResultadoTaquilla ocupar() {
        // TODO S29
        throw new UnsupportedOperationException("S29 ocupar (lock) pendiente");
    }

    @Override
    public void liberar() {
        cerrojo.lock();
        try {
            libres++;
        } finally {
            cerrojo.unlock();
        }
    }

    @Override
    public void cerrar() {
        cerrojo.lock();
        try {
            cerrado = true;
        } finally {
            cerrojo.unlock();
        }
    }

    @Override
    public int libres() {
        int valor;
        cerrojo.lock();
        try {
            valor = libres;
        } finally {
            cerrojo.unlock();
        }
        return valor;
    }
}
