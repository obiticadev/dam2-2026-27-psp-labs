package estudio.s01;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;

public class PruebaS01 {
    public static void main(String[] args) {
        var e = escenarios();
        e.put("secuencial-1000-visitas", PruebaS01::secuencial);
        e.put("escritura-espera-si-otro-tiene-el-permiso", PruebaS01::escrituraEspera);
        e.put("lectura-espera-si-otro-tiene-el-permiso", PruebaS01::lecturaEspera);
        e.put("estres-8-hilos-3-rondas", PruebaS01::estres);
        ejecutar(args, e);
    }

    static void secuencial() {
        SemaforoVigilado s = new SemaforoVigilado("visitas", 1);
        Contador c = new Contador(s);
        for (int i = 0; i < 1000; i++) {
            c.registrarVisita();
        }
        igual(1000, c.leerVisitas(), "Visitas tras 1000 registros en un solo hilo", "registrarVisita no suma exactamente 1.");
        balance(s);
        comprobar(s.adquiridos.get() >= 1001, "Solo hubo " + s.adquiridos.get()
                + " adquisiciones del semáforo en 1001 llamadas.", "algún método no adquiere el semáforo.");
    }

    static void escrituraEspera() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("visitas", 1);
        Contador c = new Contador(s);
        s.acquireUninterruptibly(); // la prueba se queda con el único permiso
        Thread t = arrancar("visitante", c::registrarVisita);
        if (!quedaDetenido(t, 1500)) {
            fallo("registrarVisita terminó (visitas=" + c.visitas
                    + ") mientras otro hilo tenía el único permiso del semáforo.",
                    "no se adquiere el semáforo antes de modificar el contador.");
        }
        igual(0, c.visitas, "Visitas mientras otro hilo tiene el permiso", "se modifica antes de adquirir.");
        s.release();
        esperarFin(2000, t);
        igual(1, c.visitas, "Visitas tras liberar el permiso", "la visita no se registra al conseguir el permiso.");
        balance(s);
    }

    static void lecturaEspera() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("visitas", 1);
        Contador c = new Contador(s);
        s.acquireUninterruptibly();
        Thread t = arrancar("lector", c::leerVisitas);
        if (!quedaDetenido(t, 1500)) {
            fallo("leerVisitas devolvió un valor mientras otro hilo tenía el único permiso.",
                    "la lectura no usa el semáforo; podría ver un valor a medio actualizar.");
        }
        s.release();
        esperarFin(2000, t);
        balance(s);
    }

    static void estres() throws Exception {
        for (int ronda = 1; ronda <= 3; ronda++) {
            SemaforoVigilado s = new SemaforoVigilado("visitas", 1);
            Contador c = new Contador(s);
            Thread[] hilos = new Thread[8];
            for (int i = 0; i < hilos.length; i++) {
                hilos[i] = arrancar("hilo-" + i, () -> {
                    for (int j = 0; j < 20_000; j++) {
                        c.registrarVisita();
                    }
                });
            }
            esperarFin(6000, hilos);
            igual(160_000, c.leerVisitas(), "Ronda " + ronda + ": visitas con 8 hilos x 20000",
                    "se pierden incrementos: visitas++ no está protegido en todos los recorridos.");
            balance(s);
        }
    }
}
