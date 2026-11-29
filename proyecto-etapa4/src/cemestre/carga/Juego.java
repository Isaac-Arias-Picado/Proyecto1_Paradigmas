package cemestre.carga;

/** Juegos de datos que producen las etapas 2 y 3. */
public enum Juego {
    COMPUTADORES("computadores", "Computadores"),
    MATERIALES("materiales", "Materiales"),
    MIXTAS("mixtas", "Mixtas");

    private final String sufijo;
    private final String nombre;

    Juego(String sufijo, String nombre) {
        this.sufijo = sufijo;
        this.nombre = nombre;
    }

    /** Parte final del nombre de los archivos del juego. */
    String getSufijo() {
        return sufijo;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
