

package estadoshilos;



/**
 *   Este ejemplo muestra como se comporta un programa que se ejecuta en único hilo
 * @author ntgra
 */
public class Raton implements Runnable {
    
    private String nombre;
    private int tiempoAlimentacion;
    public Raton(String nombre, int tiempoAlimentacion){
        super();
        this.nombre=nombre;
        this.tiempoAlimentacion = tiempoAlimentacion;
    }
    
    private void comer(){
        try{
            System.out.printf("El raton  %s ha comenzado a alimentarse%n", nombre);
            Thread.sleep(tiempoAlimentacion *1000);
            System.out.printf("El raton %s ha terminado de alimentarse %n", nombre);
        }
        catch(InterruptedException ex){
            
        }      
    }
    public void run(){
        this.comer();
    }
    
     public static void main(String[] args) {
        Raton fievel = new Raton("Fieel", 4);
        Raton jerry = new Raton("Jerry", 4);

        Raton pinky = new Raton("Pinky", 4);

        Raton mickey = new Raton("Mickey", 4);
        new Thread(fievel).start();
        new Thread(jerry).start();
        new Thread(pinky).start();
        new Thread(mickey).start();
    

        
    }

 /*
  La  creación de hilos mediante la implementación de la interface Runnable tiene una ventaja clara sobre la herencia de la clase Thread, al ser Java un lenguaje que no admite herencia
multiple, heredar de dicha clase impide otro tipo de herencias, limitando las posibilidades de diseño del software. 
Por otra parte, a través de la implementación mediante la interface Runable se pueden lanzar muchos hilos de ejecución sobre un único objeto, frente a la herencia de Thread que creará un objeto por cada hilo. 
*/
     
}
