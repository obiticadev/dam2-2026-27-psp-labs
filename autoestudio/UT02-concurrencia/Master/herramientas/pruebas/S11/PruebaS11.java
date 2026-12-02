package estudio.s11;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;
import java.util.concurrent.atomic.AtomicBoolean;

public class PruebaS11 {
    static final int N = 4;

    public static void main(String[] args) {
        var e = escenarios();
        e.put("meter-hasta-lleno-y-sacar-hasta-vacio", PruebaS11::secuencial);
        e.put("lector-externo-impide-meter", () -> lectorExterno(true));
        e.put("lector-externo-impide-sacar", () -> lectorExterno(false));
        e.put("lleno-y-vacio-no-piden-ni-pierden-permisos", PruebaS11::llenoVacio);
        e.put("estres-4-reponedores-4-clientes", PruebaS11::estres);
        ejecutar(args, e);
    }

    static void secuencial() {
        SemaforoVigilado s = new SemaforoVigilado("dispensador", N);
        Dispensador d = new Dispensador(3, 0, s, N);
        for (int i = 0; i < 3; i++) {
            igual(ResultadoIntento.HECHO, d.meter(), "meter con hueco y sin competencia", "no se consigue ampliar a N.");
        }
        igual(ResultadoIntento.LLENO, d.meter(), "meter con el dispensador lleno", "no se distingue LLENO.");
        for (int i = 0; i < 3; i++) {
            igual(ResultadoIntento.HECHO, d.sacar(), "sacar con unidades y sin competencia", "no se consigue ampliar a N.");
        }
        igual(ResultadoIntento.VACIO, d.sacar(), "sacar con el dispensador vacío", "no se distingue VACIO.");
        igual(0, d.unidades, "Unidades al final", "meter/sacar no suman o restan exactamente 1.");
        balance(s);
    }

    static void lectorExterno(boolean meter) throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("dispensador", N);
        Dispensador d = new Dispensador(3, 1, s, N);
        s.acquireUninterruptibly(); // un lector externo conserva 1 permiso
        ResultadoIntento[] r = new ResultadoIntento[1];
        Thread t = arrancar(meter ? "reponedor" : "cliente", () -> r[0] = meter ? d.meter() : d.sacar());
        boolean espera = quedaDetenido(t, 800);
        int disponiblesConLector = s.availablePermits();
        int unidades = d.unidades;
        s.release();
        esperarFin(2000, t);
        String metodo = meter ? "meter" : "sacar";
        comprobar(!espera, metodo + " se quedó esperando mientras otro hilo conservaba un permiso de lectura.",
                "se esperan los N-1 con acquire; debe intentarse sin esperar (tryAcquire) y devolver OCUPADO.");
        comprobar(unidades == 1, "Se modificaron las unidades (" + unidades
                + ") mientras otro hilo conservaba un permiso de lectura.",
                "la escritura no exige los N permisos del protocolo.");
        igual(ResultadoIntento.OCUPADO, r[0], "Resultado de " + metodo + " con un lector dentro",
                "no se distingue OCUPADO de LLENO/VACIO.");
        comprobar(disponiblesConLector == N - 1, "Con el lector dentro, tras " + metodo + " había "
                + disponiblesConLector + " permisos libres en vez de " + (N - 1) + ".",
                "el recorrido OCUPADO no devuelve el permiso de lectura.");
        balance(s);
    }

    static void llenoVacio() {
        SemaforoVigilado s = new SemaforoVigilado("dispensador", N);
        Dispensador lleno = new Dispensador(2, 2, s, N);
        igual(ResultadoIntento.LLENO, lleno.meter(), "meter con el dispensador lleno", "no se comprueba el hueco.");
        balance(s);
        comprobar(s.adquiridos.get() == 1, "Con el dispensador lleno se adquirieron " + s.adquiridos.get()
                + " permisos en vez de 1.", "se piden los N-1 antes de comprobar que hay hueco.");
        SemaforoVigilado s2 = new SemaforoVigilado("dispensador", N);
        Dispensador vacio = new Dispensador(2, 0, s2, N);
        igual(ResultadoIntento.VACIO, vacio.sacar(), "sacar con el dispensador vacío", "no se comprueba que haya unidades.");
        balance(s2);
        comprobar(s2.adquiridos.get() == 1, "Con el dispensador vacío se adquirieron " + s2.adquiridos.get()
                + " permisos en vez de 1.", "se piden los N-1 antes de comprobar que hay unidades.");
    }

    static void estres() throws Exception {
        int hilosPorTipo = 4;
        SemaforoVigilado s = new SemaforoVigilado("dispensador", 2 * hilosPorTipo + 1);
        Dispensador d = new Dispensador(5, 0, s, 2 * hilosPorTipo + 1);
        AtomicBoolean fuera = new AtomicBoolean(false);
        AtomicBoolean seguir = new AtomicBoolean(true);
        Thread[] hilos = new Thread[2 * hilosPorTipo];
        for (int i = 0; i < hilos.length; i++) {
            boolean repone = i < hilosPorTipo;
            hilos[i] = arrancar((repone ? "reponedor-" : "cliente-") + i, () -> {
                int hechos = 0;
                while (hechos < 300) {
                    if ((repone ? d.meter() : d.sacar()) == ResultadoIntento.HECHO) {
                        hechos++;
                    }
                    Thread.yield();
                }
            });
        }
        Thread observador = arrancar("observador", () -> {
            while (seguir.get()) {
                int u = d.leerUnidades();
                if (u < 0 || u > 5) {
                    fuera.set(true);
                }
            }
        });
        esperarFin(7000, hilos);
        seguir.set(false);
        esperarFin(1000, observador);
        comprobar(!fuera.get(), "Un lector vio unidades fuera de [0, capacidad].", "alguna escritura no es exclusiva.");
        igual(0, d.unidades, "Unidades tras 1200 metidas y 1200 sacadas", "se pierden o duplican modificaciones.");
        balance(s);
    }
}
