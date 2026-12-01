package co.edu.universidaddistrital.practicaejercicioscliente.modelo;

/**
 *
 * @author flond
 */
import com.fasterxml.jackson.annotation.JsonProperty;

public class Realizacion {

    private Integer id;
    private String fecha;
    private Resultado resultado;
    @JsonProperty("tiempo_min")
    private Integer tiempoMin;
    private Integer dificultad;
    @JsonProperty("ejercicio_id")
    private int ejercicioId;
    @JsonProperty("sesion_id")
    private Integer sesionId;

    public Realizacion() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public Resultado getResultado() { return resultado; }
    public void setResultado(Resultado resultado) { this.resultado = resultado; }
    public Integer getTiempoMin() { return tiempoMin; }
    public void setTiempoMin(Integer tiempoMin) { this.tiempoMin = tiempoMin; }
    public Integer getDificultad() { return dificultad; }
    public void setDificultad(Integer dificultad) { this.dificultad = dificultad; }
    public int getEjercicioId() { return ejercicioId; }
    public void setEjercicioId(int ejercicioId) { this.ejercicioId = ejercicioId; }
    public Integer getSesionId() { return sesionId; }
    public void setSesionId(Integer sesionId) { this.sesionId = sesionId; }

    @Override
    public String toString() {
        return fecha + " - " + resultado;
    }
}
