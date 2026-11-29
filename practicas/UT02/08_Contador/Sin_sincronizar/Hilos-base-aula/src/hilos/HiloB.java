/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hilos;

/**
 *
 * @author Usuario
 */
public class HiloB implements Runnable{

    @Override
    public void run() {
       HiloA.contador--;
        System.out.println("Hola soy el HiloB "+HiloA.contador);
    }
    
}
