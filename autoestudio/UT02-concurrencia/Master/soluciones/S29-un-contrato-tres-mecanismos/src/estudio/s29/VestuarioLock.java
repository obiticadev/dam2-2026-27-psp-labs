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
        ResultadoTaquilla resultado;
        cerrojo.lock();
        try {
            if (cerrado) {
                resultado = ResultadoTaquilla.CERRADO;
            } else if (libres == 0) {
                resultado = ResultadoTaquilla.LLENO;
            } else {
                libres--;
                resultado = ResultadoTaquilla.ASIGNADA;
            }
        } finally {
            cerrojo.unlock();
        }
        return resultado;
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
