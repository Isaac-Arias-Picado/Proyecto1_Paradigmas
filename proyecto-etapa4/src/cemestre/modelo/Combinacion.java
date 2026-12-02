package cemestre.modelo;

import java.util.List;

/**
 * Combinacion de cursos ya evaluada por la etapa 3.
 * El identificador solo es unico dentro de su mismo juego de datos.
 */
public abstract class Combinacion {
    private final int id;
    private final List<CursoMatriculado> cursos;

    protected Combinacion(int id, List<CursoMatriculado> cursos) {
        this.id = id;
        this.cursos = List.copyOf(cursos);
    }

    public int getId() {
        return id;
    }

    /** Lista no modificable. */
    public List<CursoMatriculado> getCursos() {
        return cursos;
    }

    public int getCreditos() {
        return cursos.stream().mapToInt(CursoMatriculado::getCreditos).sum();
    }

    /** Bloques de todos los cursos, sin un orden particular. */
    public List<BloqueHorario> getBloques() {
        return cursos.stream()
                .flatMap(curso -> curso.getBloques().stream())
                .toList();
    }

    public abstract boolean esValida();

    public abstract String getDescripcionEstado();

    @Override
    public String toString() {
        return "Combinación " + id + " (" + getCreditos() + " créditos)";
    }
}
