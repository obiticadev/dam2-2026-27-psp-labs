package estudio.s27;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;
import java.util.concurrent.CountDownLatch;

public class PruebaS27 {
    static final int N = 10;
    static SemaforoVigilado se, sr, sc, sm;

    static EstacionEsqui estacion(int esquis, int raquetas) {
        se = new SemaforoVigilado("esquís", N);
        sr = new SemaforoVigilado("récord", N);
        sc = new SemaforoVigilado("cierre", N);
        sm = new SemaforoVigilado("raquetas", 1);
        vigilarPausas(se, sr, sc, sm);
        return new EstacionEsqui(esquis, raquetas, se, sr, sc, sm, N);
    }

    static void balances() {
        balance(se);
        balance(sr);
        balance(sc);
        balance(sm);
    }

    public static void main(String[] args) {
        var e = escenarios();
        e.put("equipo-tres-resultados", PruebaS27::tresResultados);
        e.put("equipo-ocupado-no-usa-raquetas", PruebaS27::ocupado);
        e.put("record-solo-amplia-si-supera", PruebaS27::recordNoSupera);
        e.put("record-ocupado-reintenta-sin-retener", PruebaS27::recordOcupado);
        e.put("estres-integrado-con-cierre", PruebaS27::estres);
        ejecutar(args, e);
    }

    static void tresResultados() {
        EstacionEsqui e = estacion(1, 1);
        igual(ResultadoEsqui.ESQUIS, e.obtenerEquipo(), "Con esquís", "no se retiran.");
        igual(ResultadoEsqui.RAQUETAS, e.obtenerEquipo(), "Sin esquís", "no se usa la alternativa.");
        e.cerrar();
        igual(ResultadoEsqui.CERRADA, e.obtenerEquipo(), "Cerrada", "no se consulta el cierre.");
        balances();
    }

    static void ocupado() throws Exception {
        EstacionEsqui e = estacion(1, 1);
        se.acquireUninterruptibly();
        ResultadoEsqui[] r = new ResultadoEsqui[1];
        Thread t = arrancar("esquiador", () -> r[0] = e.obtenerEquipo());
        esperarHasta(() -> numeroPausas.get() >= 2, 2000);
        int raquetasDurante = e.raquetas;
        se.release();
        esperarFin(2000, t);
        comprobar(raquetasDurante == 1 && r[0] == ResultadoEsqui.ESQUIS,
                "Se utiliza la alternativa aunque todavía hay existencias (resultado " + r[0] + ").",
                "ocupado se trata como agotado.");
        sinReintentoReteniendo(se);
        sinPausasConRecursos("las pausas deben hacerse sin permisos.");
        balances();
    }

    static void recordNoSupera() {
        EstacionEsqui e = estacion(0, 0);
        e.registrarPuntuacion(50);
        igual(50, e.record, "Récord tras 50", "no se guarda.");
        int antes = sr.adquiridos.get();
        e.registrarPuntuacion(50);
        e.registrarPuntuacion(10);
        balances();
        igual(2, sr.adquiridos.get() - antes, "Permisos de récord pedidos por dos puntuaciones que no superan",
                "se amplía a N aunque no haya que modificar.");
        igual(50, e.record, "Récord tras 50 y 10", "se sobrescribe con un valor menor o igual.");
    }

    static void recordOcupado() throws Exception {
        EstacionEsqui e = estacion(0, 0);
        sr.acquireUninterruptibly(); // lector del récord
        CountDownLatch pausas = new CountDownLatch(2);
        alPausar = ms -> pausas.countDown();
        Thread t = arrancar("esquiador", () -> e.registrarPuntuacion(80));
        boolean reintenta = aguardar(pausas, 2000);
        sr.release();
        esperarFin(2000, t);
        comprobar(reintenta, "Con un lector dentro, registrarPuntuacion no reintentó con pausas.",
                "falta repetir cuando la ampliación falla, o se repite sin pausa.");
        sinReintentoReteniendo(sr);
        sinPausasConRecursos("la pausa debe hacerse tras devolver el permiso de lectura.");
        igual(80, e.record, "Récord cuando el lector se va", "no se progresa.");
        balances();
    }

    static void estres() throws Exception {
        EstacionEsqui e = estacion(3, 2);
        ResultadoEsqui[] r = new ResultadoEsqui[8];
        Thread[] h = new Thread[8];
        for (int i = 0; i < 8; i++) {
            int id = i;
            h[i] = arrancar("esquiador-" + i, () -> {
                r[id] = e.obtenerEquipo();
                for (int p = 0; p < 200; p++) {
                    e.registrarPuntuacion(id * 1000 + p);
                }
            });
        }
        esperarHasta(() -> {
            int sin = 0;
            for (ResultadoEsqui x : r) {
                sin += x == null ? 1 : 0;
            }
            return sin <= 3;
        }, 4000);
        e.cerrar();
        esperarFin(6000, h);
        int esq = 0, raq = 0, cer = 0;
        for (ResultadoEsqui x : r) {
            esq += x == ResultadoEsqui.ESQUIS ? 1 : 0;
            raq += x == ResultadoEsqui.RAQUETAS ? 1 : 0;
            cer += x == ResultadoEsqui.CERRADA ? 1 : 0;
        }
        comprobar(esq == 3 && raq == 2 && cer == 3, "Resultados: " + esq + " esquís, " + raq + " raquetas, " + cer + " cerradas.",
                "se presta de más o de menos, o alguien no termina.");
        igual(7199, e.record, "Récord tras todas las puntuaciones", "se pierde algún récord.");
        balances();
    }
}
