package estudio.s14;

/** Qué consigue un usuario al pedir transporte. */
public enum ResultadoPrestamo {
    /** Se ha retirado una bici (bicis disminuye en 1). */
    BICI,
    /** No quedaban bicis al leer y se ha conseguido un patinete (la alternativa). */
    PATINETE,
    /** El servicio estaba cerrado al comprobarlo: no se ha consumido nada. */
    CERRADO
}
