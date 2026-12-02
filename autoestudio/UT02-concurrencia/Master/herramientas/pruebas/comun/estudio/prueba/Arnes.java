package estudio.prueba;

import estudio.comun.Pausa;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.LongConsumer;

/**
 * Arnés de escenarios. Cada escenario se ejecuta en una JVM propia lanzada por
 * Verificar.java. Esta infraestructura puede usar CountDownLatch y similares
 * porque coordina la PRUEBA, no la lógica del alumno.
 *
 * Códigos de salida: 0 OK · 1 FALLO · 2 PENDIENTE · 3 BLOQUEO.
 */
public final class Arnes {

    @FunctionalInterface
    public interface Escenario {
        void ejecutar() throws Exception;
    }

    public static final List<Throwable> erroresHilos = Collections.synchronizedList(new ArrayList<>());
    public static final List<Long> pausasPedidas = Collections.synchronizedList(new ArrayList<>());
    public static final List<String> pausasConRecursos = Collections.synchronizedList(new ArrayList<>());
    public static final AtomicInteger numeroPausas = new AtomicInteger();
    /** Acción adicional que una prueba quiere ejecutar en cada pausa (en el hilo que pausa). */
    public static volatile LongConsumer alPausar;

    private static final long LIMITE_MS = Long.getLong("psp.limite", 8000);

    private Arnes() {
    }

    /** Crea un mapa ordenado de escenarios. */
    public static Map<String, Escenario> escenarios() {
        return new LinkedHashMap<>();
    }

    public static void ejecutar(String[] args, Map<String, Escenario> escenarios) {
        if (args.length == 0 || "--lista".equals(args[0])) {
            escenarios.keySet().forEach(System.out::println);
            System.exit(0);
        }
        Escenario escenario = escenarios.get(args[0]);
        if (escenario == null) {
            System.out.println("Escenario desconocido: " + args[0]);
            System.exit(1);
        }
        vigilante(args[0]);
        int codigo;
        try {
            escenario.ejecutar();
            relanzarErrores();
            codigo = 0;
        } catch (Throwable e) {
            codigo = informar(e);
        }
        System.out.flush();
        Runtime.getRuntime().halt(codigo);
    }

    private static int informar(Throwable e) {
        int codigo;
        UnsupportedOperationException pendiente = buscarPendiente(e);
        if (pendiente != null) {
            System.out.println("PENDIENTE: " + pendiente.getMessage());
            codigo = 2;
        } else if (e instanceof AssertionError) {
            System.out.println(e.getMessage());
            codigo = 1;
        } else {
            System.out.println("Observado: se lanzó " + e);
            for (StackTraceElement marco : e.getStackTrace()) {
                if (marco.getClassName().startsWith("estudio.s")) {
                    System.out.println("    en " + marco);
                }
            }
            codigo = 1;
        }
        return codigo;
    }

    private static UnsupportedOperationException buscarPendiente(Throwable e) {
        UnsupportedOperationException encontrado = null;
        Throwable actual = e;
        while (actual != null && encontrado == null) {
            if (actual instanceof UnsupportedOperationException u) {
                encontrado = u;
            }
            actual = actual.getCause();
        }
        if (encontrado == null) {
            synchronized (erroresHilos) {
                for (Throwable t : erroresHilos) {
                    if (encontrado == null && t instanceof UnsupportedOperationException u) {
                        encontrado = u;
                    }
                }
            }
        }
        return encontrado;
    }

    private static void vigilante(String nombre) {
        Thread v = new Thread(() -> {
            try {
                Thread.sleep(LIMITE_MS);
            } catch (InterruptedException e) {
                return;
            }
            UnsupportedOperationException pendiente = buscarPendiente(new Exception());
            if (pendiente != null) {
                System.out.println("PENDIENTE: " + pendiente.getMessage());
                System.out.flush();
                Runtime.getRuntime().halt(2);
            }
            System.out.println("BLOQUEO: el escenario «" + nombre + "» no terminó en " + LIMITE_MS / 1000
                    + " s. Estado de los hilos de la prueba:");
            volcarHilos();
            System.out.flush();
            Runtime.getRuntime().halt(3);
        }, "vigilante");
        v.setDaemon(true);
        v.start();
    }

