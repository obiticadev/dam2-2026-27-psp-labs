package estudio.s26;

import static estudio.prueba.Arnes.*;

import estudio.prueba.CerrojoVigilado;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public class PruebaS26 {
    public static void main(String[] args) {
        var e = escenarios();
        e.put("lock-tres-resultados", () -> tresResultados(true));
        e.put("monitor-tres-resultados", () -> tresResultados(false));
        e.put("lock-espera-al-cerrojo", PruebaS26::esperaLock);
        e.put("monitor-espera-al-monitor", PruebaS26::esperaMonitor);
        e.put("lock-estres", () -> estres(true));
        e.put("monitor-estres", () -> estres(false));
        ejecutar(args, e);
    }

    static void tresResultados(boolean lock) {
        Supplier<ResultadoVenta> vender;
        Runnable cerrar;
        if (lock) {
            TaquillaLock t = new TaquillaLock(1, new CerrojoVigilado("taquilla"));
            vender = t::vender;
            cerrar = t::cerrar;
        } else {
            TaquillaMonitor t = new TaquillaMonitor(1);
            vender = t::vender;
            cerrar = t::cerrar;
        }
        String q = lock ? "Lock" : "Monitor";
        igual(ResultadoVenta.VENDIDA, vender.get(), q + ": primera venta", "no se vende.");
        igual(ResultadoVenta.AGOTADA, vender.get(), q + ": sin entradas", "no se distingue AGOTADA.");
        cerrar.run();
        igual(ResultadoVenta.CERRADA, vender.get(), q + ": con la taquilla cerrada y sin entradas",
                "CERRADA debe tener prioridad sobre AGOTADA.");
    }

    static void esperaLock() throws Exception {
        CerrojoVigilado c = new CerrojoVigilado("taquilla");
        TaquillaLock t = new TaquillaLock(2, c);
        c.lock();
        Thread h = arrancar("vendedora", t::vender);
        boolean espera = quedaDetenido(h, 1000);
        int durante = t.entradas;
        c.unlock();
        esperarFin(2000, h);
        comprobar(espera && durante == 2, "vender (Lock) modificó sin el cerrojo.", "falta cerrojo.lock().");
        cerrojoLibre(c);
    }

    static void esperaMonitor() throws Exception {
        TaquillaMonitor t = new TaquillaMonitor(2);
        Thread h;
        synchronized (t) {
            h = arrancar("vendedora", t::vender);
            boolean bloqueada = esperarHasta(() -> h.getState() == Thread.State.BLOCKED, 1000);
            comprobar(bloqueada && t.entradas == 2, "vender (monitor) no esperó al monitor de la taquilla.",
                    "falta synchronized, o se sincroniza sobre otro objeto.");
        }
        esperarFin(2000, h);
    }

    static void estres(boolean lock) throws Exception {
        CerrojoVigilado c = new CerrojoVigilado("taquilla");
        TaquillaLock tl = new TaquillaLock(100, c);
        TaquillaMonitor tm = new TaquillaMonitor(100);
        Supplier<ResultadoVenta> vender = lock ? tl::vender : tm::vender;
        AtomicInteger vendidas = new AtomicInteger();
        Thread[] h = new Thread[8];
        for (int i = 0; i < h.length; i++) {
            h[i] = arrancar("vendedora-" + i, () -> {
                for (int v = 0; v < 50; v++) {
                    if (vender.get() == ResultadoVenta.VENDIDA) {
                        vendidas.incrementAndGet();
                    }
                }
            });
        }
        esperarFin(5000, h);
        igual(100, vendidas.get(), (lock ? "Lock" : "Monitor") + ": vendidas con 100 entradas", "se vende de más.");
        cerrojoLibre(c);
    }
}
