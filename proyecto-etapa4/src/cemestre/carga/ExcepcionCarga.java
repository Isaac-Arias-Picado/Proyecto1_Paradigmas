package cemestre.carga;

/** Error al leer o unir los datos de las etapas anteriores. */
public class ExcepcionCarga extends Exception {
    private static final long serialVersionUID = 1L;

    public ExcepcionCarga(String mensaje) {
        super(mensaje);
    }

    public ExcepcionCarga(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
