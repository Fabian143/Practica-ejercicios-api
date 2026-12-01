package co.edu.universidaddistrital.practicaejercicioscliente.modelo;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 *
 * @author flond
 */
public class Fuente {

    private Integer id;
    private String titulo;
    private String autor;
    private String area;
    @JsonProperty("peso_probabilidad")
    private double pesoProbabilidad;

    public Fuente() {
    }

    public Fuente(String titulo, String autor, String area, double pesoProbabilidad) {
        this.titulo = titulo;
        this.autor = autor;
        this.area = area;
        this.pesoProbabilidad = pesoProbabilidad;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public double getPesoProbabilidad() {
        return pesoProbabilidad;
    }

    public void setPesoProbabilidad(double pesoProbabilidad) {
        this.pesoProbabilidad = pesoProbabilidad;
    }

    @Override
    public String toString() {
        return titulo + " (" + autor + ")";
    }
}