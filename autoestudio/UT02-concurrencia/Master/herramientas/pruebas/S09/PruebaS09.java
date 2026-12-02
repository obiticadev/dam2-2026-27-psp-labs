package estudio.s09;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class PruebaS09 {
    public static void main(String[] args) {
        var e = escenarios();
        e.put("libre-entra-y-sale", PruebaS09::libre);
        e.put("llenas-devuelve-ocupado-sin-esperar", PruebaS09::llenas);
        e.put("reintenta-sin-retener-y-entra", PruebaS09::reintenta);
        e.put("agota-los-intentos", PruebaS09::agota);
        e.put("estres-10-clientes-3-cabinas", PruebaS09::estres);
        ejecutar(args, e);
    }

    static void libre() {
        SemaforoVigilado s = new SemaforoVigilado("cabinas", 2);
        Probador p = new Probador(s);
        igual(ResultadoProbador.DENTRO, p.intentarEntrar(), "Entrar con cabinas libres", "no se usa tryAcquire.");
        igual(1, s.availablePermits(), "Cabinas libres tras entrar", "no se ocupa exactamente una cabina.");
        p.salir();
        balance(s);
    }

    static void llenas() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("cabinas", 2);
        Probador p = new Probador(s);
        s.acquireUninterruptibly(2);
        ResultadoProbador[] r = new ResultadoProbador[1];
        Thread t = arrancar("cliente", () -> r[0] = p.intentarEntrar());
        boolean seQuedaEsperando = quedaDetenido(t, 800);
        s.release(2);
        esperarFin(2000, t);
        comprobar(!seQuedaEsperando, "intentarEntrar se quedó esperando con todas las cabinas ocupadas.",
                "se usa acquire (bloqueante) en lugar de tryAcquire.");
        igual(ResultadoProbador.OCUPADO, r[0], "Resultado con cabinas llenas", "no se distingue OCUPADO.");
        balance(s);
    }

    static void reintenta() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("cabinas", 1);
        Probador p = new Probador(s);
        vigilarPausas(s);
        CountDownLatch dosPausas = new CountDownLatch(2);
        alPausar = ms -> {
            if (ms == Probador.ESPERA_REINTENTO_MS) {
                dosPausas.countDown();
            }
        };
        s.acquireUninterruptibly(); // la única cabina, ocupada por la prueba
        boolean[] r = new boolean[1];
        Thread t = arrancar("cliente", () -> r[0] = p.probarseConReintentos(10));
        comprobar(aguardar(dosPausas, 3000), "El cliente no hizo dos pausas de reintento mientras la cabina estaba ocupada.",
                "no se reintenta, o la pausa no es ESPERA_REINTENTO_MS.");
        s.release();
        esperarFin(3000, t);
        comprobar(r[0], "probarseConReintentos devolvió false aunque la cabina quedó libre.", "se abandona antes de tiempo.");
        List<Long> pausas = List.copyOf(pausasPedidas);
        igual(Probador.DURACION_PRUEBA_MS, pausas.get(pausas.size() - 1), "Última pausa (la prueba dentro de la cabina)",
                "no se hace la pausa de prueba al conseguir la cabina.");
        for (String detalle : pausasConRecursos) {
            comprobar(detalle.contains(" " + Probador.DURACION_PRUEBA_MS + " ms"), "Se duerme conservando recursos: "
                    + detalle + ".", "la espera entre intentos debe hacerse sin cabina.");
        }
        comprobar(pausasConRecursos.size() == 1, "La pausa de prueba no se hizo dentro de la cabina ("
                + pausasConRecursos.size() + " pausas con cabina).", "se sale antes de probarse.");
        balance(s);
    }

    static void agota() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("cabinas", 1);
        Probador p = new Probador(s);
        vigilarPausas(s);
        s.acquireUninterruptibly();
        boolean[] r = {true};
        Thread t = arrancar("cliente", () -> r[0] = p.probarseConReintentos(3));
        esperarFin(3000, t);
        s.release();
        comprobar(!r[0], "Devolvió true sin haber conseguido cabina.", "el resultado no refleja lo ocurrido.");
        igual(3, s.intentosFallidos.get(), "Intentos de entrar con maxIntentos=3", "no se respetan los intentos.");
        igual(2, pausasPedidas.size(), "Pausas con 3 intentos fallidos (entre intentos, no tras el último)",
                "se pausa también tras el último intento, o no se pausa entre intentos.");
        balance(s);
    }

    static void estres() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("cabinas", 3);
        Probador p = new Probador(s);
        vigilarPausas(s);
        boolean[] r = new boolean[10];
        Thread[] hilos = new Thread[10];
        for (int i = 0; i < hilos.length; i++) {
            int id = i;
            hilos[i] = arrancar("cliente-" + i, () -> r[id] = p.probarseConReintentos(10_000));
        }
        esperarFin(6000, hilos);
        for (int i = 0; i < r.length; i++) {
            comprobar(r[i], "El cliente " + i + " no llegó a probarse.", "los reintentos no progresan.");
        }
        balance(s);
    }
}
