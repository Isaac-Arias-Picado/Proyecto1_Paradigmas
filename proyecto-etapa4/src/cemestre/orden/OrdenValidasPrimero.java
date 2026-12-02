package cemestre.orden;

import cemestre.modelo.Combinacion;

/**
 * Pone primero las combinaciones validas y despues las rechazadas.
 * Dentro de cada grupo usa el criterio de menos dias para desempatar.
 */
public final class OrdenValidasPrimero implements CriterioOrden {
    private final CriterioOrden desempate = new OrdenMenosDias();
    @Override
    public String getNombre() {
        return "Válidas primero";
    }
    @Override
    public int compare(Combinacion a, Combinacion b) {
        // true va antes que false, por eso se compara b contra a
        int comparacion = Boolean.compare(b.esValida(), a.esValida());
        if (comparacion != 0) {
            return comparacion;
        }
        return desempate.compare(a, b);
    }
    @Override
    public String toString() {
        return getNombre();
    }
}
