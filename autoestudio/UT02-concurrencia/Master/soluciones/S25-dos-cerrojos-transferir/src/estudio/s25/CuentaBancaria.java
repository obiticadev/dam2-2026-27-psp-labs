package estudio.s25;

import java.util.concurrent.locks.ReentrantLock;

/** Ya escrito. Cada cuenta tiene un identificador único y su propio cerrojo. */
public class CuentaBancaria {
    final int id;
    final ReentrantLock cerrojo;
    int saldo;

    public CuentaBancaria(int id, int saldo, ReentrantLock cerrojo) {
        this.id = id;
        this.saldo = saldo;
        this.cerrojo = cerrojo;
    }
}
