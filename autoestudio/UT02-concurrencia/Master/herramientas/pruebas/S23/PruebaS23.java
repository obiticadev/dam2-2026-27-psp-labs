package estudio.s23;

import static estudio.prueba.Arnes.*;

import estudio.prueba.CerrojoVigilado;
import java.util.concurrent.atomic.AtomicInteger;

public class PruebaS23 {
    static final Inspector TODO_OK = h -> { };

    public static void main(String[] args) {
        var e = escenarios();
        e.put("meter-y-sacar-en-orden", PruebaS23::secuencial);
        e.put("llena-y-vacia-sin-esperar", PruebaS23::llenaVacia);
        e.put("excepcion-del-inspector-libera-el-cerrojo", PruebaS23::excepcion);
        e.put("meter-espera-si-otro-tiene-el-cerrojo", () -> exclusion(true));
        e.put("sacar-espera-si-otro-tiene-el-cerrojo", () -> exclusion(false));
        e.put("estres-4-heladeros-4-ninos", PruebaS23::estres);
        ejecutar(args, e);
    }

    static void secuencial() {
        CerrojoVigilado c = new CerrojoVigilado("nevera");
        Nevera n = new Nevera(3, c, TODO_OK);
        comprobar(n.meter(new Helado("fresa")) && n.meter(new Helado("limón")), "meter devolvió false con hueco.",
                "la condición de capacidad es incorrecta.");
        igual("fresa", n.sacar().sabor, "Primer helado sacado", "no se respeta el orden.");
        igual("limón", n.sacar().sabor, "Segundo helado sacado", "no se respeta el orden.");
        cerrojoLibre(c);
    }

    static void llenaVacia() {
        CerrojoVigilado c = new CerrojoVigilado("nevera");
        Nevera n = new Nevera(1, c, TODO_OK);
        igual(null, n.sacar(), "sacar con la nevera vacía", "no se devuelve null cuando está vacía.");
        n.meter(new Helado("nata"));
        comprobar(!n.meter(new Helado("café")), "meter devolvió true con la nevera llena.", "no se comprueba la capacidad.");
        igual(1, n.helados.size(), "Helados con la nevera llena", "se mete por encima de la capacidad.");
        cerrojoLibre(c);
    }

    static void excepcion() {
        CerrojoVigilado c = new CerrojoVigilado("nevera");
        Nevera n = new Nevera(2, c, h -> {
            throw new IllegalStateException("helado en mal estado");
        });
        Thread t = arrancar("heladero", () -> {
            boolean propagada = false;
            try {
                n.meter(new Helado("pistacho"));
            } catch (IllegalStateException ex) {
                propagada = true;
            }
            comprobar(propagada, "La excepción del inspector no llegó a quien llamó a meter.",
                    "se captura y se oculta la excepción.");
        });
        try {
            esperarFin(2000, t);
        } catch (InterruptedException ex) {
            fallo("interrumpido", "");
        }
        cerrojoLibre(c);
        igual(0, n.helados.size(), "Helados tras una revisión fallida", "se guarda el helado antes de revisarlo.");
    }

    static void exclusion(boolean meter) throws Exception {
        CerrojoVigilado c = new CerrojoVigilado("nevera");
        Nevera n = new Nevera(2, c, TODO_OK);
        n.helados.add(new Helado("fresa"));
        c.lock(); // la prueba tiene el cerrojo
        Thread t = arrancar("hilo", () -> {
            if (meter) {
                n.meter(new Helado("limón"));
            } else {
                n.sacar();
            }
        });
        boolean espera = quedaDetenido(t, 1500);
        int durante = n.helados.size();
        c.unlock();
        esperarFin(2000, t);
        String metodo = meter ? "meter" : "sacar";
        comprobar(espera && durante == 1, metodo + " terminó (helados=" + durante
                + ") mientras otro hilo tenía el cerrojo.", "falta cerrojo.lock() antes de tocar la nevera.");
        cerrojoLibre(c);
    }

    static void estres() throws Exception {
        CerrojoVigilado c = new CerrojoVigilado("nevera");
        Nevera n = new Nevera(5, c, TODO_OK);
        AtomicInteger comidos = new AtomicInteger();
        Thread[] hilos = new Thread[8];
        for (int i = 0; i < 4; i++) {
            hilos[i] = arrancar("heladero-" + i, () -> {
                int hechos = 0;
                while (hechos < 250) {
                    if (n.meter(new Helado("x"))) {
                        hechos++;
                    }
                    Thread.yield();
                }
            });
            hilos[4 + i] = arrancar("niño-" + i, () -> {
                int hechos = 0;
                while (hechos < 250) {
                    if (n.sacar() != null) {
                        hechos++;
                        comidos.incrementAndGet();
                    }
                    Thread.yield();
                }
            });
        }
        esperarFin(6000, hilos);
        igual(1000, comidos.get(), "Helados comidos", "se pierden o duplican helados.");
        igual(0, n.helados.size(), "Helados al final", "la nevera no cuadra.");
        cerrojoLibre(c);
    }
}
