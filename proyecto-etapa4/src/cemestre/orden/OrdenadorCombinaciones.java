package cemestre.orden;

import cemestre.modelo.Combinacion;
import java.util.ArrayList;
import java.util.List;
public final class OrdenadorCombinaciones {
    private CriterioOrden criterio;

    public OrdenadorCombinaciones(CriterioOrden criterio) {
        if (criterio == null) {
            throw new NullPointerException("criterio");
        }
        this.criterio = criterio;
    }
    public CriterioOrden getCriterio() {
        return criterio;
    }
    public void setCriterio(CriterioOrden criterio) {
        if (criterio == null) {
            throw new NullPointerException("criterio");
        }
        this.criterio = criterio;
    }
    public List<Combinacion> ordenar(List<Combinacion> combinaciones) {
        if (combinaciones == null) {
            throw new NullPointerException("combinaciones");
        }
        List<Combinacion> ordenadas = new ArrayList<>(combinaciones);
        ordenadas.sort(criterio);
        return ordenadas;
    }
}