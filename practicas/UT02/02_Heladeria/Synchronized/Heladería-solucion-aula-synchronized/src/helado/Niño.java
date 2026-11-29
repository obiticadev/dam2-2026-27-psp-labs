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
public class Niño extends Thread  {
    int nombre;
    Nevera nevera;

    public Niño(int nombre, Nevera nevera) {
        this.nombre = nombre;
        this.nevera = nevera;
    }
    
     public void run() {
     
     while(true){
     
   
         System.out.println("voy a intentar sacar un helado");
                 Helado h = nevera.sacarHelado();
                 //if(h!=null)
                        //System.out.println("Soy un niño "+nombre+ "Y me comi el helado "+h.toString());        
                try {
                    Thread.sleep((int) (Math.random() * 4000 + 1000));
                } catch (InterruptedException ex) {
                    Logger.getLogger(Heladero.class.getName()).log(Level.SEVERE, null, ex);
                }
               
     
     
     
     
     
     }
    
}

    public int getNombre() {
        return nombre;
    }

    public void setNombre(int nombre) {
        this.nombre = nombre;
    }

  

    public Nevera getNevera() {
        return nevera;
    }

    public void setNevera(Nevera nevera) {
        this.nevera = nevera;
    }

    @Override
    public String toString() {
        return "Ni\u00f1o{" + "id=" + nombre + ", nevera=" + nevera + '}';
    }


}
