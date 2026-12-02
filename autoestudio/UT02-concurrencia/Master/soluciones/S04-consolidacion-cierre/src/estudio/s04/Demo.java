package estudio.s04;

import java.util.concurrent.Semaphore;

/** 6 corredores intentan inscribirse mientras la organización cierra. */
public class Demo {
    public static void main(String[] args) throws InterruptedException {
        Inscripciones ins = new Inscripciones(new Semaphore(1));
        for (int i = 1; i <= 6; i++) {
            int id = i;
            new Thread(() -> System.out.println("Corredor " + id + " inscrito: " + ins.inscribirSiAbierto())).start();
        }
        ins.cerrar();
        System.out.println("Cerrado. ¿Cuántos se inscribieron? Ejecuta varias veces.");
    }
}
