package co.edu.universidaddistrital.practicaejercicioscliente.modelo;

/**
 *
 * @author flond
 */
import com.fasterxml.jackson.annotation.JsonProperty;

public class Sesion {

    private Integer id;
    @JsonProperty("nombre_sesion")
    private String nombreSesion;
    @JsonProperty("aumento_dificultad")
    private double aumentoDificultad;
    @JsonProperty("duracion_objetivo_min")
    private int duracionObjetivoMin;
    private TipoPreparacion preparacion;
    private boolean completada;
    private String inicio;

    public Sesion() {
    }

    public Integer getId() { return id; }
    
    public void setId(Integer id) { this.id = id; }
    
    public String getNombreSesion() { return nombreSesion; }
    
    public void setNombreSesion(String nombreSesion) { this.nombreSesion = nombreSesion; }
    
    public double getAumentoDificultad() { return aumentoDificultad; }
    
    public void setAumentoDificultad(double aumentoDificultad) { this.aumentoDificultad = aumentoDificultad; }
    
    public int getDuracionObjetivoMin() { return duracionObjetivoMin; }
    
    public void setDuracionObjetivoMin(int duracionObjetivoMin) { this.duracionObjetivoMin = duracionObjetivoMin; }
    
    public TipoPreparacion getPreparacion() { return preparacion; }
    
    public void setPreparacion(TipoPreparacion preparacion) { this.preparacion = preparacion; }
    
    public boolean isCompletada() { return completada; }
    
    public void setCompletada(boolean completada) { this.completada = completada; }
    
    public String getInicio() { return inicio; }
    
    public void setInicio(String inicio) { this.inicio = inicio; }

    @Override
    public String toString() {
        return nombreSesion;
    }
}
