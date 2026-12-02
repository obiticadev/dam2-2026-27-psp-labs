package estudio.s25;

import java.util.concurrent.locks.ReentrantLock;

/** Dos cuentas que se transfieren dinero en sentidos opuestos 10 000 veces. */
public class Demo {
    public static void main(String[] args) throws InterruptedException {
        CuentaBancaria a = new CuentaBancaria(1, 1000, new ReentrantLock());
        CuentaBancaria b = new CuentaBancaria(2, 1000, new ReentrantLock());
        Banco banco = new Banco();
        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 10_000; i++) {
                banco.transferir(a, b, 1);
            }
        });
        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 10_000; i++) {
                banco.transferir(b, a, 1);
            }
        });
        t1.start();
        t2.start();
        t1.join();
        t2.join();
        System.out.println("Total: " + (a.saldo + b.saldo) + " (debe ser 2000)");
    }
}
