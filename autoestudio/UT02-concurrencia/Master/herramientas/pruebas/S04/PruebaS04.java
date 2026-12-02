package estudio.s04;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class PruebaS04 {
    public static void main(String[] args) {
        var e = escenarios();
        e.put("abierto-inscribe-cerrado-no", PruebaS04::basico);
        e.put("cerrar-espera-si-otro-tiene-el-permiso", PruebaS04::cerrarEspera);
        e.put("ninguna-inscripcion-despues-de-cerrar", PruebaS04::trasCierre);
        ejecutar(args, e);
    }

    static void basico() {
        SemaforoVigilado s = new SemaforoVigilado("inscripciones", 1);
        Inscripciones ins = new Inscripciones(s);
        comprobar(!ins.estaCerrado(), "estaCerrado() devolvió true al empezar.", "se lee mal la bandera.");
        comprobar(ins.inscribirSiAbierto(), "No se inscribió con las inscripciones abiertas.", "condición invertida.");
        ins.cerrar();
        comprobar(ins.estaCerrado(), "estaCerrado() devolvió false tras cerrar().", "cerrar no cambia la bandera.");
        comprobar(!ins.inscribirSiAbierto(), "Se inscribió con las inscripciones cerradas.", "no se consulta el cierre.");
        igual(1, ins.inscritos, "Inscritos", "se cuenta mal.");
        balance(s);
    }

    static void cerrarEspera() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("inscripciones", 1);
        Inscripciones ins = new Inscripciones(s);
        s.acquireUninterruptibly();
        Thread t = arrancar("organización", ins::cerrar);
        boolean espera = quedaDetenido(t, 1000);
        boolean cerradoDurante = ins.cerrado;
        s.release();
        esperarFin(2000, t);
        comprobar(espera && !cerradoDurante, "cerrar() cambió la bandera mientras otro hilo tenía el permiso.",
                "cerrar no adquiere el semáforo.");
        balance(s);
    }

    /** El corredor A se detiene en su primera liberación; mientras, la organización cierra. */
    static void trasCierre() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("inscripciones", 1);
        Inscripciones ins = new Inscripciones(s);
        AtomicBoolean primera = new AtomicBoolean(true);
        AtomicInteger inscritosAlCerrar = new AtomicInteger(-1);
        boolean[] r = new boolean[1];
        Thread a = hilo("corredor-A", () -> r[0] = ins.inscribirSiAbierto());
        s.gancho = (op, n) -> {
            if (Thread.currentThread() == a && op.equals("release") && primera.getAndSet(false)) {
                Thread org = arrancar("organización", () -> {
                    ins.cerrar();
                    inscritosAlCerrar.set(ins.inscritos);
                });
                try {
                    org.join(1000);
                } catch (InterruptedException ex) {
                    // la prueba no interrumpe
                }
            }
        };
        a.start();
        esperarFin(3000, a);
        comprobar(ins.inscritos == inscritosAlCerrar.get(), "Se registró una inscripción después de cerrar (inscritos al cerrar: "
                + inscritosAlCerrar.get() + ", al final: " + ins.inscritos + ").",
                "se consulta el cierre, se suelta el permiso y después se inscribe: la consulta queda antigua.");
        igual(r[0], ins.inscritos == 1, "Coherencia entre el resultado devuelto y los inscritos", "el resultado no refleja lo ocurrido.");
        balance(s);
    }
}
