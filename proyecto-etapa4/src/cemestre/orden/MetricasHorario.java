package cemestre.orden;

import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Combinacion;
import cemestre.modelo.Dia;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Calculos sobre el horario de una combinacion que comparten los criterios. */
final class MetricasHorario {

    private MetricasHorario() {
    }

    /** Bloques agrupados por dia, cada lista ordenada por hora de inicio. */
    static Map<Dia, List<BloqueHorario>> bloquesPorDia(Combinacion combinacion) {
        Map<Dia, List<BloqueHorario>> porDia = new EnumMap<>(Dia.class);
        for (BloqueHorario bloque : combinacion.getBloques()) {
            porDia.computeIfAbsent(bloque.getDia(), d -> new ArrayList<>()).add(bloque);
        }
        for (List<BloqueHorario> bloques : porDia.values()) {
            bloques.sort(Comparator.comparing(BloqueHorario::getInicio));
        }
        return porDia;
    }

    /** Cantidad de dias distintos en que hay clases. */
    static int diasEnTec(Combinacion combinacion) {
        return bloquesPorDia(combinacion).size();
    }
}
