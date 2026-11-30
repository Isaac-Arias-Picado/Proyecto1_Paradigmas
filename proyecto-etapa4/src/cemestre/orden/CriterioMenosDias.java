package cemestre.orden;

import cemestre.modelo.Combinacion;
import java.util.Comparator;

/** Primero las combinaciones que obligan a ir menos dias al TEC. */
public final class CriterioMenosDias implements CriterioOrden {

    @Override
    public String getNombre() {
        return "Menos días en el TEC";
    }

    @Override
    public Comparator<Combinacion> comparador() {
        return Comparator.comparingInt(MetricasHorario::diasEnTec)
                .thenComparingInt(Combinacion::getId);
    }

    @Override
    public String describirValor(Combinacion combinacion) {
        int dias = MetricasHorario.diasEnTec(combinacion);
        return dias + (dias == 1 ? " día" : " días");
    }
}
