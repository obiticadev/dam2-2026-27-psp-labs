import java.util.Random;

/** V2: dos generadores y un buscador, sin interrupt ni espera activa. */
public class Sopa {
    static class Recurso {
        final StringBuilder letras = new StringBuilder();
        final Random azar;
        boolean fin;
        int intentos;
        Recurso(long semilla) { azar = new Random(semilla); }
        synchronized boolean generar() throws InterruptedException {
            while (letras.length() == 2 && !fin) wait();
            if (fin) return false;
            letras.append((char) ('a' + azar.nextInt(26)));
            notifyAll();
            return true;
        }
        synchronized boolean buscar() throws InterruptedException {
            while (letras.length() < 2 && !fin) wait();
            if (fin) return false;
            intentos++;
            if (letras.toString().equals("az")) {
                fin = true;
                notifyAll(); // Despertar también a los generadores con buffer lleno.
                return false;
            }
            // Salvaguarda de prueba, no altera la combinación ni fuerza un acierto.
            if (intentos == 1_000_000) {
                fin = true;
                notifyAll();
                throw new AssertionError("No se encontró az dentro del límite de seguridad");
            }
            letras.setLength(0);
            notifyAll();
            return true;
        }
    }
    public static void main(String[] args) throws InterruptedException {
        Recurso recurso = new Recurso(args.length > 0 ? Long.parseLong(args[0]) : 27);
        Runnable generar = () -> {
            try { while (recurso.generar()) { } }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        };
        Thread a = new Thread(generar, "Generador-A"), b = new Thread(generar, "Generador-B");
        Thread buscador = new Thread(() -> {
            try { while (recurso.buscar()) { } }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }, "Buscador");
        a.start(); b.start(); buscador.start();
        a.join(); b.join(); buscador.join();
        if (!recurso.letras.toString().equals("az")) throw new AssertionError("Combinación incorrecta");
        System.out.println("Encontrado az; intentos=" + recurso.intentos);
        System.out.println("FIN: tres hilos terminados sin interrupt");
    }
}