    /** Muestra dónde está cada hilo no demonio; útil para ver quién espera a quién. */
    public static void volcarHilos() {
        for (Map.Entry<Thread, StackTraceElement[]> e : Thread.getAllStackTraces().entrySet()) {
            Thread t = e.getKey();
            if (!t.isDaemon() && t != Thread.currentThread()) {
                System.out.println("  · " + t.getName() + " [" + t.getState() + "] " + dondeEsta(e.getValue()));
            }
        }
    }

    private static String dondeEsta(StackTraceElement[] pila) {
        String primero = pila.length > 0 ? pila[0].getMethodName() : "?";
        String propio = "";
        for (StackTraceElement marco : pila) {
            if (propio.isEmpty() && marco.getClassName().startsWith("estudio.s")) {
                propio = marco.getClassName().replaceFirst("^estudio\\.s\\d+\\.", "") + "." + marco.getMethodName()
                        + " línea " + marco.getLineNumber();
            }
        }
        return "en " + primero + (propio.isEmpty() ? "" : " ← " + propio);
    }

    // ------------------------------------------------------------------ hilos

    /** Crea (sin arrancar) un hilo que anota cualquier excepción. */
    public static Thread hilo(String nombre, Escenario cuerpo) {
        Thread t = new Thread(() -> {
            try {
                cuerpo.ejecutar();
            } catch (Throwable e) {
                erroresHilos.add(e);
            }
        }, nombre);
        return t;
    }

    public static Thread arrancar(String nombre, Escenario cuerpo) {
        Thread t = hilo(nombre, cuerpo);
        t.start();
        return t;
    }

    /** Espera a que terminen; si alguno sigue vivo, falla con el lugar donde espera. */
    public static void esperarFin(long ms, Thread... hilos) throws InterruptedException {
        long limite = System.currentTimeMillis() + ms;
        for (Thread t : hilos) {
            t.join(Math.max(1, limite - System.currentTimeMillis()));
        }
        relanzarErrores();
        for (Thread t : hilos) {
            if (t.isAlive()) {
                fallo("El hilo «" + t.getName() + "» no ha terminado tras " + ms + " ms; está "
                                + t.getState() + " " + dondeEsta(t.getStackTrace()) + ".",
                        "se queda esperando un recurso que nadie libera, o no comprueba la condición de salida.");
            }
        }
    }

    /** Relanza el primer error ocurrido en un hilo de trabajo. */
    public static void relanzarErrores() {
        Throwable primero = null;
        synchronized (erroresHilos) {
            for (Throwable t : erroresHilos) {
                if (primero == null || t instanceof UnsupportedOperationException) {
                    primero = t;
                }
            }
        }
        if (primero instanceof UnsupportedOperationException u) {
            throw u;
        }
        if (primero instanceof AssertionError a) {
            throw a;
        }
        if (primero != null) {
            throw new AssertionError("Observado: un hilo terminó con la excepción " + primero
                    + "\nCausa posible: mira la línea indicada en tu código.", primero);
        }
    }

    /**
     * Espera hasta que el hilo quede detenido (WAITING o BLOCKED). Devuelve false si
     * termina o sigue ejecutándose sin detenerse durante ms milisegundos.
     */
    public static boolean quedaDetenido(Thread t, long ms) throws InterruptedException {
        long limite = System.currentTimeMillis() + ms;
        boolean detenido = false;
        while (!detenido && t.isAlive() && System.currentTimeMillis() < limite) {
            Thread.State s = t.getState();
            detenido = s == Thread.State.WAITING || s == Thread.State.BLOCKED;
            if (!detenido) {
                Thread.sleep(5);
            }
        }
        if (!t.isAlive()) {
            relanzarErrores();
        }
        return detenido;
    }

    /** Espera hasta que se cumpla la condición o pase el tiempo. */
    public static boolean esperarHasta(java.util.function.BooleanSupplier condicion, long ms)
            throws InterruptedException {
        long limite = System.currentTimeMillis() + ms;
        boolean ok = condicion.getAsBoolean();
        while (!ok && System.currentTimeMillis() < limite) {
            Thread.sleep(2);
            ok = condicion.getAsBoolean();
        }
        return ok;
    }

