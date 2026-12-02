package estudio.s21;

import static estudio.prueba.Arnes.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PruebaS21 {
    public static void main(String[] args) {
        var e = escenarios();
        e.put("orden-de-llegada", PruebaS21::orden);
        e.put("sacar-en-vacia-espera-dormido-y-suelta-el-monitor", PruebaS21::esperaDormido);
        e.put("aviso-sin-platos-no-despierta-del-todo", PruebaS21::avisoEspurio);
        e.put("meter-en-llena-espera-y-despierta-al-sacar", PruebaS21::llena);
        e.put("estres-3-cocineros-3-camareros", PruebaS21::estres);
        ejecutar(args, e);
    }

    static void orden() throws Exception {
        Bandeja b = new Bandeja(3);
        b.meter("a");
        b.meter("b");
        igual("a", b.sacar(), "Primer plato sacado", "no se respeta el orden de llegada.");
        igual("b", b.sacar(), "Segundo plato sacado", "no se respeta el orden de llegada.");
        igual(0, b.cuantos(), "Platos al final", "meter/sacar no añaden o quitan exactamente uno.");
    }

    static void esperaDormido() throws Exception {
        Bandeja b = new Bandeja(2);
        String[] r = new String[1];
        Thread t = arrancar("camarero", () -> r[0] = b.sacar());
        comprobar(quedaDetenido(t, 1500) && t.getState() == Thread.State.WAITING,
                "sacar() en una bandeja vacía no queda esperando con wait() (estado " + t.getState() + ").",
                "no se espera, o se espera activamente con sleep en vez de wait().");
        Thread otro = arrancar("comprobador", b::cuantos);
        esperarFin(1000, otro);
        b.meter("sopa");
        esperarFin(2000, t);
        igual("sopa", r[0], "Plato recibido tras esperar", "no se despierta o no se saca el plato.");
    }

    static void avisoEspurio() throws Exception {
        Bandeja b = new Bandeja(2);
        String[] r = {"(sin terminar)"};
        Thread t = arrancar("camarero", () -> r[0] = b.sacar());
        comprobar(quedaDetenido(t, 1500), "sacar() en vacía no se queda esperando.", "falta el wait().");
        synchronized (b) {
            b.notifyAll(); // aviso sin que haya platos
        }
        Thread.sleep(300);
        comprobar(t.isAlive(), "sacar() terminó tras un aviso sin que hubiera platos (devolvió " + r[0] + ").",
                "la condición se comprueba con if en vez de while: tras despertar no se vuelve a mirar.");
        b.meter("pan");
        esperarFin(2000, t);
        igual("pan", r[0], "Plato recibido", "no se saca el plato correcto.");
    }

    static void llena() throws Exception {
        Bandeja b = new Bandeja(1);
        b.meter("primero");
        Thread t = arrancar("cocinero", () -> b.meter("segundo"));
        comprobar(quedaDetenido(t, 1500), "meter() en una bandeja llena no espera.", "no se comprueba la capacidad.");
        igual(1, b.cuantos(), "Platos con la bandeja llena", "se mete por encima de la capacidad.");
        igual("primero", b.sacar(), "Plato sacado", "orden incorrecto.");
        esperarHasta(() -> !t.isAlive(), 2000);
        comprobar(!t.isAlive(), "meter() sigue esperando tras haber hueco.",
                "sacar() no avisa (notifyAll) a quienes esperan hueco.");
        esperarFin(500, t);
        igual(1, b.cuantos(), "Platos tras despertar al cocinero", "el plato no se mete al despertar.");
    }

    static void estres() throws Exception {
        Bandeja b = new Bandeja(2);
        Map<String, Boolean> recibidos = new ConcurrentHashMap<>();
        Thread[] hilos = new Thread[6];
        for (int i = 0; i < 3; i++) {
            int id = i;
            hilos[i] = arrancar("cocinero-" + i, () -> {
                for (int j = 0; j < 200; j++) {
                    b.meter(id + "-" + j);
                }
            });
            hilos[3 + i] = arrancar("camarero-" + i, () -> {
                for (int j = 0; j < 200; j++) {
                    String p = b.sacar();
                    comprobar(p != null && recibidos.put(p, true) == null, "Plato nulo o repetido: " + p + ".",
                            "se saca sin comprobar con while que haya platos.");
                }
            });
        }
        esperarFin(6000, hilos);
        igual(600, recibidos.size(), "Platos distintos recibidos", "se pierden platos.");
        igual(0, b.cuantos(), "Platos al final", "no cuadran las entradas y salidas.");
    }
}
