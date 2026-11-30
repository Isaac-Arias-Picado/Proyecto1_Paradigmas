package cemestre.orden;

import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Combinacion;
import cemestre.modelo.Dia;
import java.util.HashSet;
import java.util.Set;
public final class OrdenMenosDias implements CriterioOrden {
    @Override
    public String getNombre() {
        return "Menos días en el TEC";
    }
    @Override
    public int compare(Combinacion a, Combinacion b) {
        int comparacion = Integer.compare(contarDias(a), contarDias(b));
        if (comparacion != 0) {
            return comparacion;
        }
        return Integer.compare(a.getId(), b.getId());
    }
    private int contarDias(Combinacion combinacion) {
        Set<Dia> dias = new HashSet<>();
        for (BloqueHorario bloque : combinacion.getBloques()) {
            dias.add(bloque.getDia());
        }
        return dias.size();
    }
    @Override
    public String toString() {
        return getNombre();
    }
}