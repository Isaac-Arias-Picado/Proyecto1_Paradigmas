package cemestre.modelo;

import java.util.List;
import java.util.Objects;

/** Curso dentro de una combinacion, con el grupo elegido y sus bloques. */
public final class CursoMatriculado {
    private final String codigo;
    private final String nombre;
    private final String carrera;
    private final String area;
    private final int creditos;
    private final int grupo;
    private final List<BloqueHorario> bloques;

    public CursoMatriculado(String codigo, String nombre, String carrera, String area,
                            int creditos, int grupo, List<BloqueHorario> bloques) {
        this.codigo = Objects.requireNonNull(codigo, "codigo");
        this.nombre = Objects.requireNonNull(nombre, "nombre");
        this.carrera = Objects.requireNonNull(carrera, "carrera");
        this.area = Objects.requireNonNull(area, "area");
        this.creditos = creditos;
        this.grupo = grupo;
        this.bloques = List.copyOf(bloques);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCarrera() {
        return carrera;
    }

    public String getArea() {
        return area;
    }

    public int getCreditos() {
        return creditos;
    }

    public int getGrupo() {
        return grupo;
    }

    /** Lista no modificable. */
    public List<BloqueHorario> getBloques() {
        return bloques;
    }

    @Override
    public String toString() {
        return codigo + " " + nombre + " (grupo " + grupo + ")";
    }
}
