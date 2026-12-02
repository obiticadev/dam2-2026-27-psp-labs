package estudio.s17;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;
import java.util.concurrent.CountDownLatch;

public class PruebaS17 {
    static SemaforoVigilado mc, mb;

    static Alquiler alquiler(int cascos, int bicis) {
        mc = new SemaforoVigilado("cascos", 1);
        mb = new SemaforoVigilado("bicis", 1);
        return new Alquiler(cascos, bicis, mc, mb);
    }

    public static void main(String[] args) {
        var e = escenarios();
        e.put("equipo-completo-y-devolucion", PruebaS17::basico);
        e.put("falta-uno-no-consume-el-otro", PruebaS17::parcial);
        e.put("obtener-y-devolver-a-la-vez-sin-interbloqueo", PruebaS17::orden);
        e.put("estres-conserva-unidades", PruebaS17::estres);
        ejecutar(args, e);
    }

    static void basico() {
        Alquiler a = alquiler(1, 1);
        igual(ResultadoEquipo.EQUIPO, a.obtenerEquipo(), "Con casco y bici", "no se consumen los dos.");
        comprobar(a.cascos == 0 && a.bicis == 0, "Quedan " + a.cascos + " cascos y " + a.bicis + " bicis.", "no se descuentan.");
        a.devolverEquipo();
        comprobar(a.cascos == 1 && a.bicis == 1, "Tras devolver: " + a.cascos + " cascos y " + a.bicis + " bicis.",
                "devolver no suma uno de cada.");
        balance(mc);
        balance(mb);
    }

    static void parcial() {
        Alquiler a = alquiler(1, 0);
        igual(ResultadoEquipo.SIN_EQUIPO, a.obtenerEquipo(), "Con casco y sin bici", "se entrega equipo incompleto.");
        igual(1, a.cascos, "Cascos cuando falta la bici", "se consume el casco aunque no hay bici.");
        balance(mc);
        balance(mb);
    }

    /** A obtiene y B devuelve. Cuando A tiene su primer mutex, la prueba deja a B avanzar hasta coger otro. */
    static void orden() throws Exception {
        Alquiler a = alquiler(2, 2);
        CountDownLatch bTieneUno = new CountDownLatch(1);
        Thread[] h = new Thread[2];
        h[1] = hilo("devuelve-B", a::devolverEquipo);
        h[0] = hilo("obtiene-A", a::obtenerEquipo);
        java.util.function.BiConsumer<String, Integer> gancho = (op, n) -> {
            Thread yo = Thread.currentThread();
            if (op.startsWith("acquire")) {
                if (yo == h[1]) {
                    bTieneUno.countDown();
                } else if (yo == h[0] && h[1].getState() == Thread.State.NEW) {
                    h[1].start();
                    aguardar(bTieneUno, 500); // con el orden correcto, B espera y esto vence
                }
            }
        };
        mc.gancho = gancho;
        mb.gancho = gancho;
        h[0].start();
        esperarFin(3000, h);
        comprobar(a.cascos == 2 && a.bicis == 2, "Tras obtener y devolver: " + a.cascos + " cascos, " + a.bicis + " bicis.",
                "no se conservan las unidades.");
        balance(mc);
        balance(mb);
    }

    static void estres() throws Exception {
        Alquiler a = alquiler(3, 3);
        Thread[] hilos = new Thread[6];
        for (int i = 0; i < hilos.length; i++) {
            hilos[i] = arrancar("cliente-" + i, () -> {
                for (int v = 0; v < 500; v++) {
                    if (a.obtenerEquipo() == ResultadoEquipo.EQUIPO) {
                        a.devolverEquipo();
                    }
                }
            });
        }
        esperarFin(6000, hilos);
        comprobar(a.cascos == 3 && a.bicis == 3, "Al final: " + a.cascos + " cascos y " + a.bicis + " bicis.",
                "se pierden o crean unidades.");
        balance(mc);
        balance(mb);
    }
}
