package estudio.s13;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;
import java.util.concurrent.atomic.AtomicBoolean;

public class PruebaS13 {
    public static void main(String[] args) {
        var e = escenarios();
        e.put("coger-no-retiene-el-permiso-al-reintentar", PruebaS13::reintento);
        e.put("dos-cocineros-progresan-con-n-2", PruebaS13::dosCocineros);
        e.put("reponer-no-pierde-reposiciones", PruebaS13::reponer);
        e.put("tirar-con-despensa-vacia-no-pierde-permisos", PruebaS13::tirarVacia);
        e.put("tirar-con-unidades", PruebaS13::tirar);
        ejecutar(args, e);
    }

    static void reintento() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("despensa", 4);
        Despensa d = new Despensa(1, s, 4);
        vigilarPausas(s);
        s.acquireUninterruptibly(); // lector externo
        ResultadoCoger[] r = new ResultadoCoger[1];
        Thread t = arrancar("cocinero", () -> r[0] = d.cogerConReintento());
        esperarHasta(() -> numeroPausas.get() >= 2, 2000);
        s.release();
        esperarFin(2000, t);
        sinReintentoReteniendo(s);
        sinPausasConRecursos("la pausa de reintento debe hacerse sin el permiso de lectura.");
        igual(ResultadoCoger.COGIDO, r[0], "Resultado cuando el lector se va", "no progresa.");
        balance(s);
    }

    static void dosCocineros() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("despensa", 2);
        Despensa d = new Despensa(10, s, 2);
        vigilarPausas(s);
        Thread[] t = new Thread[2];
        for (int i = 0; i < 2; i++) {
            t[i] = arrancar("cocinero-" + i, () -> {
                for (int v = 0; v < 5; v++) {
                    d.cogerConReintento();
                }
            });
        }
        esperarFin(4000, t);
        igual(0, d.cantidad, "Cantidad tras 10 cogidas", "no cuadra.");
        balance(s);
    }

    /** A lee la cantidad; en su primera liberación, B repone 3 por completo. */
    static void reponer() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("despensa", 4);
        Despensa d = new Despensa(10, s, 4);
        AtomicBoolean primera = new AtomicBoolean(true);
        Thread a = hilo("reponedor-A", () -> d.reponer(5));
        s.gancho = (op, n) -> {
            if (Thread.currentThread() == a && op.equals("release") && primera.getAndSet(false)) {
                Thread b = arrancar("reponedor-B", () -> d.reponer(3));
                try {
                    b.join(1000);
                } catch (InterruptedException ex) {
                    // no se interrumpe
                }
            }
        };
        a.start();
        esperarFin(3000, a);
        igual(18, d.cantidad, "Cantidad tras reponer 5 y 3 sobre 10",
                "se escribe a partir de un valor leído antes de soltar el permiso: una reposición se pierde.");
        balance(s);
    }

    static void tirarVacia() {
        SemaforoVigilado s = new SemaforoVigilado("despensa", 4);
        Despensa d = new Despensa(0, s, 4);
        comprobar(!d.tirarCaducado(), "tirarCaducado devolvió true con la despensa vacía.", "no se comprueba la cantidad.");
        balance(s);
    }

    static void tirar() {
        SemaforoVigilado s = new SemaforoVigilado("despensa", 4);
        Despensa d = new Despensa(2, s, 4);
        comprobar(d.tirarCaducado(), "tirarCaducado devolvió false con unidades y sin competencia.", "no se amplía a N.");
        igual(1, d.cantidad, "Cantidad tras tirar una", "no se resta exactamente una.");
        balance(s);
    }
}
