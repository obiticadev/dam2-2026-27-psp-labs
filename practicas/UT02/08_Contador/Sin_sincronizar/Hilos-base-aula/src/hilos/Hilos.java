/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package hilos;

/**
 *
 * @author Usuario
 */
public class Hilos {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        while(true){
        HiloA h= new HiloA();
        Thread t= new Thread(h);
        t.start();
         HiloB h2= new HiloB();
        Thread f= new Thread(h2);
        f.start();
        }
    }
    
}
