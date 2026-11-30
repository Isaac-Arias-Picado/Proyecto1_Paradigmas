package cemestre.orden;

import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Combinacion;
import cemestre.modelo.Dia;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.Map;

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

    /**
     * Promedio de la hora a la que empieza cada dia con clases, o sea la hora
     * de la primera clase de cada dia. Las clases que empiezan mas tarde en un
     * mismo dia no cuentan, porque el estudiante ya esta en el TEC.
     */
    private double promedioInicio(Combinacion combinacion) {
        Map<Dia, Integer> primeraClasePorDia = new EnumMap<>(Dia.class);
        for (BloqueHorario bloque : combinacion.getBloques()) {
            int inicio = aMinutos(bloque.getInicio());
            Integer actual = primeraClasePorDia.get(bloque.getDia());
            if (actual == null || inicio < actual) {
                primeraClasePorDia.put(bloque.getDia(), inicio);
            }
        }
        if (primeraClasePorDia.isEmpty()) {
            return Double.MAX_VALUE;
        }
        double sumaMinutos = 0;
        for (int minutos : primeraClasePorDia.values()) {
            sumaMinutos += minutos;
        }
        return sumaMinutos / primeraClasePorDia.size();
    }

    private int aMinutos(LocalTime hora) {
        return hora.getHour() * 60 + hora.getMinute();
    }

    @Override
    public String toString() {
        return getNombre();
    }
}