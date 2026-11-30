package cemestre.orden;

import cemestre.modelo.Combinacion;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Contexto del patron Strategy. Guarda el criterio elegido y ordena las
 * combinaciones con el, sin saber cual criterio concreto esta usando.
 */
public final class OrdenadorCombinaciones {
    private CriterioOrden criterio;

    public OrdenadorCombinaciones(CriterioOrden criterio) {
        this.criterio = Objects.requireNonNull(criterio, "criterio");
    }

    public CriterioOrden getCriterio() {
        return criterio;
    }

    /** Cambia la estrategia de orden en tiempo de ejecucion. */
    public void setCriterio(CriterioOrden criterio) {
        this.criterio = Objects.requireNonNull(criterio, "criterio");
    }

    /** Devuelve una lista nueva ordenada; la original no se modifica. */
    public List<Combinacion> ordenar(List<Combinacion> combinaciones) {
        List<Combinacion> ordenadas = new ArrayList<>(combinaciones);
        ordenadas.sort(criterio.comparador());
        return List.copyOf(ordenadas);
    }
}
