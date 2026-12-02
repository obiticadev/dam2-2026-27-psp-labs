package estudio.s18;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;

public class PruebaS18 {
    public static void main(String[] args) {
        var e = escenarios();
        e.put("lleno-y-vacio", PruebaS18::secuencial);
        e.put("meter-espera-al-mutex", () -> espera(true));
        e.put("sacar-espera-al-mutex", () -> espera(false));
        e.put("estres-4-y-4", PruebaS18::estres);
        ejecutar(args, e);
    }

    static void secuencial() {
        SemaforoVigilado s = new SemaforoVigilado("mutex", 1);
        DispensadorMutex d = new DispensadorMutex(2, 0, s);
        igual(ResultadoOperacion.VACIO, d.sacar(), "sacar vacío", "no se distingue VACIO.");
        igual(ResultadoOperacion.HECHO, d.meter(), "meter con hueco", "no se mete.");
        igual(ResultadoOperacion.HECHO, d.meter(), "meter con hueco", "no se mete.");
        igual(ResultadoOperacion.LLENO, d.meter(), "meter lleno", "no se distingue LLENO.");
        igual(2, d.unidades, "Unidades", "no cuadran.");
        balance(s);
    }

    static void espera(boolean meter) throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("mutex", 1);
        DispensadorMutex d = new DispensadorMutex(3, 1, s);
        s.acquireUninterruptibly();
        Thread t = arrancar("hilo", () -> {
            if (meter) {
                d.meter();
            } else {
                d.sacar();
            }
        });
        boolean espera = quedaDetenido(t, 1000);
        int durante = d.unidades;
        s.release();
        esperarFin(2000, t);
        comprobar(espera && durante == 1, (meter ? "meter" : "sacar") + " modificó (unidades=" + durante
                + ") mientras otro hilo tenía el mutex.", "no se adquiere el mutex.");
        balance(s);
    }

    static void estres() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("mutex", 1);
        DispensadorMutex d = new DispensadorMutex(5, 0, s);
        Thread[] hilos = new Thread[8];
        for (int i = 0; i < 8; i++) {
            boolean repone = i < 4;
            hilos[i] = arrancar("hilo-" + i, () -> {
                int hechos = 0;
                while (hechos < 2000) {
                    if ((repone ? d.meter() : d.sacar()) == ResultadoOperacion.HECHO) {
                        hechos++;
                    }
                    Thread.yield();
                }
            });
        }
        esperarFin(6000, hilos);
        igual(0, d.unidades, "Unidades al final", "se pierden o duplican operaciones.");
        balance(s);
    }
}
