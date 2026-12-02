package cemestre.modelo;

/**
 * Dias lectivos, en el orden en que se muestran en el horario.
 * Los nombres coinciden con los que exporta el catalogo de la etapa 1.
 */
public enum Dia {
    LUN("Lunes"),
    MAR("Martes"),
    MIE("Miércoles"),
    JUE("Jueves"),
    VIE("Viernes"),
    SAB("Sábado");

    private final String nombre;

    Dia(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}
