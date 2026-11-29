package cemestre.modelo;

import java.util.Objects;

/** Hay mas cursos de un area de los que permite la politica. */
public final class RazonLimiteArea implements Razon {
    private final String area;

    public RazonLimiteArea(String area) {
        this.area = Objects.requireNonNull(area, "area");
    }

    public String getArea() {
        return area;
    }

    @Override
    public String descripcion() {
        return "Demasiados cursos del área " + area.replace('_', ' ');
    }
}
