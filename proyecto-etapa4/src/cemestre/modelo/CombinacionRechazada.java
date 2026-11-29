package cemestre.modelo;

import java.util.List;
import java.util.Objects;

/** Combinacion rechazada, junto con la primera regla que incumple. */
public final class CombinacionRechazada extends Combinacion {
    private final Razon razon;

    public CombinacionRechazada(int id, List<CursoMatriculado> cursos, Razon razon) {
        super(id, cursos);
        this.razon = Objects.requireNonNull(razon, "razon");
    }

    public Razon getRazon() {
        return razon;
    }

    @Override
    public boolean esValida() {
        return false;
    }

    @Override
    public String getDescripcionEstado() {
        return razon.descripcion();
    }
}
