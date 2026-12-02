package estudio.s07;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;
import java.util.concurrent.atomic.AtomicInteger;

public class PruebaS07 {
    public static void main(String[] args) {
        var e = escenarios();
        e.put("subir-y-bajar", PruebaS07::basico);
        e.put("lista-protegida-por-el-mutex", PruebaS07::mutex);
        e.put("lleno-espera-sin-bloquear-a-quien-baja", PruebaS07::lleno);
        e.put("estres-capacidad-y-lista", PruebaS07::estres);
        ejecutar(args, e);
    }

    static SemaforoVigilado plazas, mutex;

    static Ascensor ascensor(int capacidad) {
        plazas = new SemaforoVigilado("plazas", capacidad);
        plazas.liberacionAjenaPermitida = true; // capacidad: puede devolverla otro hilo
        mutex = new SemaforoVigilado("mutex", 1);
        return new Ascensor(plazas, mutex);
    }

    static void basico() {
        Ascensor a = ascensor(2);
        a.subir("ana");
        igual(java.util.List.of("ana"), a.quienesDentro(), "Pasajeros tras subir", "no se añade a la lista.");
        igual(1, plazas.availablePermits(), "Plazas libres con una persona dentro", "no se ocupa una plaza.");
        a.bajar("ana");
        igual(0, a.quienesDentro().size(), "Pasajeros tras bajar", "no se quita de la lista.");
        balance(plazas);
        balance(mutex);
    }

    static void mutex() throws Exception {
        Ascensor a = ascensor(2);
        mutex.acquireUninterruptibly(); // la prueba tiene la lista
        Thread t = arrancar("ana", () -> a.subir("ana"));
        boolean espera = quedaDetenido(t, 1000);
        int tamaño = a.pasajeros.size();
        mutex.release();
        esperarFin(2000, t);
        comprobar(espera && tamaño == 0, "subir modificó la lista mientras otro hilo tenía el mutex.",
                "la lista se modifica sin el semáforo de exclusión.");
        a.bajar("ana");
        balance(plazas);
        balance(mutex);
    }

    static void lleno() throws Exception {
        Ascensor a = ascensor(1);
        a.subir("ana");
        Thread espera = arrancar("bea", () -> a.subir("bea"));
        comprobar(quedaDetenido(espera, 1000), "Subió una persona con el ascensor lleno.", "no se usa el semáforo de plazas.");
        Thread baja = arrancar("ana-baja", () -> a.bajar("ana"));
        esperarFin(2000, baja, espera);
        igual(java.util.List.of("bea"), a.quienesDentro(), "Pasajeros al final", "la lista no refleja quién está dentro.");
        a.bajar("bea");
        balance(mutex);
    }

    static void estres() throws Exception {
        Ascensor a = ascensor(3);
        AtomicInteger maximo = new AtomicInteger();
        Thread[] hilos = new Thread[8];
        for (int i = 0; i < hilos.length; i++) {
            String nombre = "p" + i;
            hilos[i] = arrancar(nombre, () -> {
                for (int v = 0; v < 100; v++) {
                    a.subir(nombre);
                    maximo.accumulateAndGet(a.quienesDentro().size(), Math::max);
                    a.bajar(nombre);
                }
            });
        }
        esperarFin(6000, hilos);
        comprobar(maximo.get() <= 3, "Se vieron " + maximo.get() + " pasajeros en un ascensor de 3.", "no se limita la capacidad.");
        igual(0, a.pasajeros.size(), "Pasajeros al final", "la lista se corrompe o no se vacía.");
        balance(plazas);
        balance(mutex);
    }
}
