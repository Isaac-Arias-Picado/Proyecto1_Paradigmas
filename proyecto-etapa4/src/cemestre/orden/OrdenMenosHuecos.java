package cemestre.orden;

import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Combinacion;
import cemestre.modelo.Dia;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public final class OrdenMenosHuecos implements CriterioOrden {
    @Override
    public String getNombre() {
        return "Menos huecos";
    }
    @Override
    public int compare(Combinacion a, Combinacion b) {
        int comparacion = Integer.compare(calcularMinutosHueco(a), calcularMinutosHueco(b));
        if (comparacion != 0) {
            return comparacion;
        }
        return Integer.compare(a.getId(), b.getId());
    }
    private int calcularMinutosHueco(Combinacion combinacion) {
        Map<Dia, List<BloqueHorario>> porDia = new HashMap<>();
        for (BloqueHorario bloque : combinacion.getBloques()) {
            Dia dia = bloque.getDia();
            if (!porDia.containsKey(dia)) {
                porDia.put(dia, new ArrayList<>());
            }
            porDia.get(dia).add(bloque);
        }

        int total = 0;
        for (List<BloqueHorario> bloques : porDia.values()) {
            ordenarBloques(bloques);
            int finAnterior = aMinutos(bloques.get(0).getFin());
            for (int i = 1; i < bloques.size(); i++) {
                int inicioActual = aMinutos(bloques.get(i).getInicio());
                int finActual = aMinutos(bloques.get(i).getFin());
                if (inicioActual > finAnterior) {
                    total += inicioActual - finAnterior;
                }
                if (finActual > finAnterior) {
                    finAnterior = finActual;
                }
            }
        }
        return total;
    }

    private void ordenarBloques(List<BloqueHorario> bloques) {
        for (int i = 0; i < bloques.size() - 1; i++) {
            for (int j = i + 1; j < bloques.size(); j++) {
                if (vaDespues(bloques.get(i), bloques.get(j))) {
                    BloqueHorario temporal = bloques.get(i);
                    bloques.set(i, bloques.get(j));
                    bloques.set(j, temporal);
                }
            }
        }
    }
    private boolean vaDespues(BloqueHorario primero, BloqueHorario segundo) {
        int inicioPrimero = aMinutos(primero.getInicio());
        int inicioSegundo = aMinutos(segundo.getInicio());
        if (inicioPrimero != inicioSegundo) {
            return inicioPrimero > inicioSegundo;
        }
        return aMinutos(primero.getFin()) > aMinutos(segundo.getFin());
    }

    private int aMinutos(LocalTime hora) {
        return hora.getHour() * 60 + hora.getMinute();
    }

    @Override
    public String toString() {
        return getNombre();
    }
}