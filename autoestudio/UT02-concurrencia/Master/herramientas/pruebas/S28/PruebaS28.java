package estudio.s28;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;
import java.util.concurrent.CountDownLatch;

public class PruebaS28 {
    static final int N = 6;
    static SemaforoVigilado sb, sr;

    static Lanzador lanzador(int bolas) {
        sb = new SemaforoVigilado("bolas", N);
        sr = new SemaforoVigilado("reloj", N);
        Reloj reloj = new Reloj(sr, N);
        Lanzador l = new Lanzador(bolas, sb, N, reloj, new CanonNieve(reloj));
        vigilarPausas(sb, sr, l.canon);
        return l;
    }

    public static void main(String[] args) {
        var e = escenarios();
        e.put("dormir-usa-milisegundos", PruebaS28::milisegundos);
        e.put("canon-fabrica-sin-retener-el-monitor", PruebaS28::canonMonitor);
        e.put("canon-en-uso-el-otro-espera-con-pausas", PruebaS28::canonEnUso);
        e.put("fin-durante-la-preparacion-devuelve-la-bola", PruebaS28::finDurante);
        e.put("ocupado-pausa-antes-de-reintentar", PruebaS28::ocupado);
        ejecutar(args, e);
    }

    static void milisegundos() {
        Lanzador l = lanzador(1);
        l.dormir(1500);
        igual(java.util.List.of(1500L), java.util.List.copyOf(pausasPedidas), "Pausa pedida al llamar dormir(1500) (ms)",
                "se interpreta el valor como segundos: Duration.ofSeconds(ms) multiplica por 1000.");
    }

    static void canonMonitor() {
        Lanzador l = lanzador(0);
        comprobar(l.canon.fabricarBola(), "fabricarBola devolvió false sin haber terminado el juego.", "condición incorrecta.");
        sinPausasConRecursos("se fabrica dentro del monitor: sleep no lo libera.");
        comprobar(!l.canon.enUso, "El cañón queda marcado en uso.", "no se libera la reserva.");
    }

    static void canonEnUso() throws Exception {
        Lanzador l = lanzador(0);
        CountDownLatch fabricando = new CountDownLatch(1);
        CountDownLatch seguir = new CountDownLatch(1);
        CountDownLatch otroEspera = new CountDownLatch(1);
        alPausar = ms -> {
            if (ms == CanonNieve.FABRICAR_MS && fabricando.getCount() > 0) {
                fabricando.countDown();
                aguardar(seguir, 3000);
            } else if (ms == CanonNieve.ESPERA_MS) {
                otroEspera.countDown();
            }
        };
        Thread a = arrancar("niño-A", l.canon::fabricarBola);
        aguardar(fabricando, 2000);
        Thread b = arrancar("niño-B", l.canon::fabricarBola);
        boolean bEspera = aguardar(otroEspera, 1000);
        Thread.State estadoB = b.getState();
        comprobar(l.canon.enUso || !a.isAlive(), "Mientras A fabrica, el cañón no está marcado en uso.",
                "la bandera enUso nunca se pone a true (igual que esUsada en 30Nov).");
        l.reloj.terminar();
        seguir.countDown();
        esperarFin(3000, a, b);
        comprobar(bEspera, "Mientras A fabricaba, B no hizo pausas de espera (estado " + estadoB + ").",
                "B espera bloqueado en el monitor porque A duerme dentro de synchronized.");
    }

    static void finDurante() {
        Lanzador l = lanzador(2);
        alPausar = ms -> {
            if (ms == Lanzador.PREPARAR_MS) {
                l.reloj.terminar();
            }
        };
        igual(ResultadoBola.JUEGO_TERMINADO, l.obtenerBola(), "Resultado si termina durante la preparación",
                "no se vuelve a mirar el reloj tras preparar.");
        igual(2, l.bolas, "Bolas tras terminar durante la preparación", "la bola retirada no se devuelve: se pierde la unidad.");
        balance(sb);
        balance(sr);
    }

    static void ocupado() throws Exception {
        Lanzador l = lanzador(1);
        sb.acquireUninterruptibly(); // lector externo
        ResultadoBola[] r = new ResultadoBola[1];
        Thread t = arrancar("niño", () -> r[0] = l.obtenerBola());
        boolean pausa = esperarHasta(() -> numeroPausas.get() >= 1, 800);
        int intentos = sb.intentosFallidos.get();
        sb.release();
        esperarFin(2000, t);
        comprobar(pausa, "Con bolas pero ocupado, se reintentó " + intentos + " veces sin ninguna pausa.",
                "se repite el bucle inmediatamente (espera activa).");
        igual(ResultadoBola.BOLA_PREPARADA, r[0], "Resultado cuando el lector se va", "no se progresa.");
        balance(sb);
    }
}
