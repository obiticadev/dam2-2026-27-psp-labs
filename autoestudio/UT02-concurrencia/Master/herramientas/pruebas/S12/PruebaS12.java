package estudio.s12;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class PruebaS12 {
    static final int N = 4;

    public static void main(String[] args) {
        var e = escenarios();
        e.put("hay-unidades-retira-a-la-primera", PruebaS12::directo);
        e.put("vacio-no-reintenta", PruebaS12::vacio);
        e.put("ocupado-reintenta-sin-retener-y-progresa", PruebaS12::ocupado);
        e.put("se-vacia-mientras-reintenta", PruebaS12::seVacia);
        e.put("estres-8-mensajeros", PruebaS12::estres);
        ejecutar(args, e);
    }

    static void directo() {
        SemaforoVigilado s = new SemaforoVigilado("almacén", N);
        Almacen a = new Almacen(2, s, N);
        vigilarPausas(s);
        igual(ResultadoRetirada.RETIRADA, a.retirarConReintento(), "Retirar sin competencia", "no se amplía a N.");
        igual(1, a.unidades, "Unidades tras retirar", "no se descuenta exactamente 1.");
        igual(0, pausasPedidas.size(), "Pausas sin competencia", "se pausa aunque se consiguió a la primera.");
        balance(s);
    }

    static void vacio() {
        SemaforoVigilado s = new SemaforoVigilado("almacén", N);
        Almacen a = new Almacen(0, s, N);
        vigilarPausas(s);
        igual(ResultadoRetirada.VACIO, a.retirarConReintento(), "Retirar con el almacén vacío", "no se distingue VACIO.");
        igual(0, pausasPedidas.size(), "Pausas con el almacén vacío", "se reintenta aunque no hay unidades.");
        balance(s);
        igual(1, s.adquiridos.get(), "Permisos adquiridos con el almacén vacío",
                "se piden los N-1 sin comprobar antes que hay unidades.");
    }

    static void ocupado() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("almacén", N);
        Almacen a = new Almacen(1, s, N);
        vigilarPausas(s);
        CountDownLatch dosPausas = new CountDownLatch(2);
        alPausar = ms -> dosPausas.countDown();
        s.acquireUninterruptibly(); // lector externo
        ResultadoRetirada[] r = new ResultadoRetirada[1];
        Thread t = arrancar("mensajero", () -> r[0] = a.retirarConReintento());
        boolean reintento = aguardar(dosPausas, 3000);
        s.release();
        esperarHasta(() -> !t.isAlive(), 2000);
        comprobar(reintento, "Con un lector dentro, el mensajero no hizo pausas de reintento.",
                "no se reintenta, o se trata OCUPADO como VACIO.");
        sinReintentoReteniendo(s);
        sinPausasConRecursos("la pausa de reintento debe hacerse después de soltar el permiso de lectura.");
        esperarFin(1000, t);
        igual(ResultadoRetirada.RETIRADA, r[0], "Resultado cuando el lector se va", "no se progresa tras liberar.");
        igual(0, a.unidades, "Unidades al final", "no se descuenta.");
        for (long ms : pausasPedidas) {
            igual(Almacen.PAUSA_REINTENTO_MS, ms, "Duración de la pausa de reintento (ms)", "no se usa PAUSA_REINTENTO_MS.");
        }
        balance(s);
    }

    /** En la primera pausa la prueba vacía el almacén con los N permisos: el hilo debe volver a leer. */
    static void seVacia() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("almacén", N);
        Almacen a = new Almacen(1, s, N);
        vigilarPausas(s);
        CountDownLatch enPausa = new CountDownLatch(1);
        CountDownLatch continuar = new CountDownLatch(1);
        alPausar = ms -> {
            if (enPausa.getCount() > 0) {
                enPausa.countDown();
                aguardar(continuar, 3000);
            }
        };
        s.acquireUninterruptibly(); // lector externo: fuerza la primera pausa
        ResultadoRetirada[] r = new ResultadoRetirada[1];
        Thread t = arrancar("mensajero", () -> r[0] = a.retirarConReintento());
        comprobar(aguardar(enPausa, 3000), "El mensajero no llegó a pausar con un lector dentro.",
                "no se reintenta cuando hay unidades pero no acceso exclusivo.");
        boolean todos = s.tryAcquire(N - 1); // la prueba actúa como otro escritor
        if (todos) {
            a.unidades = 0;
            s.release(N - 1);
        }
        s.release();
        continuar.countDown();
        esperarFin(3000, t);
        comprobar(todos, "Durante la pausa el mensajero seguía reteniendo permisos.",
                "se duerme sin haber soltado el permiso de lectura.");
        comprobar(a.unidades == 0, "unidades = " + a.unidades
                + " tras vaciarse el almacén durante la pausa.",
                "tras la pausa se usa una lectura antigua en lugar de volver a leer las unidades.");
        igual(ResultadoRetirada.VACIO, r[0], "Resultado tras vaciarse durante la pausa",
                "no se vuelve a comprobar si quedan unidades en cada vuelta.");
        balance(s);
    }

    static void estres() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("almacén", 8);
        Almacen a = new Almacen(20, s, 8);
        vigilarPausas(s);
        AtomicInteger retiradas = new AtomicInteger();
        AtomicInteger vacias = new AtomicInteger();
        Thread[] hilos = new Thread[8];
        for (int i = 0; i < hilos.length; i++) {
            hilos[i] = arrancar("mensajero-" + i, () -> {
                for (int j = 0; j < 5; j++) {
                    if (a.retirarConReintento() == ResultadoRetirada.RETIRADA) {
                        retiradas.incrementAndGet();
                    } else {
                        vacias.incrementAndGet();
                    }
                }
            });
        }
        esperarFin(6000, hilos);
        igual(20, retiradas.get(), "RETIRADA con 20 unidades y 40 llamadas", "se retira de más o de menos.");
        igual(20, vacias.get(), "VACIO con 20 unidades y 40 llamadas", "se clasifica mal el resultado.");
        igual(0, a.unidades, "Unidades al final", "las existencias no cuadran.");
        sinPausasConRecursos("la pausa debe hacerse sin permisos.");
        balance(s);
    }
}
