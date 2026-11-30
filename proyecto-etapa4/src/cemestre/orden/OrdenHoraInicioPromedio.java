package cemestre.orden;

import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Combinacion;
import java.time.LocalTime;
import java.util.List;

public final class OrdenHoraInicioPromedio implements CriterioOrden {
    @Override
    public String getNombre() {
        return "Hora promedio de inicio";
    }
    @Override
    public int compare(Combinacion a, Combinacion b) {
        int comparacion = Double.compare(promedioInicio(a), promedioInicio(b));
        if (comparacion != 0) {
            return comparacion;
        }
        return Integer.compare(a.getId(), b.getId());
    }
    private double promedioInicio(Combinacion combinacion) {
        List<BloqueHorario> bloques = combinacion.getBloques();
        if (bloques.isEmpty()) {
            return Double.MAX_VALUE;
        }
        double sumaMinutos = 0;
        for (BloqueHorario bloque : bloques) {
            LocalTime inicio = bloque.getInicio();
            sumaMinutos += inicio.getHour() * 60 + inicio.getMinute();
        }
        return sumaMinutos / bloques.size();
    }

    @Override
    public String toString() {
        return getNombre();
    }
}