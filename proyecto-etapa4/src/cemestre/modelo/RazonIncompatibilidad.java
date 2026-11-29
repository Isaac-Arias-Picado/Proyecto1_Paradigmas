package cemestre.modelo;

import java.util.Objects;

/** La combinacion incluye dos cursos declarados incompatibles. */
public final class RazonIncompatibilidad implements Razon {
    private final String primerCodigo;
    private final String segundoCodigo;

    public RazonIncompatibilidad(String primerCodigo, String segundoCodigo) {
        this.primerCodigo = Objects.requireNonNull(primerCodigo, "primerCodigo");
        this.segundoCodigo = Objects.requireNonNull(segundoCodigo, "segundoCodigo");
    }

    public String getPrimerCodigo() {
        return primerCodigo;
    }

    public String getSegundoCodigo() {
        return segundoCodigo;
    }

    @Override
    public String descripcion() {
        return primerCodigo + " y " + segundoCodigo + " son incompatibles";
    }
}
