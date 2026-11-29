/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package estadoshilos;

import java.util.ArrayList;

/**
 *
 * @author ntgra
 */
public class EstadosHilos {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        Raton mickey = new Raton("Michey", 6);
        ArrayList<Thread.State> estadosHilo = new ArrayList();
        Thread h = new Thread(mickey);

        estadosHilo.add(h.getState());
        h.start();
        while (h.getState() != Thread.State.TERMINATED) {
            if (!estadosHilo.contains((h.getState()))) {
                estadosHilo.add(h.getState());
            }
        }
         if (!estadosHilo.contains((h.getState()))) {
                estadosHilo.add(h.getState());
            }
         for(Thread.State estado: estadosHilo){
             System.out.println(estado);
             
         }
    }

}
