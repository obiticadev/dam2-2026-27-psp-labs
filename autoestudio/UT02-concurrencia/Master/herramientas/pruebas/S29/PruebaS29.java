package estudio.s29;

import static estudio.prueba.Arnes.*;

import estudio.prueba.CerrojoVigilado;
import estudio.prueba.SemaforoVigilado;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public class PruebaS29 {
    static final int N = 9;

    public static void main(String[] args) {
        var e = escenarios();
        for (String tipo : new String[] {"semaforo", "lock", "monitor"}) {
            e.put(tipo + "-tres-resultados", () -> tresResultados(tipo));
            e.put(tipo + "-estres", () -> estres(tipo));
        }
        e.put("semaforo-ocupado-reintenta-sin-retener", PruebaS29::semaforoOcupado);
        e.put("lock-espera-al-cerrojo", PruebaS29::lockEspera);
        e.put("monitor-espera-al-monitor", PruebaS29::monitorEspera);
        ejecutar(args, e);
    }

    static SemaforoVigilado sv;
    static CerrojoVigilado cv;

    static Vestuario crear(String tipo, int libres) {
        sv = new SemaforoVigilado("vestuario", N);
        cv = new CerrojoVigilado("vestuario");
        vigilarPausas(sv);
        Supplier<Vestuario> f = switch (tipo) {
            case "semaforo" -> () -> new VestuarioSemaforo(libres, sv, N);
            case "lock" -> () -> new VestuarioLock(libres, cv);
            default -> () -> new VestuarioMonitor(libres);
        };
        return f.get();
    }

    static void comprobarRecursos() {
        balance(sv);
        cerrojoLibre(cv);
    }

    static void tresResultados(String tipo) {
        Vestuario v = crear(tipo, 1);
        igual(ResultadoTaquilla.ASIGNADA, v.ocupar(), tipo + ": con una libre", "no se asigna.");
        igual(ResultadoTaquilla.LLENO, v.ocupar(), tipo + ": sin libres", "no se distingue LLENO.");
        v.cerrar();
        igual(ResultadoTaquilla.CERRADO, v.ocupar(), tipo + ": cerrado y lleno", "CERRADO debe tener prioridad.");
        igual(0, v.libres(), tipo + ": libres", "se modifica al rechazar.");
        comprobarRecursos();
    }

    static void estres(String tipo) throws Exception {
        Vestuario v = crear(tipo, 3);
        AtomicInteger dentro = new AtomicInteger();
        AtomicInteger maximo = new AtomicInteger();
        Thread[] h = new Thread[8];
        for (int i = 0; i < h.length; i++) {
            h[i] = arrancar("nadador-" + i, () -> {
                for (int r = 0; r < 500; r++) {
                    if (v.ocupar() == ResultadoTaquilla.ASIGNADA) {
                        maximo.accumulateAndGet(dentro.incrementAndGet(), Math::max);
                        dentro.decrementAndGet();
                        v.liberar();
                    }
                }
            });
        }
        esperarFin(6000, h);
        comprobar(maximo.get() <= 3, tipo + ": hubo " + maximo.get() + " taquillas asignadas a la vez con 3.",
                "la asignación no es exclusiva.");
        igual(3, v.libres(), tipo + ": libres al final", "se pierden o crean taquillas.");
        comprobarRecursos();
    }

    static void semaforoOcupado() throws Exception {
        Vestuario v = crear("semaforo", 1);
        sv.acquireUninterruptibly(); // un lector
        ResultadoTaquilla[] r = new ResultadoTaquilla[1];
        Thread t = arrancar("nadador", () -> r[0] = v.ocupar());
        esperarHasta(() -> numeroPausas.get() >= 2, 2000);
        sv.release();
        esperarFin(2000, t);
        igual(ResultadoTaquilla.ASIGNADA, r[0], "semaforo: con un lector y una libre",
                "OCUPADO se trata como LLENO: quedaban taquillas.");
        sinReintentoReteniendo(sv);
        sinPausasConRecursos("la pausa debe hacerse sin permisos.");
        comprobarRecursos();
    }

    static void lockEspera() throws Exception {
        Vestuario v = crear("lock", 1);
        cv.lock();
        Thread t = arrancar("nadador", v::ocupar);
        boolean espera = quedaDetenido(t, 1000);
        cv.unlock();
        esperarFin(2000, t);
        comprobar(espera, "lock: ocupar no esperó al cerrojo.", "falta cerrojo.lock().");
        comprobarRecursos();
    }

    static void monitorEspera() throws Exception {
        Vestuario v = crear("monitor", 1);
        Thread t;
        synchronized (v) {
            t = arrancar("nadador", v::ocupar);
            boolean bloqueado = esperarHasta(() -> t.getState() == Thread.State.BLOCKED, 1000);
            comprobar(bloqueado, "monitor: ocupar no esperó al monitor del vestuario.", "falta synchronized.");
        }
        esperarFin(2000, t);
    }
}
