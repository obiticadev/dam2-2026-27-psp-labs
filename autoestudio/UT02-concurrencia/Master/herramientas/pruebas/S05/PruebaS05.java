package estudio.s05;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;
import java.util.concurrent.atomic.AtomicInteger;

public class PruebaS05 {
    public static void main(String[] args) {
        var e = escenarios();
        e.put("entrar-ocupa-salir-libera", PruebaS05::basico);
        e.put("lleno-espera-en-la-barrera", PruebaS05::lleno);
        e.put("nunca-mas-coches-que-plazas", PruebaS05::capacidad);
        ejecutar(args, e);
    }

    static void basico() {
        SemaforoVigilado s = new SemaforoVigilado("plazas", 3);
        Aparcamiento a = new Aparcamiento(3, s);
        igual(3, a.plazasLibres(), "Plazas libres al empezar", "plazasLibres no consulta el semáforo.");
        a.entrar();
        igual(2, a.plazasLibres(), "Plazas libres tras entrar un coche", "entrar no ocupa exactamente una plaza.");
        a.salir();
        igual(3, a.plazasLibres(), "Plazas libres tras salir", "salir no devuelve exactamente una plaza.");
        balance(s);
    }

    static void lleno() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("plazas", 1);
        Aparcamiento a = new Aparcamiento(1, s);
        a.entrar();
        Thread t = arrancar("coche-2", a::entrar);
        comprobar(quedaDetenido(t, 1000), "Un coche entró con el aparcamiento lleno.", "entrar no adquiere una plaza.");
        a.salir();
        esperarFin(2000, t);
        a.salir(); // en nombre del coche-2: las plazas no son de un hilo
        igual(1, s.availablePermits(), "Plazas libres al final", "salir no devuelve exactamente una plaza.");
    }

    static void capacidad() throws Exception {
        SemaforoVigilado s = new SemaforoVigilado("plazas", 3);
        Aparcamiento a = new Aparcamiento(3, s);
        AtomicInteger dentro = new AtomicInteger();
        AtomicInteger maximo = new AtomicInteger();
        Thread[] coches = new Thread[10];
        for (int i = 0; i < coches.length; i++) {
            coches[i] = arrancar("coche-" + i, () -> {
                for (int v = 0; v < 50; v++) {
                    a.entrar();
                    maximo.accumulateAndGet(dentro.incrementAndGet(), Math::max);
                    Thread.yield();
                    dentro.decrementAndGet();
                    a.salir();
                }
            });
        }
        esperarFin(6000, coches);
        comprobar(maximo.get() <= 3, "Llegó a haber " + maximo.get() + " coches dentro con 3 plazas.",
                "entrar no limita la capacidad.");
        balance(s);
    }
}