    /** Barrera de la infraestructura; no se ofrece al alumno. */
    public static boolean aguardar(CountDownLatch señal, long ms) {
        boolean ok;
        try {
            ok = señal.await(ms, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            ok = false;
        }
        return ok;
    }

    // ------------------------------------------------------------------ pausas

    /**
     * Instala el observador de Pausa: no espera de verdad (1 ms), anota lo pedido y
     * comprueba si el hilo duerme reteniendo alguno de los recursos indicados.
     * Los recursos pueden ser SemaforoVigilado, CerrojoVigilado u objetos monitor.
     */
    public static void vigilarPausas(Object... recursos) {
        Pausa.observador = ms -> {
            pausasPedidas.add(ms);
            numeroPausas.incrementAndGet();
            for (Object r : recursos) {
                String retenido = null;
                if (r instanceof SemaforoVigilado s) {
                    int n = s.retenidosPorActual();
                    retenido = n > 0 ? n + " permiso(s) del " + s : null;
                } else if (r instanceof CerrojoVigilado c) {
                    retenido = c.isHeldByCurrentThread() ? "el " + c : null;
                } else if (Thread.holdsLock(r)) {
                    retenido = "el monitor de " + r.getClass().getSimpleName();
                }
                if (retenido != null) {
                    pausasConRecursos.add(Thread.currentThread().getName() + " pausa " + ms + " ms reteniendo "
                            + retenido);
                }
            }
            LongConsumer extra = alPausar;
            if (extra != null) {
                extra.accept(ms);
            }
            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                // la prueba no interrumpe hilos
            }
        };
    }

    public static void sinPausasConRecursos(String causa) {
        if (!pausasConRecursos.isEmpty()) {
            fallo("Se duerme conservando recursos: " + pausasConRecursos.get(0) + ".", causa);
        }
    }

    // ------------------------------------------------------------------ comprobaciones

    public static void fallo(String observado, String causaPosible) {
        throw new AssertionError("Observado: " + observado + "\nCausa posible: " + causaPosible);
    }

    public static void comprobar(boolean condicion, String observado, String causaPosible) {
        if (!condicion) {
            fallo(observado, causaPosible);
        }
    }

    public static void igual(Object esperado, Object real, String que, String causaPosible) {
        if (!java.util.Objects.equals(esperado, real)) {
            fallo(que + ": se esperaba " + esperado + " y hay " + real + ".", causaPosible);
        }
    }

    /** Comprueba que el semáforo vuelve a su estado inicial y que nadie liberó lo que no tenía. */
    public static void balance(SemaforoVigilado s) {
        if (s.liberacionesSinAdquirir.get() > 0) {
            fallo("Se liberan permisos de «" + s.nombre + "» que el hilo no había adquirido (se adquirieron "
                            + s.adquiridos.get() + " y se devolvieron " + s.liberados.get() + ").",
                    "un release() de más, o en un recorrido donde no hubo acquire.");
        }
        int disponibles = s.availablePermits();
        if (disponibles < s.inicial) {
            fallo("Al terminar quedan " + disponibles + " de " + s.inicial + " permisos disponibles en «"
                            + s.nombre + "»: se adquirieron " + s.adquiridos.get() + " y solo se devolvieron "
                            + s.liberados.get() + ".",
                    "algún recorrido (resultado negativo, ocupado, excepción…) no devuelve lo que adquirió.");
        }
        if (disponibles > s.inicial) {
            fallo("Al terminar hay " + disponibles + " permisos disponibles en «" + s.nombre + "», más de los "
                            + s.inicial + " iniciales (se adquirieron " + s.adquiridos.get() + " y se devolvieron "
                            + s.liberados.get() + ").",
                    "se libera más de lo adquirido.");
        }
    }

    /** El hilo no reintentó conservando permisos de este semáforo. */
    public static void sinReintentoReteniendo(SemaforoVigilado s) {
        if (s.reintentosReteniendo.get() > 0 || s.adquisicionesConPermiso.get() > 0) {
            fallo("Se conserva el permiso inicial mientras se reintenta en «" + s.nombre + "» ("
                            + s.reintentosReteniendo.get() + " intentos fallidos seguidos sin soltar, "
                            + s.adquisicionesConPermiso.get() + " permisos de lectura pedidos teniendo ya uno).",
                    "falta liberar el permiso de lectura antes de volver a intentarlo.");
        }
    }

    public static void cerrojoLibre(CerrojoVigilado c) {
        if (c.isLocked()) {
            fallo("El " + c + " sigue cerrado al terminar (cierres " + c.cierres.get() + ", aperturas "
                    + c.aperturas.get() + ").", "falta un unlock en algún recorrido; usa finally.");
        }
    }
}
