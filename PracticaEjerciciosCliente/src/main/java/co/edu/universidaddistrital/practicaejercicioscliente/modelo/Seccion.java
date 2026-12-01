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

public class Seccion {

    private Integer id;
    private String nombre;
    private String descripcion;
    @JsonProperty("cantidad_ejercicios")
    private int cantidadEjercicios;
    @JsonProperty("peso_probabilidad")
    private double pesoProbabilidad;
    @JsonProperty("fuente_id")
    private int fuenteId;

    public Seccion() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public int getCantidadEjercicios() { return cantidadEjercicios; }
    public void setCantidadEjercicios(int cantidadEjercicios) { this.cantidadEjercicios = cantidadEjercicios; }
    public double getPesoProbabilidad() { return pesoProbabilidad; }
    public void setPesoProbabilidad(double pesoProbabilidad) { this.pesoProbabilidad = pesoProbabilidad; }
    public int getFuenteId() { return fuenteId; }
    public void setFuenteId(int fuenteId) { this.fuenteId = fuenteId; }

    @Override
    public String toString() {
        return nombre + " - " + descripcion;
    }
}
