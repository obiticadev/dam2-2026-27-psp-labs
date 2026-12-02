package estudio.s02;

import java.util.Random;
import java.util.concurrent.Semaphore;

/** 5 jugadores juegan 3 partidas cada uno y proponen su puntuación. */
public class Demo {
    public static void main(String[] args) throws InterruptedException {
        Marcador marcador = new Marcador(new Semaphore(1));
        Thread[] jugadores = new Thread[5];
        for (int i = 0; i < jugadores.length; i++) {
            int id = i + 1;
            jugadores[i] = new Thread(() -> {
                Random azar = new Random();
                for (int p = 0; p < 3; p++) {
                    int puntos = azar.nextInt(1000);
                    System.out.println("Jugador " + id + " propone " + puntos + ": " + marcador.proponerRecord(puntos));
                }
            });
            jugadores[i].start();
        }
        for (Thread j : jugadores) {
            j.join();
        }
        System.out.println("Récord final: " + marcador.leerRecord());
    }
}
