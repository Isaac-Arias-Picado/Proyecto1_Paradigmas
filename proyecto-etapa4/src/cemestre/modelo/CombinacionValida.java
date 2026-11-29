package cemestre.modelo;

import java.util.List;

/** Combinacion que cumple la politica academica. */
public final class CombinacionValida extends Combinacion {

    public CombinacionValida(int id, List<CursoMatriculado> cursos) {
        super(id, cursos);
    }

    @Override
    public boolean esValida() {
        return true;
    }

    @Override
    public String getDescripcionEstado() {
        return "Cumple la política académica";
    }
}
