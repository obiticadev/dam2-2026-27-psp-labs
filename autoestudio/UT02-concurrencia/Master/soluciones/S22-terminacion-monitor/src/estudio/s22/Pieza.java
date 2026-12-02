package estudio.s22;

/** Ya escrito. */
public class Pieza {
    final int numero;

    public Pieza(int numero) {
        this.numero = numero;
    }

    @Override
    public String toString() {
        return "pieza " + numero;
    }
}
