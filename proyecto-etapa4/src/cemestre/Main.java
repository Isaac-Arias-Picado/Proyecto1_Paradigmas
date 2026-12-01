package cemestre;

import cemestre.carga.AdaptadorArchivosEtapas;
import cemestre.carga.FuenteCombinaciones;
import cemestre.gui.VentanaPrincipal;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                Path raiz = buscarRaizRepositorio();
                FuenteCombinaciones fuente = new AdaptadorArchivosEtapas(raiz);
                VentanaPrincipal ventana = new VentanaPrincipal(fuente);
                ventana.setVisible(true);
            }
        });
    }

    private static Path buscarRaizRepositorio() {
        Path actual = Path.of(".").toAbsolutePath().normalize();
        if (Files.exists(actual.resolve("proyecto-etapa3"))) {
            return actual;
        }
        Path padre = actual.getParent();
        if (padre != null && Files.exists(padre.resolve("proyecto-etapa3"))) {
            return padre;
        }
        return actual;
    }
}