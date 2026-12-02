package co.edu.universidaddistrital.practicaejercicioscliente.modelo;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Datos que se envían a la API al registrar el resultado de un ejercicio. */
public record RealizacionRegistro(Resultado resultado,
                                  @JsonProperty("tiempo_min") Integer tiempoMin,
                                  Integer dificultad) {
}
