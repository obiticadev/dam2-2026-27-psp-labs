/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package sync;

/**
 *
 * @author aleja
 */
public class ClaseA implements Runnable{

    public static int valor=0; 
    
    
    @Override
    public void run() {
      
        synchronized(ClaseA.class){
            
            valor++;
            System.out.println("valor "+valor);
        
       }
        
        
        
    }
    
}
