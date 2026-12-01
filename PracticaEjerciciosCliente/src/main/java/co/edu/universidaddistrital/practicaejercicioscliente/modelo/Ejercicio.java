/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package co.edu.universidaddistrital.practicaejercicioscliente.modelo;

/**
 *
 * @author flond
 */
import com.fasterxml.jackson.annotation.JsonProperty;

public class Ejercicio {

    private Integer id;
    @JsonProperty("numero_ejercicio")
    private int numeroEjercicio;
    private EstadoEjercicio estado;
    private Integer dificultad;
    private String enunciado;
    @JsonProperty("seccion_id")
    private int seccionId;
    @JsonProperty("sesion_id")
    private Integer sesionId;

    public Ejercicio() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public int getNumeroEjercicio() { return numeroEjercicio; }
    public void setNumeroEjercicio(int numeroEjercicio) { this.numeroEjercicio = numeroEjercicio; }
    public EstadoEjercicio getEstado() { return estado; }
    public void setEstado(EstadoEjercicio estado) { this.estado = estado; }
    public Integer getDificultad() { return dificultad; }
    public void setDificultad(Integer dificultad) { this.dificultad = dificultad; }
    public String getEnunciado() { return enunciado; }
    public void setEnunciado(String enunciado) { this.enunciado = enunciado; }
    public int getSeccionId() { return seccionId; }
    public void setSeccionId(int seccionId) { this.seccionId = seccionId; }
    public Integer getSesionId() { return sesionId; }
    public void setSesionId(Integer sesionId) { this.sesionId = sesionId; }

    @Override
    public String toString() {
        return "Ejercicio " + numeroEjercicio + " (" + estado + ")";
    }
}