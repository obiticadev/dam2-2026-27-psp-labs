package estudio.s29;

public enum ResultadoTaquilla {
    /** Se ha asignado una taquilla (libres disminuye en 1). */
    ASIGNADA,
    /** No quedaba ninguna libre: no se ha tocado nada. */
    LLENO,
    /** El vestuario está cerrado (prioridad sobre LLENO). */
    CERRADO
}
