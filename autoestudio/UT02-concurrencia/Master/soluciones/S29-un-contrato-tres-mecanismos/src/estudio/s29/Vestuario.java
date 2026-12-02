package estudio.s29;

/** Ya escrito. El contrato común de las tres implementaciones (README.md). */
public interface Vestuario {
    ResultadoTaquilla ocupar();

    void liberar();

    void cerrar();

    int libres();
}
