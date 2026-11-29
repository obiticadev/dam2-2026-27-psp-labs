/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gallinasbuitre202526;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Usuario
 */
public class Pulardas extends Thread {

    String nombre;
    Granjero granjero;
    Huevera huevera;

    public Pulardas(String nombre, Granjero granjero, Huevera huevera) {
        this.nombre = nombre;
        this.granjero = granjero;
        this.huevera = huevera;
    }

    public Pulardas(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public void run() {

        try {
            //  granjero.lock.lock();
            granjero.semaforoGranjero.acquire();
        } catch (InterruptedException ex) {
            Logger.getLogger(Pulardas.class.getName()).log(Level.SEVERE, null, ex);
        }
        while (granjero.esDormido) {

           // granjero.lock.unlock();
            granjero.semaforoGranjero.release();
            int peso = (int) ((Math.random() * 80) + 40);
            Huevo h = new Huevo(peso, nombre);
            huevera.meterHuevo(h);
            try {
                Thread.sleep(2000);
            } catch (InterruptedException ex) {
                Logger.getLogger(Pulardas.class.getName()).log(Level.SEVERE, null, ex);
            }
             try {
                 granjero.semaforoGranjero.acquire();
                 //   granjero.lock.lock();
             } catch (InterruptedException ex) {
                 Logger.getLogger(Pulardas.class.getName()).log(Level.SEVERE, null, ex);
             }

        }
       // granjero.lock.unlock();
        granjero.semaforoGranjero.release();
    }

}
