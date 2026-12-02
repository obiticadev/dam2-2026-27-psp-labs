package estudio.s10;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;

public class PruebaS10 {
    static final int N = 5;

    public static void main(String[] args) {
        var e = escenarios();
        e.put("leer-y-cambiar", PruebaS10::basico);
        e.put("lectura-pasa-con-otros-lectores-dentro", PruebaS10::lecturaConcurrente);
        e.put("cambio-espera-a-que-salgan-los-lectores", PruebaS10::cambioEspera);
        e.put("estres-lectores-y-reloj", PruebaS10::estres);
        ejecutar(args, e);
    }

    static void basico() {
        SemaforoVigilado s = new SemaforoVigilado("pizarra", N);
        Pizarra p = new Pizarra(s, N);
        igual(Fase.MANANA, p.leerFase(), "Fase inicial", "no se lee el atributo.");
        p.cambiarFase(Fase.NOCHE);
        igual(Fase.NOCHE, p.leerFase(), "Fase tras cambiarla", "no se asigna.");
        balance(s);
    }

    static void lecturaConcurrente() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("pizarra", N);
        Pizarra p = new Pizarra(s, N);
        s.acquireUninterruptibly(N - 1); // N-1 lectores dentro
        Thread t = arrancar("lector", p::leerFase);
        boolean espera = quedaDetenido(t, 1000);
        s.release(N - 1);
        esperarFin(2000, t);
        comprobar(!espera, "leerFase se quedó esperando aunque quedaba un permiso de lectura libre.",
                "la lectura pide más de 1 permiso (¿los N?): impide leer a la vez.");
        balance(s);
    }

    static void cambioEspera() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("pizarra", N);
        Pizarra p = new Pizarra(s, N);
        s.acquireUninterruptibly(); // un lector dentro
        Thread t = arrancar("reloj", () -> p.cambiarFase(Fase.TARDE));
        boolean espera = quedaDetenido(t, 1000);
        Fase durante = p.fase;
        s.release();
        esperarFin(2000, t);
        comprobar(espera && durante == Fase.MANANA, "cambiarFase escribió (fase=" + durante
                + ") con un lector dentro.", "la escritura no exige los N permisos.");
        igual(Fase.TARDE, p.fase, "Fase cuando sale el lector", "el cambio no se aplica al conseguir los N.");
        balance(s);
    }

    static void estres() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("pizarra", N);
        Pizarra p = new Pizarra(s, N);
        Thread[] hilos = new Thread[5];
        for (int i = 0; i < 4; i++) {
            hilos[i] = arrancar("lector-" + i, () -> {
                for (int v = 0; v < 3000; v++) {
                    comprobar(p.leerFase() != null, "Se leyó una fase nula.", "lectura sin protección.");
                }
            });
        }
        hilos[4] = arrancar("reloj", () -> {
            for (int v = 0; v < 300; v++) {
                p.cambiarFase(Fase.values()[v % 3]);
            }
        });
        esperarFin(6000, hilos);
        balance(s);
    }
}
