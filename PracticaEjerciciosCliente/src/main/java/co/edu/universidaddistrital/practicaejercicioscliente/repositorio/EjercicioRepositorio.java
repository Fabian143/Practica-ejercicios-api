package co.edu.universidaddistrital.practicaejercicioscliente.repositorio;

import co.edu.universidaddistrital.practicaejercicioscliente.modelo.Ejercicio;
import co.edu.universidaddistrital.practicaejercicioscliente.modelo.EstadoEjercicio;
import co.edu.universidaddistrital.practicaejercicioscliente.modelo.Realizacion;
import co.edu.universidaddistrital.practicaejercicioscliente.modelo.RealizacionRegistro;
import co.edu.universidaddistrital.practicaejercicioscliente.modelo.Resultado;
import java.util.List;

public class EjercicioRepositorio extends RepositorioBase<Ejercicio> {

    public EjercicioRepositorio(ApiClient api) {
        super(api, Ejercicio.class, "/ejercicios");
    }

    /** Endpoint de relación: los ejercicios de una sección. */
    public List<Ejercicio> listarDeSeccion(int seccionId) throws ApiException {
        return Getapi().leerLista(Getapi().get("/secciones/" + seccionId + "/ejercicios"), tipo());
    }

    /** Endpoint de filtro: los ejercicios que tienen un estado. */
    public List<Ejercicio> listarPorEstado(EstadoEjercicio estado) throws ApiException {
        return Getapi().leerLista(Getapi().get("/ejercicios?estado=" + estado.name()), tipo());
    }

    /**
     * Registra el resultado de un ejercicio que está en curso.
     *
     * @param ejercicioId id del ejercicio
     * @param resultado BIEN o MAL
     * @param dificultad de 0 a 10, o null si no se indica
     * @return el registro creado en el historial
     */
    public Realizacion registrarRealizacion(int ejercicioId, Resultado resultado, Integer dificultad) throws ApiException {
        RealizacionRegistro datos = new RealizacionRegistro(resultado, null, dificultad);
        return Getapi().leer(
                Getapi().post("/ejercicios/" + ejercicioId + "/realizaciones", datos),
                Realizacion.class);
    }
}
