package cemestre.carga;

import cemestre.modelo.Combinacion;
import cemestre.modelo.CombinacionRechazada;
import cemestre.modelo.CombinacionValida;
import cemestre.modelo.CursoMatriculado;
import cemestre.modelo.Razon;
import cemestre.modelo.RazonBalance;
import cemestre.modelo.RazonIncompatibilidad;
import cemestre.modelo.RazonLimiteArea;
import com.google.gson.JsonElement;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Adapta los archivos de las etapas 1, 2 y 3 al modelo de la aplicacion.
 * Las combinaciones se toman de la carpeta de entradas de la etapa 3, que son
 * exactamente las que se evaluaron.
 */
public final class AdaptadorArchivosEtapas implements FuenteCombinaciones {
    private static final Path CARPETA_CATALOGOS =
            Path.of("proyecto-etapa1", "Project1", "data", "salida");
    private static final Path CARPETA_COMBINACIONES =
            Path.of("proyecto-etapa3", "datos", "entradas");
    private static final Path CARPETA_EVALUACIONES =
            Path.of("proyecto-etapa3", "datos", "salidas");

    private final Path raiz;
    private final LectorJson lector = new LectorJson();

    /** @param raiz carpeta del repositorio que contiene las cuatro etapas */
    public AdaptadorArchivosEtapas(Path raiz) {
        this.raiz = Objects.requireNonNull(raiz, "raiz");
    }

    /** Los archivos se leen en cada llamada para reflejar la ultima ejecucion. */
    @Override
    public List<Combinacion> cargar(Juego juego) throws ExcepcionCarga {
        CatalogoCursos catalogo = cargarCatalogos();
        Map<Integer, DatosJson.CombinacionGenerada> generadas = cargarGeneradas(juego);

        Path archivo = raiz.resolve(CARPETA_EVALUACIONES)
                .resolve("evaluaciones_" + juego.getSufijo() + ".json");
        DatosJson.ArchivoEvaluaciones evaluaciones =
                lector.leer(archivo, DatosJson.ArchivoEvaluaciones.class);
        if (evaluaciones.resultados() == null) {
            throw new ExcepcionCarga("Falta la lista de resultados en " + archivo);
        }

        List<Combinacion> combinaciones = new ArrayList<>();
        for (DatosJson.Evaluacion evaluacion : evaluaciones.resultados()) {
            if (evaluacion == null || evaluacion.id() == null
                    || evaluacion.cumple() == null || evaluacion.pares() == null) {
                throw new ExcepcionCarga("Hay un resultado incompleto en " + archivo);
            }
            // Cada combinacion se retira al usarla, asi un id repetido tambien falla.
            DatosJson.CombinacionGenerada generada = generadas.remove(evaluacion.id());
            if (generada == null) {
                throw new ExcepcionCarga("La evaluación " + evaluacion.id()
                        + " no tiene una combinación correspondiente o está repetida");
            }
            verificarMismosCursos(evaluacion, generada);
            combinaciones.add(convertir(evaluacion, generada, catalogo));
        }
        if (!generadas.isEmpty()) {
            throw new ExcepcionCarga("Hay " + generadas.size()
                    + " combinaciones sin evaluar. Ejecute de nuevo la etapa 3");
        }
        return List.copyOf(combinaciones);
    }

    private CatalogoCursos cargarCatalogos() throws ExcepcionCarga {
        CatalogoCursos catalogo = new CatalogoCursos();
        for (Juego carrera : List.of(Juego.COMPUTADORES, Juego.MATERIALES)) {
            Path archivo = raiz.resolve(CARPETA_CATALOGOS)
                    .resolve("catalogo_" + carrera.getSufijo() + ".json");
            catalogo.agregar(archivo, lector);
        }
        return catalogo;
    }

