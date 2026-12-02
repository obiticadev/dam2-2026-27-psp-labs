package estudio.s08;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;

public class PruebaS08 {
    public static void main(String[] args) {
        var e = escenarios();
        e.put("lavar-con-y-sin-lavadora", PruebaS08::lavar);
        e.put("edredon-con-dos-libres", PruebaS08::edredonOk);
        e.put("edredon-con-una-libre-no-se-queda-ninguna", PruebaS08::edredonUna);
        e.put("estres-sin-perder-ni-crear-lavadoras", PruebaS08::estres);
        ejecutar(args, e);
    }

    static void lavar() {
        SemaforoVigilado s = new SemaforoVigilado("lavadoras", 1);
        Lavanderia l = new Lavanderia(s);
        vigilarPausas(s);
        igual(ResultadoLavado.LAVADO, l.lavar(), "lavar con una lavadora libre", "no se consigue la lavadora.");
        balance(s);
        s.acquireUninterruptibly();
        igual(ResultadoLavado.SIN_LAVADORA, l.lavar(), "lavar sin lavadoras libres", "se lava sin lavadora.");
        s.release();
        balance(s);
    }

    static void edredonOk() {
        SemaforoVigilado s = new SemaforoVigilado("lavadoras", 2);
        Lavanderia l = new Lavanderia(s);
        vigilarPausas(s);
        igual(ResultadoLavado.LAVADO, l.lavarEdredon(), "Edredón con dos lavadoras libres", "no se consiguen las dos.");
        comprobar(pausasConRecursos.size() == 1 && pausasConRecursos.get(0).contains("2 permiso"),
                "El edredón no se lavó con dos lavadoras retenidas: " + pausasConRecursos + ".",
                "se lava con una sola lavadora.");
        balance(s);
    }

    static void edredonUna() {
        SemaforoVigilado s = new SemaforoVigilado("lavadoras", 2);
        Lavanderia l = new Lavanderia(s);
        vigilarPausas(s);
        s.acquireUninterruptibly(); // solo queda una libre
        igual(ResultadoLavado.SIN_LAVADORA, l.lavarEdredon(), "Edredón con una sola lavadora libre", "se lava sin tener dos.");
        igual(1, s.availablePermits(), "Lavadoras libres tras fallar el edredón (con 1 libre)",
                "se queda con la primera lavadora al fallar la segunda.");
        s.release();
        balance(s);
    }

    static void estres() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("lavadoras", 3);
        Lavanderia l = new Lavanderia(s);
        vigilarPausas(s);
        Thread[] hilos = new Thread[8];
        for (int i = 0; i < hilos.length; i++) {
            boolean edredon = i % 2 == 0;
            hilos[i] = arrancar("cliente-" + i, () -> {
                for (int v = 0; v < 100; v++) {
                    if (edredon) {
                        l.lavarEdredon();
                    } else {
                        l.lavar();
                    }
                }
            });
        }
        esperarFin(6000, hilos);
        balance(s);
    }
}
