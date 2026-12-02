package estudio.s15;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;
import java.util.concurrent.CountDownLatch;

public class PruebaS15 {
    static final int N = 10;
    static SemaforoVigilado sp, sc, st;

    static Biblioteca biblioteca(int portatiles, int tablets) {
        sp = new SemaforoVigilado("portátiles", N);
        sc = new SemaforoVigilado("cierre", N);
        st = new SemaforoVigilado("tablets", 1);
        vigilarPausas(sp, sc, st);
        return new Biblioteca(portatiles, tablets, sp, sc, st, N);
    }

    static void balances() {
        balance(sp);
        balance(sc);
        balance(st);
    }

    public static void main(String[] args) {
        var e = escenarios();
        e.put("auxiliar-haCerrado", PruebaS15::auxCierre);
        e.put("auxiliar-intentarRetirarPortatil", PruebaS15::auxIntento);
        e.put("auxiliar-prestarTablet", PruebaS15::auxTablet);
        e.put("portatil-tablet-cerrada", PruebaS15::tresResultados);
        e.put("ocupado-no-usa-tablet", PruebaS15::ocupado);
        e.put("sin-nada-espera-al-cierre", PruebaS15::sinNada);
        e.put("estres-8-estudiantes", PruebaS15::estres);
        ejecutar(args, e);
    }

    static void auxCierre() throws Exception {
        Biblioteca b = biblioteca(1, 1);
        comprobar(!b.haCerrado(), "haCerrado() es true al empezar.", "lectura incorrecta.");
        sc.acquireUninterruptibly(N - 1);
        Thread t = arrancar("lector", b::haCerrado);
        boolean espera = quedaDetenido(t, 800);
        sc.release(N - 1);
        esperarFin(1000, t);
        comprobar(!espera, "haCerrado() esperó con un permiso libre.", "la consulta de cierre pide más de 1 permiso.");
        b.cerrar();
        comprobar(b.haCerrado(), "haCerrado() es false tras cerrar.", "lectura incorrecta.");
        balances();
    }

    static void auxIntento() throws Exception {
        Biblioteca b = biblioteca(1, 0);
        sp.acquireUninterruptibly();
        IntentoPortatil[] r = new IntentoPortatil[1];
        Thread t = arrancar("estudiante", () -> r[0] = b.intentarRetirarPortatil());
        boolean espera = quedaDetenido(t, 800);
        sp.release();
        esperarFin(1000, t);
        comprobar(!espera, "intentarRetirarPortatil esperó con un lector dentro.", "se usa acquire para los N-1.");
        igual(IntentoPortatil.OCUPADO, r[0], "Intento con un lector dentro", "no se distingue OCUPADO.");
        igual(1, b.portatiles, "Portátiles tras OCUPADO", "se modifica sin los N permisos.");
        igual(IntentoPortatil.RETIRADO, b.intentarRetirarPortatil(), "Intento sin competencia", "no se amplía a N.");
        igual(IntentoPortatil.AGOTADO, b.intentarRetirarPortatil(), "Intento sin portátiles", "no se distingue AGOTADO.");
        balances();
    }

    static void auxTablet() {
        Biblioteca b = biblioteca(0, 1);
        comprobar(b.prestarTablet(), "prestarTablet() falló con una tablet.", "condición incorrecta.");
        comprobar(!b.prestarTablet(), "prestarTablet() prestó sin tablets.", "no se comprueba que queden.");
        igual(0, b.tablets, "Tablets al final", "no se descuenta bien.");
        balances();
    }

    static void tresResultados() {
        Biblioteca b = biblioteca(1, 1);
        igual(ResultadoBiblioteca.PORTATIL, b.obtenerPortatil(), "Primera petición", "no se retira el portátil.");
        igual(ResultadoBiblioteca.TABLET, b.obtenerPortatil(), "Sin portátiles", "no se usa la alternativa.");
        b.cerrar();
        igual(ResultadoBiblioteca.CERRADA, b.obtenerPortatil(), "Con la biblioteca cerrada", "no se consulta el cierre.");
        balances();
    }

    static void ocupado() throws Exception {
        Biblioteca b = biblioteca(1, 1);
        CountDownLatch dos = new CountDownLatch(2);
        alPausar = ms -> dos.countDown();
        sp.acquireUninterruptibly();
        ResultadoBiblioteca[] r = new ResultadoBiblioteca[1];
        Thread t = arrancar("estudiante", () -> r[0] = b.obtenerPortatil());
        aguardar(dos, 2000);
        int tabletsDurante = b.tablets;
        sp.release();
        esperarFin(2000, t);
        comprobar(tabletsDurante == 1 && r[0] == ResultadoBiblioteca.PORTATIL,
                "Se utiliza la alternativa aunque todavía hay existencias (resultado " + r[0] + ").",
                "OCUPADO se trata como AGOTADO.");
        sinReintentoReteniendo(sp);
        sinPausasConRecursos("la pausa debe hacerse sin permisos.");
        balances();
    }

    static void sinNada() throws Exception {
        Biblioteca b = biblioteca(0, 0);
        ResultadoBiblioteca[] r = new ResultadoBiblioteca[1];
        Thread t = arrancar("estudiante", () -> r[0] = b.obtenerPortatil());
        esperarHasta(() -> numeroPausas.get() >= 3, 2000);
        b.cerrar();
        esperarFin(2000, t);
        igual(ResultadoBiblioteca.CERRADA, r[0], "Sin portátiles ni tablets y después cierre", "no termina al cerrar.");
        balances();
    }

    static void estres() throws Exception {
        Biblioteca b = biblioteca(3, 2);
        ResultadoBiblioteca[] r = new ResultadoBiblioteca[8];
        Thread[] hilos = new Thread[8];
        for (int i = 0; i < 8; i++) {
            int id = i;
            hilos[i] = arrancar("estudiante-" + i, () -> r[id] = b.obtenerPortatil());
        }
        esperarHasta(() -> {
            int sin = 0;
            for (ResultadoBiblioteca x : r) {
                sin += x == null ? 1 : 0;
            }
            return sin <= 3;
        }, 4000);
        b.cerrar();
        esperarFin(4000, hilos);
        int p = 0, t = 0, c = 0;
        for (ResultadoBiblioteca x : r) {
            p += x == ResultadoBiblioteca.PORTATIL ? 1 : 0;
            t += x == ResultadoBiblioteca.TABLET ? 1 : 0;
            c += x == ResultadoBiblioteca.CERRADA ? 1 : 0;
        }
        comprobar(p == 3 && t == 2 && c == 3, "Resultados: " + p + " portátiles, " + t + " tablets, " + c + " cerradas.",
                "se presta más o menos de lo que hay, o alguien no termina.");
        balances();
    }
}
