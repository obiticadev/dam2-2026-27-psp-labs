package estudio.s30;

import static estudio.prueba.Arnes.*;

import estudio.prueba.SemaforoVigilado;

public class PruebaS30 {
    static final int N = 10;
    static SemaforoVigilado scu, sci, smb;

    static Rocodromo rocodromo(int cuerdas, int boulder) {
        scu = new SemaforoVigilado("cuerdas", N);
        sci = new SemaforoVigilado("cierre", N);
        smb = new SemaforoVigilado("boulder", 1);
        vigilarPausas(scu, sci, smb);
        return new Rocodromo(cuerdas, boulder, scu, sci, smb, N);
    }

    static void balances() {
        balance(scu);
        balance(sci);
        balance(smb);
    }

    public static void main(String[] args) {
        var e = escenarios();
        e.put("cierre-leer-con-1-escribir-con-n", PruebaS30::cierre);
        e.put("cuerda-boulder-cerrado", PruebaS30::tres);
        e.put("calentamiento-de-2-s-sin-permisos", PruebaS30::calentamiento);
        e.put("cierre-durante-el-calentamiento-devuelve-la-cuerda", PruebaS30::cierreDurante);
        e.put("ocupado-no-usa-boulder-ni-retiene", PruebaS30::ocupado);
        e.put("sin-nada-espera-al-cierre", PruebaS30::sinNada);
        e.put("estres-con-cierre", PruebaS30::estres);
        ejecutar(args, e);
    }

    static void cierre() throws Exception {
        Rocodromo r = rocodromo(1, 1);
        sci.acquireUninterruptibly(N - 1);
        Thread t = arrancar("lector", r::estaCerrado);
        boolean espera = quedaDetenido(t, 800);
        sci.release(N - 1);
        esperarFin(1000, t);
        comprobar(!espera, "estaCerrado esperó con un permiso libre.", "la lectura pide más de 1 permiso.");
        sci.acquireUninterruptibly();
        Thread c = arrancar("cierra", r::cerrar);
        boolean esperaCerrar = quedaDetenido(c, 800);
        boolean durante = r.cerrado;
        sci.release();
        esperarFin(1000, c);
        comprobar(esperaCerrar && !durante, "cerrar() escribió con un lector dentro.", "la escritura no toma los N.");
        comprobar(r.estaCerrado(), "estaCerrado() es false tras cerrar.", "no se asigna la bandera.");
        balances();
    }

    static void tres() {
        Rocodromo r = rocodromo(1, 1);
        igual(ResultadoActividad.CUERDA, r.obtenerActividad(), "Con cuerda", "no se retira la cuerda.");
        igual(ResultadoActividad.BOULDER, r.obtenerActividad(), "Sin cuerdas", "no se usa el boulder.");
        r.cerrar();
        igual(ResultadoActividad.CERRADO, r.obtenerActividad(), "Cerrado", "no se consulta el cierre.");
        comprobar(r.cuerdas == 0 && r.plazasBoulder == 0, "Cuerdas " + r.cuerdas + ", boulder " + r.plazasBoulder,
                "las unidades no se consumen bien.");
        balances();
    }

    static void calentamiento() {
        Rocodromo r = rocodromo(1, 0);
        r.obtenerActividad();
        igual(java.util.List.of(Rocodromo.CALENTAMIENTO_MS), java.util.List.copyOf(pausasPedidas), "Pausas pedidas (ms)",
                "el calentamiento debe ser una pausa de CALENTAMIENTO_MS milisegundos.");
        sinPausasConRecursos("el calentamiento debe hacerse sin permisos.");
        balances();
    }

    static void cierreDurante() {
        Rocodromo r = rocodromo(1, 1);
        alPausar = ms -> {
            if (ms == Rocodromo.CALENTAMIENTO_MS) {
                r.cerrar();
            }
        };
        igual(ResultadoActividad.CERRADO, r.obtenerActividad(), "Cierre durante el calentamiento", "no se mira el cierre tras calentar.");
        igual(1, r.cuerdas, "Cuerdas tras cerrar durante el calentamiento", "la cuerda no se devuelve: se pierde la unidad.");
        igual(1, r.plazasBoulder, "Plazas de boulder", "se usa la alternativa al cerrar.");
        balances();
    }

    static void ocupado() throws Exception {
        Rocodromo r = rocodromo(1, 1);
        scu.acquireUninterruptibly();
        ResultadoActividad[] res = new ResultadoActividad[1];
        Thread t = arrancar("escalador", () -> res[0] = r.obtenerActividad());
        esperarHasta(() -> numeroPausas.get() >= 2, 2000);
        int boulderDurante = r.plazasBoulder;
        scu.release();
        esperarFin(2000, t);
        comprobar(boulderDurante == 1 && res[0] == ResultadoActividad.CUERDA,
                "Se utiliza la alternativa aunque todavía hay existencias (resultado " + res[0] + ").",
                "ocupado se trata como «no quedan cuerdas».");
        sinReintentoReteniendo(scu);
        sinPausasConRecursos("las pausas deben hacerse sin permisos.");
        balances();
    }

    static void sinNada() throws Exception {
        Rocodromo r = rocodromo(0, 0);
        ResultadoActividad[] res = new ResultadoActividad[1];
        Thread t = arrancar("escalador", () -> res[0] = r.obtenerActividad());
        esperarHasta(() -> numeroPausas.get() >= 3, 2000);
        r.cerrar();
        esperarFin(2000, t);
        igual(ResultadoActividad.CERRADO, res[0], "Sin cuerdas ni boulder y después cierre", "no se termina al cerrar.");
        balances();
    }

    static void estres() throws Exception {
        Rocodromo r = rocodromo(3, 2);
        ResultadoActividad[] res = new ResultadoActividad[8];
        Thread[] h = new Thread[8];
        for (int i = 0; i < 8; i++) {
            int id = i;
            h[i] = arrancar("escalador-" + i, () -> res[id] = r.obtenerActividad());
        }
        esperarHasta(() -> {
            int sin = 0;
            for (ResultadoActividad x : res) {
                sin += x == null ? 1 : 0;
            }
            return sin <= 3;
        }, 4000);
        r.cerrar();
        esperarFin(4000, h);
        int c = 0, b = 0, x = 0;
        for (ResultadoActividad v : res) {
            c += v == ResultadoActividad.CUERDA ? 1 : 0;
            b += v == ResultadoActividad.BOULDER ? 1 : 0;
            x += v == ResultadoActividad.CERRADO ? 1 : 0;
        }
        comprobar(c == 3 && b == 2 && x == 3, "Resultados: " + c + " cuerdas, " + b + " boulder, " + x + " cerrado.",
                "se presta de más o de menos, o alguien no termina.");
        balances();
    }
}
