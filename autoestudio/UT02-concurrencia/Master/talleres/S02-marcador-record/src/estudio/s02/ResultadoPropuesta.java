package estudio.s02;

/** Resultado de proponer una puntuación. */
public enum ResultadoPropuesta {
    /** Superaba estrictamente el récord y ahora es el récord. */
    NUEVO_RECORD,
    /** Era menor o igual que el récord: nada cambia. */
    NO_SUPERA
}
