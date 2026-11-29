package cemestre.modelo;

import java.util.Objects;

/** Una carrera aporta mas creditos de los que permite la politica. */
public final class RazonBalance implements Razon {
    private final String carrera;

    public RazonBalance(String carrera) {
        this.carrera = Objects.requireNonNull(carrera, "carrera");
    }

    public String getCarrera() {
        return carrera;
    }

    @Override
    public String descripcion() {
        return "Exceso de créditos de " + carrera;
    }
}
