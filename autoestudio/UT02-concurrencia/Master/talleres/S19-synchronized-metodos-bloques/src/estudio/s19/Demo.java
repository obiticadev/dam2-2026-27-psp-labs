package estudio.s19;

/** Dos cuentas, 4 hilos cada una: ingresan, registran y cuentan operaciones. */
public class Demo {
    public static void main(String[] args) throws InterruptedException {
        Cuenta[] cuentas = {new Cuenta(), new Cuenta()};
        Thread[] hilos = new Thread[8];
        for (int i = 0; i < hilos.length; i++) {
            Cuenta c = cuentas[i % 2];
            hilos[i] = new Thread(() -> {
                for (int v = 0; v < 10_000; v++) {
                    c.ingresar(1);
                    c.contarOperacion();
                }
                c.registrarMovimiento("lote");
            });
            hilos[i].start();
        }
        for (Thread h : hilos) {
            h.join();
        }
        System.out.println("Saldos: " + cuentas[0].saldo + " / " + cuentas[1].saldo
                + " · operaciones globales: " + Cuenta.operacionesGlobales + " (esperado 80000)");
    }
}
