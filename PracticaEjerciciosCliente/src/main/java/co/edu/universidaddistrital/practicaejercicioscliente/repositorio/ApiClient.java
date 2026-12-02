package co.edu.universidaddistrital.practicaejercicioscliente.repositorio;
/**
 *
 * @author Fabian Yesid Londoño Penagos
 * FECHA: 1/12/2026
 * 
 */
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

/**
 * Envía peticiones HTTP a la API de FastAPI y convierte las respuestas en objetos Java.
 */
public class ApiClient {

    private static final String BASE_URL = "http://127.0.0.1:8000";
    private static final String MENSAJE_FORMATO = "La respuesta de la API no tiene el formato esperado.";

    private final HttpClient http = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .build();

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .setDefaultPropertyInclusion(JsonInclude.Include.NON_NULL)
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

    /** Petición GET: devuelve el cuerpo de la respuesta como texto JSON.
     * @param ruta
     * @return 
     * @throws co.edu.universidaddistrital.practicaejercicioscliente.repositorio.ApiException */
    public String get(String ruta) throws ApiException {
        return enviar(HttpRequest.newBuilder().uri(uri(ruta)).GET().build());
    }

    /** Petición POST: envía el objeto como JSON y devuelve la respuesta.
     * @param ruta
     * @param cuerpo
     * @return 
     * @throws co.edu.universidaddistrital.practicaejercicioscliente.repositorio.ApiException */
    public String post(String ruta, Object cuerpo) throws ApiException {
        return enviar(conCuerpo("POST", ruta, cuerpo));
    }
    
    /**Petición POST Sin cuerpo: 
     * @param ruta
     * @return o
     * @throws co.edu.universidaddistrital.practicaejercicioscliente.repositorio.ApiException*/
    public String post(String ruta) throws ApiException {
    return enviar(
        HttpRequest.newBuilder()
            .uri(uri(ruta))
            .POST(HttpRequest.BodyPublishers.noBody())
            .build()
    );
}
    /** Petición PUT: reemplaza el recurso completo.
     * @param ruta
     * @param cuerpo
     * @return 
     * @throws co.edu.universidaddistrital.practicaejercicioscliente.repositorio.ApiException */
    public String put(String ruta, Object cuerpo) throws ApiException {
        return enviar(conCuerpo("PUT", ruta, cuerpo));
    }

    /** Petición DELETE: elimina el recurso.
     * @param ruta
     * @throws co.edu.universidaddistrital.practicaejercicioscliente.repositorio.ApiException */
    public void delete(String ruta) throws ApiException {
        enviar(HttpRequest.newBuilder().uri(uri(ruta)).DELETE().build());
    }

    /** Convierte un JSON con un solo objeto en un objeto Java.
     * @param <T>
     * @param json
     * @param tipo
     * @return 
     * @throws co.edu.universidaddistrital.practicaejercicioscliente.repositorio.ApiException */
    public <T> T leer(String json, Class<T> tipo) throws ApiException {
        try {
            return mapper.readValue(json, tipo);
        } catch (IOException e) {
            throw new ApiException(0, MENSAJE_FORMATO);
        }
    }

    /** Convierte un JSON con una lista en una lista de objetos Java.
     * @param <T>
     * @param json
     * @param tipo
     * @return 
     * @throws co.edu.universidaddistrital.practicaejercicioscliente.repositorio.ApiException */
    public <T> List<T> leerLista(String json, Class<T> tipo) throws ApiException {
        try {
            return mapper.readValue(json, mapper.getTypeFactory().constructCollectionType(List.class, tipo));
        } catch (IOException e) {
            throw new ApiException(0, MENSAJE_FORMATO);
        }
    }

    private HttpRequest conCuerpo(String metodo, String ruta, Object cuerpo) throws ApiException {
        try {
            String json = mapper.writeValueAsString(cuerpo);
            return HttpRequest.newBuilder()
                    .uri(uri(ruta))
                    .header("Content-Type", "application/json")
                    .method(metodo, HttpRequest.BodyPublishers.ofString(json))
                    .build();
        } catch (JsonProcessingException e) {
            throw new ApiException(0, "No se pudo preparar la información para enviar.");
        }
    }

    private URI uri(String ruta) {
        return URI.create(BASE_URL + ruta);
    }

    //creo que este metodo es clave y es el que permite hacer solicitudes a la api y el resto son pedidos especificos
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
            JsonNode ubicacion = detalle.get(0).get("loc");
            String campo = ubicacion.get(ubicacion.size() - 1).asText();
            return "Revisa el dato '" + campo + "'.";
        } catch (IOException | RuntimeException e) {
            return "Error desconocido de la API.";
        }
    }
}
