package estudio.s02;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

public class PruebaS02 {
    public static void main(String[] args) {
        var e = escenarios();
        e.put("secuencia-de-propuestas", PruebaS02::secuencia);
        e.put("comparar-y-asignar-indivisible", PruebaS02::indivisible);
        e.put("lectura-espera-si-otro-tiene-el-permiso", PruebaS02::lectura);
        e.put("estres-maximo-de-8-jugadores", PruebaS02::estres);
        ejecutar(args, e);
    }

    static void secuencia() {
        SemaforoVigilado s = new SemaforoVigilado("marcador", 1);
        Marcador m = new Marcador(s);
        igual(ResultadoPropuesta.NUEVO_RECORD, m.proponerRecord(5), "Proponer 5 con récord 0", "no se compara bien.");
        igual(ResultadoPropuesta.NO_SUPERA, m.proponerRecord(3), "Proponer 3 con récord 5", "se acepta una puntuación menor.");
        igual(ResultadoPropuesta.NO_SUPERA, m.proponerRecord(5), "Proponer 5 con récord 5 (empate)",
                "el empate no debe contar como récord: la comparación debe ser estricta.");
        igual(ResultadoPropuesta.NUEVO_RECORD, m.proponerRecord(8), "Proponer 8 con récord 5", "no se compara bien.");
        igual(8, m.leerRecord(), "Récord final", "no se guarda la puntuación.");
        balance(s);
    }

    /** A propone 7 y B propone 10. A se detiene en su primera liberación hasta que B termina. */
    static void indivisible() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("marcador", 1);
        Marcador m = new Marcador(s);
        CountDownLatch terminaB = new CountDownLatch(1);
        AtomicBoolean primera = new AtomicBoolean(true);
        Thread b = hilo("jugador-B", () -> {
            m.proponerRecord(10);
            terminaB.countDown();
        });
        Thread a = hilo("jugador-A", () -> m.proponerRecord(7));
        s.gancho = (op, n) -> {
            if (Thread.currentThread() == a) {
                if (op.startsWith("acquire") && b.getState() == Thread.State.NEW) {
                    b.start();
                }
                if (op.equals("release") && primera.getAndSet(false)) {
                    aguardar(terminaB, 1000);
                }
            }
        };
        a.start();
        esperarFin(4000, a, b);
        igual(10, m.record, "Récord tras proponer 7 y 10 a la vez",
                "se libera el semáforo entre comparar y asignar: se sobrescribe un récord mayor.");
        balance(s);
    }

    static void lectura() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("marcador", 1);
        Marcador m = new Marcador(s);
        s.acquireUninterruptibly();
        Thread t = arrancar("lector", m::leerRecord);
        boolean espera = quedaDetenido(t, 1000);
        s.release();
        esperarFin(2000, t);
        comprobar(espera, "leerRecord devolvió un valor mientras otro hilo tenía el permiso.", "la lectura no usa el semáforo.");
        balance(s);
    }

    static void estres() throws Exception {
        for (int ronda = 0; ronda < 3; ronda++) {
            SemaforoVigilado s = new SemaforoVigilado("marcador", 1);
            Marcador m = new Marcador(s);
            Thread[] hilos = new Thread[8];
            for (int i = 0; i < hilos.length; i++) {
                int id = i;
                hilos[i] = arrancar("jugador-" + i, () -> {
                    for (int p = 0; p < 5000; p++) {
                        m.proponerRecord((p * 8 + id) % 40_000);
                    }
                });
            }
            esperarFin(6000, hilos);
            igual(39_999, m.leerRecord(), "Récord tras 40000 propuestas (máximo 39999)", "se pierde algún récord.");
            balance(s);
        }
    }
}
