package cemestre.carga;

import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Dia;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Indice de los catalogos de la etapa 1 por carrera, codigo y grupo.
 * La carrera forma parte de la clave porque un curso compartido ofrece
 * grupos distintos en cada plan.
 */
final class CatalogoCursos {

    private record Clave(String carrera, String codigo, int grupo) {
    }

    record Entrada(String nombre, List<BloqueHorario> bloques) {
    }

    private static final Type TIPO_CATALOGO =
            new TypeToken<List<DatosJson.CursoCatalogo>>() { }.getType();

    private final Map<Clave, Entrada> entradas = new HashMap<>();

    void agregar(Path archivo, LectorJson lector) throws ExcepcionCarga {
        List<DatosJson.CursoCatalogo> cursos = lector.leer(archivo, TIPO_CATALOGO);
        for (DatosJson.CursoCatalogo curso : cursos) {
            if (curso == null || curso.codigo() == null || curso.nombre() == null
                    || curso.carrera() == null || curso.grupos() == null) {
                throw new ExcepcionCarga("Hay un curso incompleto en " + archivo);
            }
            for (DatosJson.GrupoCatalogo grupo : curso.grupos()) {
                if (grupo == null || grupo.numero() == null || grupo.horarios() == null) {
                    throw new ExcepcionCarga(
                            "Hay un grupo incompleto en el curso " + curso.codigo());
                }
                Clave clave = new Clave(curso.carrera(), curso.codigo(), grupo.numero());
                Entrada entrada = new Entrada(curso.nombre(),
                        convertirHorarios(curso.codigo(), grupo.horarios()));
                entradas.put(clave, entrada);
            }
        }
    }

    Entrada buscar(String carrera, String codigo, int grupo) throws ExcepcionCarga {
        Entrada entrada = entradas.get(new Clave(carrera, codigo, grupo));
        if (entrada == null) {
            throw new ExcepcionCarga("El curso " + codigo + " grupo " + grupo
                    + " no está en el catálogo de " + carrera);
        }
        return entrada;
    }

    private List<BloqueHorario> convertirHorarios(String codigo,
                                                  List<DatosJson.Horario> horarios)
            throws ExcepcionCarga {
        List<BloqueHorario> bloques = new ArrayList<>();
        for (DatosJson.Horario horario : horarios) {
            if (horario == null || horario.dia() == null
                    || horario.horaInicio() == null || horario.horaFin() == null) {
                throw new ExcepcionCarga("Hay un horario incompleto en el curso " + codigo);
            }
            try {
                bloques.add(new BloqueHorario(
                        Dia.valueOf(horario.dia()),
                        LocalTime.parse(horario.horaInicio()),
                        LocalTime.parse(horario.horaFin())));
            } catch (IllegalArgumentException | DateTimeParseException e) {
                throw new ExcepcionCarga("Hay un horario inválido en el curso " + codigo, e);
            }
        }
        return bloques;
    }
}
