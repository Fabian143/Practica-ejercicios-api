package co.edu.universidaddistrital.practicaejercicioscliente.controlador;

import co.edu.universidaddistrital.practicaejercicioscliente.modelo.Ejercicio;
import co.edu.universidaddistrital.practicaejercicioscliente.modelo.EstadoEjercicio;
import co.edu.universidaddistrital.practicaejercicioscliente.repositorio.ApiException;
import co.edu.universidaddistrital.practicaejercicioscliente.repositorio.EjercicioRepositorio;
import java.util.List;

/** Consultas que usan los endpoints adicionales de la API. */
public class ConsultasControlador {

    private final EjercicioRepositorio ejercicios;

    /** Constructor del controlador que hace distintas consultas de un crud apartir de una api
     * @param ejercicios*/
    public ConsultasControlador(EjercicioRepositorio ejercicios) {
        this.ejercicios = ejercicios;
    }

    public List<Ejercicio> ejerciciosDeSeccion(int seccionId) throws ApiException {
        return ejercicios.listarDeSeccion(seccionId);
    }

    public List<Ejercicio> ejerciciosPorEstado(EstadoEjercicio estado) throws ApiException {
        return ejercicios.listarPorEstado(estado);
    }
}
