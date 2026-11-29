package cemestre.carga;

import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Forma de los archivos JSON. Solo se declaran los campos que se utilizan.
 * Los numeros y booleanos son objetos para detectar los campos ausentes.
 */
final class DatosJson {

    private DatosJson() {
    }

    record CursoCatalogo(String codigo, String nombre, String carrera,
                         List<GrupoCatalogo> grupos) {
    }

    record GrupoCatalogo(Integer numero, List<Horario> horarios) {
    }

    record Horario(String dia,
                   @SerializedName("hora_inicio") String horaInicio,
                   @SerializedName("hora_fin") String horaFin) {
    }

    record ArchivoCombinaciones(List<CombinacionGenerada> combinaciones) {
    }

    record CombinacionGenerada(Integer id, List<CursoGenerado> cursos) {
    }

    record CursoGenerado(String codigo, Integer grupo, Integer creditos,
                         String carrera, String area) {
    }

    record ArchivoEvaluaciones(List<Evaluacion> resultados) {
    }

    /** Cada par es un arreglo con el codigo del curso y el numero de grupo. */
    record Evaluacion(Integer id, Boolean cumple,
                      @SerializedName("pares_curso_grupo") List<List<JsonElement>> pares,
                      RazonRechazo razon) {
    }

    record RazonRechazo(String regla, List<String> detalle) {
    }
}
