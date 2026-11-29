/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package helado;

/**
 *
 * @author Usuario
 */
public class Iniciador {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        
        Nevera nevera= new Nevera();
        
        for(int i=0; i<5;i++){
        Heladero heladero= new Heladero(nevera,i);
        Thread t= new Thread(heladero);
        t.start();
        }
          for(int i=0; i<10;i++){
        Niño niño= new Niño(i,nevera);
        Thread t= new Thread(niño);
        t.start();
        }
        
        
    }
    
}
