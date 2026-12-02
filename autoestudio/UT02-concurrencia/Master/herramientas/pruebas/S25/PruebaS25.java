package estudio.s25;

import static estudio.prueba.Arnes.*;

import estudio.prueba.CerrojoVigilado;
import java.util.concurrent.CountDownLatch;

public class PruebaS25 {
    public static void main(String[] args) {
        var e = escenarios();
        e.put("transfiere-y-rechaza", PruebaS25::basico);
        e.put("misma-cuenta-lanza", PruebaS25::misma);
        e.put("sentidos-opuestos-sin-interbloqueo", PruebaS25::opuestos);
        e.put("estres-conserva-el-dinero", PruebaS25::estres);
        ejecutar(args, e);
    }

    static CerrojoVigilado c1, c2;

    static CuentaBancaria[] cuentas(int s1, int s2) {
        c1 = new CerrojoVigilado("cuenta-1");
        c2 = new CerrojoVigilado("cuenta-2");
        return new CuentaBancaria[] {new CuentaBancaria(1, s1, c1), new CuentaBancaria(2, s2, c2)};
    }

    static void basico() {
        CuentaBancaria[] c = cuentas(100, 0);
        Banco b = new Banco();
        igual(ResultadoTransferencia.TRANSFERIDA, b.transferir(c[0], c[1], 30), "Transferir 30 de 100", "no se transfiere.");
        comprobar(c[0].saldo == 70 && c[1].saldo == 30, "Saldos " + c[0].saldo + " / " + c[1].saldo, "importes mal movidos.");
        igual(ResultadoTransferencia.SALDO_INSUFICIENTE, b.transferir(c[1], c[0], 31), "Transferir 31 de 30",
                "no se comprueba el saldo.");
        comprobar(c[0].saldo == 70 && c[1].saldo == 30, "Saldos tras rechazo " + c[0].saldo + " / " + c[1].saldo,
                "se modifica aunque se rechace.");
        cerrojoLibre(c1);
        cerrojoLibre(c2);
    }

    static void misma() {
        CuentaBancaria[] c = cuentas(100, 0);
        boolean lanzada = false;
        try {
            new Banco().transferir(c[0], c[0], 10);
        } catch (IllegalArgumentException ex) {
            lanzada = true;
        }
        comprobar(lanzada, "Transferir a la misma cuenta no lanzó IllegalArgumentException.", "falta validar.");
        cerrojoLibre(c1);
    }

    /** A: 1→2 y B: 2→1. Cuando A tiene su primer cerrojo, la prueba deja a B intentar coger uno. */
    static void opuestos() throws Exception {
        CuentaBancaria[] c = cuentas(100, 100);
        Banco b = new Banco();
        CountDownLatch bTieneUno = new CountDownLatch(1);
        Thread[] h = new Thread[2];
        h[1] = hilo("B-2a1", () -> b.transferir(c[1], c[0], 10));
        h[0] = hilo("A-1a2", () -> b.transferir(c[0], c[1], 10));
        java.util.function.Consumer<String> gancho = op -> {
            Thread yo = Thread.currentThread();
            if (op.equals("lock")) {
                if (yo == h[1]) {
                    bTieneUno.countDown();
                } else if (yo == h[0] && h[1].getState() == Thread.State.NEW) {
                    h[1].start();
                    aguardar(bTieneUno, 500);
                }
            }
        };
        c1.gancho = gancho;
        c2.gancho = gancho;
        h[0].start();
        esperarFin(3000, h);
        igual(200, c[0].saldo + c[1].saldo, "Dinero total", "se pierde o crea dinero.");
        cerrojoLibre(c1);
        cerrojoLibre(c2);
    }

    static void estres() throws Exception {
        CerrojoVigilado[] cs = new CerrojoVigilado[4];
        CuentaBancaria[] c = new CuentaBancaria[4];
        for (int i = 0; i < 4; i++) {
            cs[i] = new CerrojoVigilado("cuenta-" + i);
            c[i] = new CuentaBancaria(i, 1000, cs[i]);
        }
        Banco b = new Banco();
        Thread[] h = new Thread[6];
        for (int i = 0; i < h.length; i++) {
            int semilla = i;
            h[i] = arrancar("cajero-" + i, () -> {
                java.util.Random azar = new java.util.Random(semilla);
                for (int v = 0; v < 3000; v++) {
                    int o = azar.nextInt(4);
                    int d = (o + 1 + azar.nextInt(3)) % 4;
                    b.transferir(c[o], c[d], azar.nextInt(50));
                }
            });
        }
        esperarFin(6000, h);
        int total = 0;
        for (CuentaBancaria x : c) {
            total += x.saldo;
            comprobar(x.saldo >= 0, "Saldo negativo: " + x.saldo, "se comprueba el saldo sin los dos cerrojos.");
        }
        igual(4000, total, "Dinero total", "se pierde o crea dinero.");
        for (CerrojoVigilado x : cs) {
            cerrojoLibre(x);
        }
    }
}