    private Map<Integer, DatosJson.CombinacionGenerada> cargarGeneradas(Juego juego)
            throws ExcepcionCarga {
        Path archivo = raiz.resolve(CARPETA_COMBINACIONES)
                .resolve("combinaciones_" + juego.getSufijo() + ".json");
        DatosJson.ArchivoCombinaciones datos =
                lector.leer(archivo, DatosJson.ArchivoCombinaciones.class);
        if (datos.combinaciones() == null) {
            throw new ExcepcionCarga("Falta la lista de combinaciones en " + archivo);
        }

        Map<Integer, DatosJson.CombinacionGenerada> porId = new HashMap<>();
        for (DatosJson.CombinacionGenerada combinacion : datos.combinaciones()) {
            if (combinacion == null || combinacion.id() == null
                    || combinacion.cursos() == null) {
                throw new ExcepcionCarga("Hay una combinación incompleta en " + archivo);
            }
            for (DatosJson.CursoGenerado curso : combinacion.cursos()) {
                if (curso == null || curso.codigo() == null || curso.grupo() == null
                        || curso.creditos() == null || curso.carrera() == null
                        || curso.area() == null) {
                    throw new ExcepcionCarga("Hay un curso incompleto en la combinación "
                            + combinacion.id() + " de " + archivo);
                }
            }
            if (porId.put(combinacion.id(), combinacion) != null) {
                throw new ExcepcionCarga("El id " + combinacion.id()
                        + " está repetido en " + archivo);
            }
        }
        return porId;
    }

    /** Detecta evaluaciones que pertenecen a una ejecucion anterior. */
    private void verificarMismosCursos(DatosJson.Evaluacion evaluacion,
                                       DatosJson.CombinacionGenerada generada)
            throws ExcepcionCarga {
        List<String> evaluados = new ArrayList<>();
        for (List<JsonElement> par : evaluacion.pares()) {
            if (par == null || par.size() != 2
                    || !par.get(0).isJsonPrimitive() || !par.get(1).isJsonPrimitive()) {
                throw new ExcepcionCarga("La evaluación " + evaluacion.id()
                        + " tiene un par curso-grupo inválido");
            }
            evaluados.add(par.get(0).getAsString() + "-" + par.get(1).getAsString());
        }
        List<String> esperados = generada.cursos().stream()
                .map(curso -> curso.codigo() + "-" + curso.grupo())
                .toList();
        if (!evaluados.equals(esperados)) {
            throw new ExcepcionCarga("La evaluación " + evaluacion.id()
                    + " no coincide con su combinación. Ejecute de nuevo la etapa 3");
        }
    }

    private Combinacion convertir(DatosJson.Evaluacion evaluacion,
                                  DatosJson.CombinacionGenerada generada,
                                  CatalogoCursos catalogo) throws ExcepcionCarga {
        List<CursoMatriculado> cursos = new ArrayList<>();
        for (DatosJson.CursoGenerado curso : generada.cursos()) {
            CatalogoCursos.Entrada entrada =
                    catalogo.buscar(curso.carrera(), curso.codigo(), curso.grupo());
            cursos.add(new CursoMatriculado(curso.codigo(), entrada.nombre(),
                    curso.carrera(), curso.area(), curso.creditos(), curso.grupo(),
                    entrada.bloques()));
        }
        if (evaluacion.cumple()) {
            return new CombinacionValida(evaluacion.id(), cursos);
        }
        return new CombinacionRechazada(evaluacion.id(), cursos,
                convertirRazon(evaluacion));
    }

    private Razon convertirRazon(DatosJson.Evaluacion evaluacion) throws ExcepcionCarga {
        DatosJson.RazonRechazo razon = evaluacion.razon();
        if (razon == null || razon.regla() == null || razon.detalle() == null) {
            throw new ExcepcionCarga("La evaluación " + evaluacion.id()
                    + " fue rechazada pero no indica la razón completa");
        }
        List<String> detalle = razon.detalle();
        return switch (razon.regla()) {
            case "balance_carrera" -> {
                verificarDetalle(evaluacion.id(), detalle, 1);
                yield new RazonBalance(detalle.get(0));
            }
            case "limite_area" -> {
                verificarDetalle(evaluacion.id(), detalle, 1);
                yield new RazonLimiteArea(detalle.get(0));
            }
            case "incompatibilidad" -> {
                verificarDetalle(evaluacion.id(), detalle, 2);
                yield new RazonIncompatibilidad(detalle.get(0), detalle.get(1));
            }
            default -> throw new ExcepcionCarga("La evaluación " + evaluacion.id()
                    + " usa una regla desconocida: " + razon.regla());
        };
    }

    private void verificarDetalle(int id, List<String> detalle, int cantidad)
            throws ExcepcionCarga {
        if (detalle.size() != cantidad || detalle.stream().anyMatch(Objects::isNull)) {
            throw new ExcepcionCarga("La razón de la evaluación " + id
                    + " no tiene el detalle esperado");
        }
    }
}
