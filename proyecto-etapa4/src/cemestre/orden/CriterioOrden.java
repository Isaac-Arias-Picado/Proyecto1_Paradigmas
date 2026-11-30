package cemestre.orden;

import cemestre.modelo.Combinacion;
import java.util.Comparator;

public interface CriterioOrden extends Comparator<Combinacion> {
    String getNombre();
}