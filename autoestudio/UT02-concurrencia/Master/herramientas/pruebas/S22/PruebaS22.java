package estudio.s22;

import static estudio.prueba.Arnes.*;

public class PruebaS22 {
    public static void main(String[] args) {
        var e = escenarios();
        e.put("piezas-y-despues-fin", PruebaS22::secuencial);
        e.put("vacia-con-productores-espera", PruebaS22::espera);
        e.put("ultimo-productor-despierta-a-todos", PruebaS22::ultimoProductor);
        e.put("parada-de-emergencia-despierta-a-todos", PruebaS22::parada);
        e.put("aviso-espurio-no-da-fin", PruebaS22::espurio);
        ejecutar(args, e);
    }

    static void secuencial() throws Exception {
        Cinta c = new Cinta(1);
        c.meter(new Pieza(1));
        igual(1, c.sacar().numero, "Primera pieza", "no se saca la pieza.");
        c.productorTermina();
        comprobar(c.sacar() == Cinta.FIN, "Con la cinta vacía y sin productores no se devuelve FIN.",
                "falta la salida natural.");
    }

    static void espera() throws Exception {
        Cinta c = new Cinta(1);
        Pieza[] r = new Pieza[1];
        Thread t = arrancar("empaquetador", () -> r[0] = c.sacar());
        boolean dormido = quedaDetenido(t, 1000);
        comprobar(dormido && t.getState() == Thread.State.WAITING, "sacar() devolvió " + r[0]
                + " (o no durmió) con la cinta vacía y un productor vivo.",
                "se devuelve FIN aunque quedan productores, o no se usa wait().");
        c.meter(new Pieza(7));
        esperarFin(2000, t);
        igual(7, r[0].numero, "Pieza recibida al despertar", "no se saca la pieza que llega.");
    }

    static void ultimoProductor() throws Exception {
        Cinta c = new Cinta(2);
        Thread[] cons = new Thread[3];
        Pieza[] r = new Pieza[3];
        for (int i = 0; i < 3; i++) {
            int id = i;
            cons[i] = arrancar("empaquetador-" + i, () -> r[id] = c.sacar());
        }
        for (Thread t : cons) {
            quedaDetenido(t, 1000);
        }
        c.productorTermina();
        Thread.sleep(200);
        for (Thread t : cons) {
            comprobar(t.isAlive(), "Un empaquetador terminó cuando aún quedaba un productor.",
                    "no se tiene en cuenta productoresVivos.");
        }
        c.productorTermina();
        esperarFin(2000, cons);
        for (Pieza p : r) {
            comprobar(p == Cinta.FIN, "Un empaquetador recibió " + p + " en vez de FIN.", "salida natural incorrecta.");
        }
    }

    static void parada() throws Exception {
        Cinta c = new Cinta(1);
        Thread[] cons = new Thread[3];
        for (int i = 0; i < 3; i++) {
            cons[i] = arrancar("empaquetador-" + i, c::sacar);
        }
        for (Thread t : cons) {
            quedaDetenido(t, 1000);
        }
        c.pararEmergencia();
        esperarFin(2000, cons);
        c.meter(new Pieza(1));
        comprobar(c.sacar() == Cinta.FIN, "Tras la parada de emergencia se entregó una pieza.",
                "la parada no tiene prioridad sobre las piezas pendientes.");
    }

    static void espurio() throws Exception {
        Cinta c = new Cinta(1);
        Pieza[] r = new Pieza[1];
        Thread t = arrancar("empaquetador", () -> r[0] = c.sacar());
        quedaDetenido(t, 1000);
        synchronized (c) {
            c.notifyAll();
        }
        Thread.sleep(300);
        comprobar(t.isAlive(), "sacar() terminó (devolvió " + (r[0] == Cinta.FIN ? "FIN" : r[0])
                + ") tras un aviso sin piezas, sin parada y con productores.", "se usa if en vez de while.");
        c.productorTermina();
        esperarFin(2000, t);
    }
}
