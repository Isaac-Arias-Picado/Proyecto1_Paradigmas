package cemestre.orden;

import cemestre.modelo.Combinacion;
import java.util.Comparator;

/**
 * Estrategia para ordenar combinaciones (patron Strategy).
 * Cada criterio sabe comparar dos combinaciones y describir su valor,
 * asi la interfaz puede cambiar de criterio sin saber cual esta usando.
 */
public interface CriterioOrden {

    /** Nombre que se muestra en el selector de la interfaz. */
    String getNombre();

    /** Comparador que deja primero las mejores combinaciones segun este criterio. */
    Comparator<Combinacion> comparador();

    /** Valor de la combinacion para este criterio, listo para mostrar. */
    String describirValor(Combinacion combinacion);
}
