package estudio.s06;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;
import java.util.concurrent.CountDownLatch;

public class PruebaS06 {
    public static void main(String[] args) {
        var e = escenarios();
        e.put("grupo-ocupa-y-libera-sus-sillas", PruebaS06::basico);
        e.put("grupo-sin-sitio-espera", PruebaS06::espera);
        e.put("grupo-no-valido-no-toca-nada", PruebaS06::invalido);
        e.put("dos-grupos-grandes-no-se-bloquean", PruebaS06::sinInterbloqueo);
        ejecutar(args, e);
    }

    static void basico() {
        SemaforoVigilado s = new SemaforoVigilado("sillas", 6);
        Restaurante r = new Restaurante(6, s);
        r.reservarMesa(4);
        igual(2, s.availablePermits(), "Sillas libres tras sentar a 4", "no se adquieren exactamente las del grupo.");
        r.liberarMesa(4);
        balance(s);
    }

    static void espera() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("sillas", 6);
        Restaurante r = new Restaurante(6, s);
        r.reservarMesa(4);
        Thread t = arrancar("grupo-3", () -> r.reservarMesa(3));
        comprobar(quedaDetenido(t, 1000), "Un grupo de 3 se sentó con solo 2 sillas libres.",
                "no se piden todas las sillas del grupo.");
        r.liberarMesa(4);
        esperarFin(2000, t);
        r.liberarMesa(3);
        igual(6, s.availablePermits(), "Sillas libres al final", "las cantidades liberadas no coinciden con las adquiridas.");
    }

    static void invalido() {
        SemaforoVigilado s = new SemaforoVigilado("sillas", 6);
        Restaurante r = new Restaurante(6, s);
        for (int malo : new int[] {0, 7}) {
            boolean lanzada = false;
            try {
                r.reservarMesa(malo);
            } catch (IllegalArgumentException e) {
                lanzada = true;
            }
            comprobar(lanzada, "reservarMesa(" + malo + ") no lanzó IllegalArgumentException.",
                    "falta validar el tamaño del grupo (con 7 se esperaría para siempre).");
        }
        igual(0, s.adquiridos.get(), "Permisos adquiridos con grupos no válidos", "se adquiere antes de validar.");
        balance(s);
    }

    /** Dos grupos de 4 con 6 sillas. Si alguien coge sillas de una en una, la prueba le hace esperar a mitad. */
    static void sinInterbloqueo() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("sillas", 6);
        Restaurante r = new Restaurante(6, s);
        CountDownLatch ambosATres = new CountDownLatch(2);
        Thread[] g = new Thread[2];
        s.gancho = (op, n) -> {
            if (op.startsWith("acquire") && s.retenidosPor(Thread.currentThread()) == 3) {
                ambosATres.countDown();
                aguardar(ambosATres, 500); // quien llega primero a 3 sillas espera al otro
            }
        };
        g[0] = hilo("grupo-A", () -> {
            r.reservarMesa(4);
            r.liberarMesa(4);
        });
        g[1] = hilo("grupo-B", () -> {
            r.reservarMesa(4);
            r.liberarMesa(4);
        });
        g[0].start();
        g[1].start();
        esperarFin(3000, g);
        balance(s);
    }
}
