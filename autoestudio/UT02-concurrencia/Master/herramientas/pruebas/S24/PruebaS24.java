package estudio.s24;

import static estudio.prueba.Arnes.*;

import estudio.prueba.CerrojoVigilado;
import java.util.concurrent.CountDownLatch;

public class PruebaS24 {
    public static void main(String[] args) {
        var e = escenarios();
        e.put("libre-imprime", PruebaS24::libre);
        e.put("ocupada-responde-sin-esperar", PruebaS24::ocupada);
        e.put("reintenta-sin-cerrojo-y-progresa", PruebaS24::reintenta);
        e.put("agota-los-intentos", PruebaS24::agota);
        ejecutar(args, e);
    }

    static void libre() {
        CerrojoVigilado c = new CerrojoVigilado("impresora");
        Impresora imp = new Impresora(c);
        vigilarPausas(c);
        igual(ResultadoImpresion.IMPRESO, imp.intentarImprimir(3), "Impresora libre", "no se usa tryLock.");
        igual(3, imp.paginasImpresas, "Páginas impresas", "no se suman.");
        comprobar(pausasConRecursos.size() == 1, "La impresión (IMPRESION_MS) no se hizo con el cerrojo.",
                "se imprime fuera del cerrojo.");
        cerrojoLibre(c);
    }

    static void ocupada() throws Exception {
        CerrojoVigilado c = new CerrojoVigilado("impresora");
        Impresora imp = new Impresora(c);
        c.lock(); // la prueba (otro hilo) está imprimiendo
        ResultadoImpresion[] r = new ResultadoImpresion[1];
        Thread t = arrancar("oficinista", () -> r[0] = imp.intentarImprimir(1));
        boolean espera = quedaDetenido(t, 800);
        c.unlock();
        esperarFin(2000, t);
        comprobar(!espera, "intentarImprimir se quedó esperando con la impresora ocupada.", "se usa lock() en vez de tryLock().");
        igual(ResultadoImpresion.OCUPADA, r[0], "Resultado con la impresora ocupada", "no se distingue OCUPADA.");
        igual(0, imp.paginasImpresas, "Páginas con la impresora ocupada", "se imprime sin el cerrojo.");
        cerrojoLibre(c);
    }

    static void reintenta() throws Exception {
        CerrojoVigilado c = new CerrojoVigilado("impresora");
        Impresora imp = new Impresora(c);
        vigilarPausas(c);
        CountDownLatch dos = new CountDownLatch(2);
        alPausar = ms -> {
            if (ms == Impresora.ESPERA_MS) {
                dos.countDown();
            }
        };
        c.lock();
        boolean[] r = new boolean[1];
        Thread t = arrancar("oficinista", () -> r[0] = imp.imprimirConReintento(2, 20));
        boolean reintento = aguardar(dos, 2000);
        c.unlock();
        esperarFin(2000, t);
        comprobar(reintento, "No hubo dos pausas de espera con la impresora ocupada.", "no se reintenta.");
        comprobar(r[0], "Devolvió false aunque la impresora quedó libre.", "se abandona antes de tiempo.");
        for (String p : pausasConRecursos) {
            comprobar(p.contains(" " + Impresora.IMPRESION_MS + " ms"), "Se duerme conservando recursos: " + p + ".",
                    "la espera entre intentos debe hacerse sin el cerrojo.");
        }
        cerrojoLibre(c);
    }

    static void agota() throws Exception {
        CerrojoVigilado c = new CerrojoVigilado("impresora");
        Impresora imp = new Impresora(c);
        vigilarPausas(c);
        c.lock();
        boolean[] r = {true};
        Thread t = arrancar("oficinista", () -> r[0] = imp.imprimirConReintento(1, 3));
        esperarFin(2000, t);
        c.unlock();
        comprobar(!r[0], "Devolvió true sin haber impreso.", "resultado incorrecto.");
        igual(3, c.intentosFallidos.get(), "Intentos con maxIntentos=3", "no se respetan los intentos.");
        igual(2, pausasPedidas.size(), "Pausas con 3 intentos fallidos", "se pausa tras el último intento o no se pausa.");
        cerrojoLibre(c);
    }
}
