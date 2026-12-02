package estudio.s14;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;
import java.util.concurrent.CountDownLatch;

public class PruebaS14 {
    static final int N = 12;
    static SemaforoVigilado semBicis, semCierre, semPatinetes;

    static Estacion estacion(int bicis, int patinetes) {
        semBicis = new SemaforoVigilado("bicis", N);
        semCierre = new SemaforoVigilado("cierre", N);
        semPatinetes = new SemaforoVigilado("patinetes", 1);
        Estacion e = new Estacion(bicis, semBicis, N, new Cierre(semCierre, N), new Patinetes(patinetes, semPatinetes));
        vigilarPausas(semBicis, semCierre, semPatinetes);
        return e;
    }

    static void balances() {
        balance(semBicis);
        balance(semCierre);
        balance(semPatinetes);
    }

    public static void main(String[] args) {
        var e = escenarios();
        e.put("hay-bicis-da-bici", PruebaS14::bici);
        e.put("sin-bicis-usa-patinete", PruebaS14::patinete);
        e.put("cerrado-no-consume", PruebaS14::cerrado);
        e.put("ocupado-con-bicis-reintenta-sin-alternativa", PruebaS14::ocupado);
        e.put("cierre-mientras-reintenta", PruebaS14::cierreDuranteReintento);
        e.put("sin-bicis-ni-patinetes-espera-al-cierre", PruebaS14::sinNada);
        e.put("estres-10-usuarios", PruebaS14::estres);
        ejecutar(args, e);
    }

    static void bici() {
        Estacion e = estacion(2, 1);
        igual(ResultadoPrestamo.BICI, e.obtenerBici(), "Resultado con bicis libres", "no se consigue ampliar a N.");
        igual(1, e.bicis, "Bicis tras un préstamo", "no se descuenta exactamente una bici.");
        igual(1, e.patinetes.disponibles, "Patinetes tras conseguir bici", "se usa la alternativa sin necesidad.");
        balances();
    }

    static void patinete() {
        Estacion e = estacion(0, 1);
        igual(ResultadoPrestamo.PATINETE, e.obtenerBici(), "Resultado sin bicis", "no se usa la alternativa.");
        igual(0, e.patinetes.disponibles, "Patinetes tras el préstamo", "no se consume el patinete.");
        balances();
    }

    static void cerrado() {
        Estacion e = estacion(2, 1);
        e.cierre.cerrado = true;
        igual(ResultadoPrestamo.CERRADO, e.obtenerBici(), "Resultado con el servicio cerrado", "no se consulta el cierre.");
        igual(2, e.bicis, "Bicis tras pedir con el servicio cerrado", "se consume aunque está cerrado.");
        igual(1, e.patinetes.disponibles, "Patinetes con el servicio cerrado", "se consume la alternativa estando cerrado.");
        balances();
    }

    static void ocupado() throws Exception {
        Estacion e = estacion(1, 1);
        CountDownLatch dosPausas = new CountDownLatch(2);
        alPausar = ms -> dosPausas.countDown();
        semBicis.acquireUninterruptibly(); // lector externo de bicis
        ResultadoPrestamo[] r = new ResultadoPrestamo[1];
        Thread t = arrancar("usuario", () -> r[0] = e.obtenerBici());
        boolean pausa = aguardar(dosPausas, 3000);
        int patinetesDurante = e.patinetes.disponibles;
        semBicis.release();
        esperarHasta(() -> !t.isAlive(), 2000);
        comprobar(patinetesDurante == 1 && r[0] != ResultadoPrestamo.PATINETE,
                "Se utiliza la alternativa aunque todavía hay existencias (1 bici, solo ocupada).",
                "se trata «no consigo acceso exclusivo» como «no quedan bicis».");
        comprobar(pausa, "Con bicis pero ocupado, el usuario no hizo pausas de reintento.", "no se reintenta.");
        sinReintentoReteniendo(semBicis);
        sinPausasConRecursos("la pausa debe hacerse sin permisos de bicis, cierre ni patinetes.");
        esperarFin(1000, t);
        igual(ResultadoPrestamo.BICI, r[0], "Resultado cuando el lector se va", "no se progresa.");
        balances();
    }

    static void cierreDuranteReintento() throws Exception {
        Estacion e = estacion(1, 1);
        CountDownLatch unaPausa = new CountDownLatch(1);
        alPausar = ms -> unaPausa.countDown();
        semBicis.acquireUninterruptibly();
        ResultadoPrestamo[] r = new ResultadoPrestamo[1];
        Thread t = arrancar("usuario", () -> r[0] = e.obtenerBici());
        comprobar(aguardar(unaPausa, 3000), "El usuario no reintentó con la bici ocupada.", "no se reintenta.");
        e.cierre.cerrar();
        esperarFin(3000, t);
        semBicis.release();
        igual(ResultadoPrestamo.CERRADO, r[0], "Resultado si cierran mientras reintenta",
                "no se vuelve a consultar el cierre en cada vuelta.");
        igual(1, e.bicis, "Bicis tras cerrar durante el reintento", "se consume tras el cierre.");
        balances();
    }

    static void sinNada() throws Exception {
        Estacion e = estacion(0, 0);
        CountDownLatch pausas = new CountDownLatch(3);
        alPausar = ms -> pausas.countDown();
        ResultadoPrestamo[] r = new ResultadoPrestamo[1];
        Thread t = arrancar("usuario", () -> r[0] = e.obtenerBici());
        comprobar(aguardar(pausas, 3000), "Sin bicis ni patinetes, el usuario no reintenta.",
                "no se espera a que haya transporte o cierre.");
        e.cierre.cerrar();
        esperarFin(3000, t);
        igual(ResultadoPrestamo.CERRADO, r[0], "Resultado sin transporte y después cierre", "no se termina al cerrar.");
        balances();
    }

    static void estres() throws Exception {
        Estacion e = estacion(4, 3);
        ResultadoPrestamo[] r = new ResultadoPrestamo[10];
        Thread[] hilos = new Thread[10];
        for (int i = 0; i < hilos.length; i++) {
            int id = i;
            hilos[i] = arrancar("usuario-" + i, () -> r[id] = e.obtenerBici());
        }
        esperarHasta(() -> contar(r, null) <= 3, 4000);
        e.cierre.cerrar();
        esperarFin(4000, hilos);
        igual(4, contar(r, ResultadoPrestamo.BICI), "Usuarios con BICI (4 bicis)", "se presta más o menos de lo que hay.");
        igual(3, contar(r, ResultadoPrestamo.PATINETE), "Usuarios con PATINETE (3 patinetes)",
                "la alternativa no se usa exactamente cuando faltan bicis.");
        igual(3, contar(r, ResultadoPrestamo.CERRADO), "Usuarios con CERRADO", "alguien no termina al cerrar.");
        igual(0, e.bicis, "Bicis al final", "las existencias no cuadran.");
        balances();
    }

    static int contar(ResultadoPrestamo[] r, ResultadoPrestamo valor) {
        int n = 0;
        for (ResultadoPrestamo x : r) {
            if (x == valor) {
                n++;
            }
        }
        return n;
    }
}
