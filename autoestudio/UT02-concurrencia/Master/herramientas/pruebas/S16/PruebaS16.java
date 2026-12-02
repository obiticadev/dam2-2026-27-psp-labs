package estudio.s16;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;

public class PruebaS16 {
    static final int N = 6;
    static SemaforoVigilado so, sc;

    static Cocina cocina(int ollas, Registro registro) {
        so = new SemaforoVigilado("ollas", N);
        sc = new SemaforoVigilado("cierre", N);
        vigilarPausas(so, sc);
        return new Cocina(ollas, so, N, new Cierre(sc, N), registro);
    }

    static final Registro NADA = s -> { };

    public static void main(String[] args) {
        var e = escenarios();
        e.put("olla-preparada-sin-permisos", PruebaS16::normal);
        e.put("agotadas-no-reintenta", PruebaS16::agotadas);
        e.put("cerrada-antes-no-consume", PruebaS16::cerradaAntes);
        e.put("cierre-durante-preparacion-devuelve-la-olla", PruebaS16::cierreDurante);
        e.put("excepcion-del-registro-libera-todo", PruebaS16::excepcion);
        e.put("ocupado-reintenta-y-devolver-progresa", PruebaS16::ocupado);
        ejecutar(args, e);
    }

    static void normal() {
        Cocina c = cocina(2, NADA);
        igual(ResultadoOlla.OLLA, c.obtenerOlla(), "Resultado con ollas libres", "no se consigue la olla.");
        igual(1, c.ollas, "Ollas tras retirar una", "no se descuenta.");
        igual(java.util.List.of(Cocina.PREPARACION_MS), java.util.List.copyOf(pausasPedidas),
                "Pausas pedidas (ms)", "la preparación debe ser exactamente PREPARACION_MS milisegundos (1,5 s).");
        sinPausasConRecursos("la preparación debe hacerse tras devolver los permisos de ollas.");
        balance(so);
        balance(sc);
    }

    static void agotadas() {
        Cocina c = cocina(0, NADA);
        igual(ResultadoOlla.AGOTADAS, c.obtenerOlla(), "Resultado sin ollas", "no se distingue AGOTADAS.");
        igual(0, pausasPedidas.size(), "Pausas sin ollas", "se reintenta con las ollas agotadas.");
        balance(so);
    }

    static void cerradaAntes() {
        Cocina c = cocina(2, NADA);
        c.cierre.cerrado = true;
        igual(ResultadoOlla.CERRADA, c.obtenerOlla(), "Resultado con el concurso cerrado", "no se consulta el cierre.");
        igual(2, c.ollas, "Ollas con el concurso cerrado", "se consume estando cerrado.");
        balance(so);
    }

    static void cierreDurante() {
        Cocina c = cocina(2, NADA);
        alPausar = ms -> {
            if (ms == Cocina.PREPARACION_MS) {
                c.cierre.cerrar(); // cierra justo mientras se prepara
            }
        };
        igual(ResultadoOlla.CERRADA, c.obtenerOlla(), "Resultado si cierran durante la preparación",
                "no se vuelve a consultar el cierre tras preparar.");
        igual(2, c.ollas, "Ollas tras cerrar durante la preparación",
                "la olla retirada no se devuelve: se pierde la unidad.");
        balance(so);
        balance(sc);
    }

    static void excepcion() {
        Cocina c = cocina(2, s -> {
            throw new IllegalStateException("registro lleno");
        });
        boolean propagada = false;
        try {
            c.obtenerOlla();
        } catch (IllegalStateException ex) {
            propagada = true;
        }
        comprobar(propagada, "La excepción del registro no llegó a quien llamó.", "se captura y se oculta.");
        igual(2, c.ollas, "Ollas tras fallar el registro", "se descuenta antes de anotar o aunque falle.");
        balance(so);
    }

    static void ocupado() throws Exception {
        Cocina c = cocina(1, NADA);
        so.acquireUninterruptibly(); // lector externo
        ResultadoOlla[] r = new ResultadoOlla[1];
        Thread t = arrancar("concursante", () -> r[0] = c.obtenerOlla());
        esperarHasta(() -> numeroPausas.get() >= 2, 2000);
        so.release();
        esperarFin(2000, t);
        igual(ResultadoOlla.OLLA, r[0], "Resultado cuando el lector se va", "no se progresa.");
        sinReintentoReteniendo(so);
        so.acquireUninterruptibly(); // otra vez ocupado: devolver debe reintentar y acabar
        Thread d = arrancar("devuelve", c::devolverOlla);
        esperarHasta(() -> numeroPausas.get() >= 5, 2000);
        so.release();
        esperarFin(2000, d);
        igual(1, c.ollas, "Ollas tras devolver", "devolverOlla no suma o no termina.");
        sinReintentoReteniendo(so);
        balance(so);
    }
}
