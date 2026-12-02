package estudio.s16;

public enum ResultadoOlla {
    /** Olla retirada y preparada; el concursante se la queda. */
    OLLA,
    /** No quedaban ollas al leer: no se reintenta. */
    AGOTADAS,
    /** Cerrado antes de empezar o durante la preparación (la olla se devuelve). */
    CERRADA
}
