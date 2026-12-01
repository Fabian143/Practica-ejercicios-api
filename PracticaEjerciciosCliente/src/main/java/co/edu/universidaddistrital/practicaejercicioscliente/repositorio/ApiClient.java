package co.edu.universidaddistrital.practicaejercicioscliente.repositorio;

/**
 *
 * @author flond
 */
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ApiClient {

    private static final String BASE_URL = "http://127.0.0.1:8000";

    private final HttpClient http = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .build();

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    /** Hace una petición GET y devuelve el cuerpo de la respuesta como texto.
     * @param ruta
     * @return
     * @throws co.edu.universidaddistrital.practicaejercicioscliente.repositorio.ApiException  */
    public String get(String ruta) throws ApiException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + ruta))
                .GET()
                .build();
        return enviar(request);
    }

    private String enviar(HttpRequest request) throws ApiException {
        try {
            HttpResponse<String> respuesta = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (respuesta.statusCode() >= 400) {
                throw new ApiException(respuesta.statusCode(), extraerMensaje(respuesta.body()));
            }
            return respuesta.body();
        } catch (IOException e) {
            throw new ApiException(0, "No se pudo conectar con la API. ¿Está encendido el servidor?");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(0, "La operación fue interrumpida.");
        }
    }

    /** FastAPI envía el error como texto ("detail": "...") o como lista de errores (422). */
    private String extraerMensaje(String cuerpo) {
        try {
            JsonNode detalle = mapper.readTree(cuerpo).get("detail");
            if (detalle == null) {
                return "Error desconocido de la API.";
            }
            if (detalle.isTextual()) {
                return detalle.asText();
            }
            return detalle.get(0).get("msg").asText();
        } catch (IOException | NullPointerException e) {
            return "Error desconocido de la API.";
        }
    }

    public ObjectMapper getMapper() {
        return mapper;
    }
}