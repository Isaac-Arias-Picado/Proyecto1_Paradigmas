package cemestre.carga;

import cemestre.modelo.Combinacion;
import java.util.List;

/** Origen de las combinaciones evaluadas que usa la aplicacion. */
public interface FuenteCombinaciones {

    /**
     * @param juego juego de datos que se quiere cargar
     * @return combinaciones en el orden en que fueron evaluadas
     * @throws ExcepcionCarga si los datos faltan, estan mal formados o no coinciden
     */
    List<Combinacion> cargar(Juego juego) throws ExcepcionCarga;
}
