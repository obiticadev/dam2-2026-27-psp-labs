/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hilos;

/**
 *
 * @author Usuario
 */
public class HiloA extends Thread {

    public static int contador=0;
    
    public HiloA() {
    }

    @Override
    public void run() {
        contador++;
        System.out.println("Hola soy el HiloA "+contador);
     

}}
