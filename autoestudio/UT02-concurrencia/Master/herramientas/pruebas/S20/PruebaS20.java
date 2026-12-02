package estudio.s20;

import static estudio.prueba.Arnes.*;

import java.util.concurrent.CountDownLatch;

public class PruebaS20 {
    public static void main(String[] args) {
        var e = escenarios();
        e.put("llenar-sin-retener-el-monitor", PruebaS20::sinMonitor);
        e.put("grifo-ocupado-responde-false-sin-esperar", PruebaS20::ocupado);
        e.put("total-del-parque-con-varias-fuentes", PruebaS20::total);
        ejecutar(args, e);
    }

    static void sinMonitor() throws Exception {
        Fuente f = new Fuente();
        vigilarPausas(f);
        comprobar(f.llenarBotella(), "llenarBotella devolvió false con el grifo libre.", "condición incorrecta.");
        sinPausasConRecursos("se llena dentro del monitor: sleep no libera el monitor y bloquea a todos.");
        comprobar(!f.grifoOcupado, "El grifo queda marcado como ocupado tras llenar.", "no se libera el grifo al terminar.");
    }

    static void ocupado() throws Exception {
        Fuente f = new Fuente();
        CountDownLatch llenando = new CountDownLatch(1);
        CountDownLatch seguir = new CountDownLatch(1);
        vigilarPausas();
        alPausar = ms -> {
            llenando.countDown();
            aguardar(seguir, 3000);
        };
        Thread a = arrancar("niño-A", f::llenarBotella);
        comprobar(aguardar(llenando, 2000), "El niño A no llegó a llenar.", "no se llama a Pausa.dormir(LLENADO_MS).");
        alPausar = null;
        boolean[] r = {true};
        Thread b = arrancar("niño-B", () -> r[0] = f.llenarBotella());
        boolean termina = esperarHasta(() -> !b.isAlive(), 1000);
        Thread.State estadoB = b.getState();
        seguir.countDown();
        esperarFin(2000, a, b);
        comprobar(termina, "Mientras A llenaba, B se quedó esperando (" + estadoB + ") en vez de recibir false.",
                "se llena con el monitor cogido, o no se marca el grifo como ocupado.");
        comprobar(!r[0], "B llenó a la vez que A con un único grifo.", "no se marca el grifo como ocupado.");
    }

    static void total() throws Exception {
        Fuente[] fuentes = {new Fuente(), new Fuente(), new Fuente(), new Fuente()};
        Thread[] h = new Thread[8];
        for (int i = 0; i < h.length; i++) {
            Fuente f = fuentes[i % 4];
            h[i] = arrancar("hilo-" + i, () -> {
                for (int v = 0; v < 20_000; v++) {
                    f.anotarBotella();
                }
            });
        }
        esperarFin(6000, h);
        igual(160_000, Fuente.botellasTotales, "Botellas del parque", "cada llamada sincroniza sobre un objeto distinto.");
    }
}
