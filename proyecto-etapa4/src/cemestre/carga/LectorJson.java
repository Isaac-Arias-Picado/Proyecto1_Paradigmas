package cemestre.carga;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

/** Lee un archivo JSON en UTF-8 y lo convierte al tipo indicado. */
final class LectorJson {
    private final Gson gson = new Gson();

    <T> T leer(Path archivo, Type tipo) throws ExcepcionCarga {
        try {
            String texto = Files.readString(archivo, StandardCharsets.UTF_8);
            T datos = gson.fromJson(texto, tipo);
            if (datos == null) {
                throw new ExcepcionCarga("El archivo está vacío: " + archivo);
            }
            return datos;
        } catch (NoSuchFileException e) {
            throw new ExcepcionCarga("No se encontró el archivo: " + archivo, e);
        } catch (IOException e) {
            throw new ExcepcionCarga("No se pudo leer el archivo: " + archivo, e);
        } catch (JsonParseException e) {
            throw new ExcepcionCarga("El archivo no tiene el formato esperado: " + archivo, e);
        }
    }
}
