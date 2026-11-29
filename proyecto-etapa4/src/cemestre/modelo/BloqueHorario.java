package cemestre.modelo;

import java.time.LocalTime;
import java.util.Objects;

/** Franja de un grupo en un dia de la semana. */
public final class BloqueHorario {
    private final Dia dia;
    private final LocalTime inicio;
    private final LocalTime fin;

    public BloqueHorario(Dia dia, LocalTime inicio, LocalTime fin) {
        this.dia = Objects.requireNonNull(dia, "dia");
        this.inicio = Objects.requireNonNull(inicio, "inicio");
        this.fin = Objects.requireNonNull(fin, "fin");
        if (!fin.isAfter(inicio)) {
            throw new IllegalArgumentException(
                    "La hora final " + fin + " no es posterior a la inicial " + inicio);
        }
    }

    public Dia getDia() {
        return dia;
    }

    public LocalTime getInicio() {
        return inicio;
    }

    public LocalTime getFin() {
        return fin;
    }

    @Override
    public String toString() {
        return dia.getNombre() + " " + inicio + " - " + fin;
    }
}
