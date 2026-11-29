/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package helado;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Usuario
 */
public class Heladero extends Thread {

    int cantidadPorHacer;
    Nevera nevera;
    int nombre;
    public Heladero( Nevera nevera, int id) {
        this.cantidadPorHacer = (int) (Math.random() * 10 + 1);
        this.nevera = nevera;
        this.nombre=id;
    }

    public void run() {

        for (int i = 0; i < cantidadPorHacer; i++) {
            Helado h = new Helado();
            boolean esMetido;
            do {
                try {
                    Thread.sleep((int) (Math.random() * 4000 + 1000));
                } catch (InterruptedException ex) {
                    Logger.getLogger(Heladero.class.getName()).log(Level.SEVERE, null, ex);
                }
                esMetido = nevera.meterHelado(h);
              

            } while (!esMetido);

          

        }
        System.err.println("SOy el heladero "+ nombre +" y me voy");
    }

    public int getCantidadPorHacer() {
        return cantidadPorHacer;
    }

    public void setCantidadPorHacer(int cantidadPorHacer) {
        this.cantidadPorHacer = cantidadPorHacer;
    }

    public Nevera getNevera() {
        return nevera;
    }

    public void setNevera(Nevera nevera) {
        this.nevera = nevera;
    }

    public int getNombre() {
        return nombre;
    }

    public void setNombre(int nombre) {
        this.nombre = nombre;
    }

    @Override
    public String toString() {
        return "Heladero{" + "cantidadPorHacer=" + cantidadPorHacer + ", nevera=" + nevera + ", nombre=" + nombre + '}';
    }

    
    
}
