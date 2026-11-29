/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package gallinasbuitre202526;

import java.util.Stack;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;

/**
 *
 * @author Usuario
 */
public class GallinasBuitre202526 {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here

        Granjero granjero = new Granjero();
        Stack<Huevo> hueveraPila = new Stack<Huevo>();
     //   ReentrantLock lockHuevera = new ReentrantLock();
        Semaphore semaforoHuevera= new Semaphore(20);
        Huevera huevera = new Huevera(hueveraPila, semaforoHuevera,granjero);
//Inicio Gallina
        for (int i = 0; i < 10; i++) {

            Gallina g = new Gallina(i + "", granjero, huevera);
            Thread t = new Thread(g);
            t.start();
        }
//Inicio Pularda
        for (int i = 0; i < 5; i++) {

            Pulardas g = new Pulardas(i + "", granjero, huevera);
            Thread t = new Thread(g);
            t.start();
        }
        //Inicio Buitre
        for (int i = 0; i < 2; i++) {

            Buitre g = new Buitre(granjero, huevera);
            Thread t = new Thread(g);
            t.start();
        }
//Inicio Hurraca
        for (int i = 0; i < 3; i++) {

            Hurraca g = new Hurraca(granjero, huevera);
            Thread t = new Thread(g);
            t.start();
        }

        //Inicio granjero
        Thread h = new Thread(granjero);
        h.start();

    }

}
