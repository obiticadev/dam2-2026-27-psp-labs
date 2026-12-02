package estudio.s03;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class PruebaS03 {
    public static void main(String[] args) {
        var e = escenarios();
        e.put("vende-hasta-agotar", PruebaS03::secuencial);
        e.put("agotada-no-modifica-y-devuelve-permiso", PruebaS03::agotada);
        e.put("comprobar-y-actuar-indivisible", PruebaS03::indivisible);
        e.put("estres-10-vendedoras", PruebaS03::estres);
        ejecutar(args, e);
    }

    static void secuencial() {
        SemaforoVigilado s = new SemaforoVigilado("taquilla", 1);
        Taquilla t = new Taquilla(3, s);
        for (int i = 0; i < 3; i++) {
            igual(ResultadoVenta.VENDIDA, t.venderEntrada(), "Venta " + (i + 1) + " con entradas disponibles",
                    "no se reconoce que quedan entradas.");
        }
        igual(0, t.entradas, "Entradas tras 3 ventas", "no se descuenta exactamente 1 por venta.");
        balance(s);
    }

    static void agotada() {
        SemaforoVigilado s = new SemaforoVigilado("taquilla", 1);
        Taquilla t = new Taquilla(0, s);
        igual(ResultadoVenta.AGOTADA, t.venderEntrada(), "Venta sin entradas", "se vende sin comprobar existencias.");
        igual(0, t.entradas, "Entradas tras intentar vender sin existencias", "se descuenta aunque esté agotada.");
        balance(s);
        comprobar(s.adquiridos.get() >= 1, "venderEntrada decidió AGOTADA sin adquirir el semáforo.",
                "la comprobación de existencias se hace sin exclusión.");
    }

    /**
     * Intercalación forzada: la vendedora A adquiere; entonces arranca B (que espera).
     * En la primera liberación de A, la prueba deja que B termine antes de que A siga.
     * Si A liberó entre comprobar y descontar, ambas venden la única entrada.
     */
    static void indivisible() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("taquilla", 1);
        Taquilla t = new Taquilla(1, s);
        ResultadoVenta[] r = new ResultadoVenta[2];
        CountDownLatch terminaB = new CountDownLatch(1);
        AtomicBoolean primeraLiberacion = new AtomicBoolean(true);
        Thread b = hilo("vendedora-B", () -> {
            r[1] = t.venderEntrada();
            terminaB.countDown();
        });
        Thread a = hilo("vendedora-A", () -> r[0] = t.venderEntrada());
        s.gancho = (op, n) -> {
            if (Thread.currentThread() == a) {
                if (op.startsWith("acquire") && b.getState() == Thread.State.NEW) {
                    b.start();
                }
                if (op.equals("release") && primeraLiberacion.getAndSet(false)) {
                    aguardar(terminaB, 1000);
                }
            }
        };
        a.start();
        esperarFin(4000, a, b);
        int vendidas = (r[0] == ResultadoVenta.VENDIDA ? 1 : 0) + (r[1] == ResultadoVenta.VENDIDA ? 1 : 0);
        comprobar(vendidas == 1, vendidas + " entradas vendidas cuando solo había 1 (A=" + r[0] + ", B=" + r[1]
                + ", entradas=" + t.entradas + ").",
                "se libera el semáforo entre comprobar y descontar: la comprobación queda antigua.");
        igual(0, t.entradas, "Entradas al final", "la venta no descuenta o descuenta de más.");
        balance(s);
    }

    static void estres() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("taquilla", 1);
        Taquilla t = new Taquilla(20, s);
        AtomicInteger vendidas = new AtomicInteger();
        Thread[] hilos = new Thread[10];
        for (int i = 0; i < hilos.length; i++) {
            hilos[i] = arrancar("vendedora-" + i, () -> {
                for (int j = 0; j < 5; j++) {
                    if (t.venderEntrada() == ResultadoVenta.VENDIDA) {
                        vendidas.incrementAndGet();
                    }
                }
            });
        }
        esperarFin(5000, hilos);
        igual(20, vendidas.get(), "VENDIDAS con 20 entradas y 50 intentos", "se vende más o menos de lo que hay.");
        igual(0, t.entradas, "Entradas al final", "las existencias no cuadran con las ventas.");
        balance(s);
    }
}
