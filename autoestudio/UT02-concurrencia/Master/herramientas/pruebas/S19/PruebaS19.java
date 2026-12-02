package estudio.s19;

import static estudio.prueba.Arnes.*;

public class PruebaS19 {
    public static void main(String[] args) {
        var e = escenarios();
        e.put("ingresar-estres", PruebaS19::ingresar);
        e.put("registrar-formatea-fuera-y-anade-dentro", PruebaS19::registrar);
        e.put("contador-global-usa-un-monitor-comun", PruebaS19::monitorClase);
        e.put("contador-global-estres-con-dos-cuentas", PruebaS19::globalEstres);
        ejecutar(args, e);
    }

    static void ingresar() throws Exception {
        Cuenta c = new Cuenta();
        Thread[] h = new Thread[8];
        for (int i = 0; i < h.length; i++) {
            h[i] = arrancar("hilo-" + i, () -> {
                for (int v = 0; v < 20_000; v++) {
                    c.ingresar(1);
                }
            });
        }
        esperarFin(6000, h);
        igual(160_000, c.saldo, "Saldo tras 160000 ingresos de 1", "se pierden ingresos.");
    }

    static void registrar() throws Exception {
        Cuenta c = new Cuenta();
        vigilarPausas(c);
        Thread t = arrancar("registra", () -> c.registrarMovimiento("cuota"));
        esperarFin(2000, t);
        sinPausasConRecursos("el formateo lento se hace dentro del bloque synchronized: bloquea la cuenta sin necesidad.");
        igual(java.util.List.of("[CUOTA]"), c.historial, "Historial", "no se añade la línea formateada.");
        Thread t2;
        synchronized (c) { // la prueba tiene el monitor de la cuenta
            t2 = arrancar("registra-2", () -> c.registrarMovimiento("luz"));
            boolean bloqueado = esperarHasta(() -> t2.getState() == Thread.State.BLOCKED, 1500);
            comprobar(bloqueado && c.historial.size() == 1, "registrarMovimiento añadió al historial sin el monitor de la cuenta.",
                    "la lista se modifica fuera del bloque synchronized(this).");
        }
        esperarFin(2000, t2);
    }

    static void monitorClase() throws Exception {
        Cuenta c = new Cuenta();
        Thread t;
        synchronized (Cuenta.class) {
            t = arrancar("cuenta", c::contarOperacion);
            boolean bloqueado = esperarHasta(() -> t.getState() == Thread.State.BLOCKED, 1000);
            comprobar(bloqueado, "contarOperacion no esperó al monitor Cuenta.class (estado " + t.getState() + ").",
                    "se sincroniza sobre otro objeto (this u otro): cada cuenta tendría su propio cerrojo para un dato común.");
        }
        esperarFin(2000, t);
    }

    static void globalEstres() throws Exception {
        Cuenta[] cuentas = {new Cuenta(), new Cuenta(), new Cuenta(), new Cuenta()};
        Thread[] h = new Thread[8];
        for (int i = 0; i < h.length; i++) {
            Cuenta c = cuentas[i % 4];
            h[i] = arrancar("hilo-" + i, () -> {
                for (int v = 0; v < 20_000; v++) {
                    c.contarOperacion();
                }
            });
        }
        esperarFin(6000, h);
        igual(160_000, Cuenta.operacionesGlobales, "Operaciones globales con 4 cuentas",
                "el monitor no es común a todas las cuentas.");
    }
}
