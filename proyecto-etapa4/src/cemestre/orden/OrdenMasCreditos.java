package cemestre.orden;

import cemestre.modelo.Combinacion;
public final class OrdenMasCreditos implements CriterioOrden {
    @Override
    public String getNombre() {
        return "Más créditos";
    }
    @Override
    public int compare(Combinacion a, Combinacion b) {
        int comparacion = Integer.compare(b.getCreditos(), a.getCreditos());
        if (comparacion != 0) {
            return comparacion;
        }
        return Integer.compare(a.getId(), b.getId());
    }
    @Override
    public String toString() {
        return getNombre();
    }
}