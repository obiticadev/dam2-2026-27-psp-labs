package estudio.s20;

/** 3 niños en la misma fuente: ¿cuántos esperan al grifo y cuántos se van? */
public class Demo {
    public static void main(String[] args) {
        Fuente f = new Fuente();
        for (int i = 1; i <= 3; i++) {
            int id = i;
            new Thread(() -> {
                long t0 = System.currentTimeMillis();
                boolean ok = f.llenarBotella();
                System.out.println("Niño " + id + ": " + ok + " tras " + (System.currentTimeMillis() - t0) + " ms");
            }).start();
        }
    }
}
