package co.edu.universidaddistrital.practicaejercicioscliente.repositorio;

import co.edu.universidaddistrital.practicaejercicioscliente.modelo.Ejercicio;
import co.edu.universidaddistrital.practicaejercicioscliente.modelo.Sesion;
import java.util.List;

/**
 * Operaciones de sesiones: además del CRUD, sortear ejercicios,
 * listar los de la sesión y finalizarla.
 */
public class SesionRepositorio extends RepositorioBase<Sesion> {

    public SesionRepositorio(ApiClient api) {
        super(api, Sesion.class, "/sesiones");
    }

    /**
     * Sortea ejercicios de las fuentes indicadas usando la distribución normal (modo normal).
     *
     * @param sesionId id de la sesión activa
     * @param cantidad cuántos ejercicios sortear
     * @param fuenteIds fuentes de las que se puede sortear
     * @return los ejercicios sorteados
     * @throws ApiException si la API rechaza el sorteo
     */
    public List<Ejercicio> sortearEjercicios(int sesionId, int cantidad, List<Integer> fuenteIds) throws ApiException {
        StringBuilder ruta = new StringBuilder("/sesiones/")
                .append(sesionId)
                .append("/sortear?cantidad=")
                .append(cantidad);
        for (Integer fuenteId : fuenteIds) {
            ruta.append("&fuente_ids=").append(fuenteId);
        }
        ruta.append("&modo=normal");
        return Getapi().leerLista(Getapi().post(ruta.toString()), Ejercicio.class);
    }

    /** Ejercicios que pertenecen a la sesión (en curso o pendientes). */
    public List<Ejercicio> listarEjerciciosDeSesion(int sesionId) throws ApiException {
        return Getapi().leerLista(Getapi().get("/sesiones/" + sesionId + "/ejercicios"), Ejercicio.class);
    }

    /** Finaliza la sesión. SUAVE deja pendientes los ejercicios en curso; REALISTA los devuelve a DEFAULT. */
    public Sesion finalizar(int sesionId) throws ApiException {
        return Getapi().leer(Getapi().post("/sesiones/" + sesionId + "/finalizar"), Sesion.class);
    }
}
