package co.edu.universidaddistrital.practicaejercicioscliente.vista;

import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Describe un campo: cómo se muestra, cómo se lee del modelo y cómo se escribe en el modelo.
 *
 * @param <T> tipo del modelo
 */
public record CampoFormulario<T>(String etiqueta, Function<T, String> leer, BiConsumer<T, String> escribir) {

    /** Campo de solo lectura: aparece en tablas, pero no se edita en formularios. */
    public static <T> CampoFormulario<T> soloLectura(String etiqueta, Function<T, String> leer) {
        return new CampoFormulario<>(etiqueta, leer, (t, v) -> { });
    }
}
