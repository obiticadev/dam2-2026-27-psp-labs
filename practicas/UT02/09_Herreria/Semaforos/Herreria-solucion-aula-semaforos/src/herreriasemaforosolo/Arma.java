/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package herreriasemaforosolo;

/**
 *
 * @author aleja
 */
public class Arma {

    private String[] categoria = {"espada", "hacha", "martillo"};
    private int precio;
    private String tipo;

    public Arma() {

        int pos = (int) (Math.random() * 2);
      //  System.out.println("Creado arma POSICION "+pos);
        this.tipo = categoria[pos];

        switch (pos) {
            case 0:
                precio=2;
                break;
            case 1:
                precio=5;
                break;
            case 2:
                precio=7;
                break;
        }


    }

    public int getPrecio() {
        return precio;
    }

    public void setPrecio(int precio) {
        this.precio = precio;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    @Override
    public String toString() {
        return "Arma{ precio=" + precio + ", tipo=" + tipo + '}';
    }
    
    
    
    
    
    
    

}
