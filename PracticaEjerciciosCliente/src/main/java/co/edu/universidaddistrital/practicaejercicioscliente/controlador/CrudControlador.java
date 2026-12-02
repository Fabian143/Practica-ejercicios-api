package co.edu.universidaddistrital.practicaejercicioscliente.controlador;

import co.edu.universidaddistrital.practicaejercicioscliente.repositorio.ApiException;
import co.edu.universidaddistrital.practicaejercicioscliente.repositorio.Repositorio;
import java.util.List;

/**
 * Controlador genérico: la vista lo usa para listar, guardar y eliminar cualquier modelo.
 *
 * @param <T> tipo del modelo
 */
public class CrudControlador<T> {

    private final Repositorio<T, Integer> repositorio;

    public CrudControlador(Repositorio<T, Integer> repositorio) {
        this.repositorio = repositorio;
    }

    /**Metodo para listar los modelos dentro de un repositorio
     * @return
     * @throws co.edu.universidaddistrital.practicaejercicioscliente.repositorio.ApiException  */
    public List<T> listar() throws ApiException {
        return repositorio.listar();
    }

    /** Si el id es nulo se crea un registro nuevo; si no, se reemplaza el existente.
     * @param entidad
     * @param id
     * @return 
     * @throws co.edu.universidaddistrital.practicaejercicioscliente.repositorio.ApiException */
    public T guardar(T entidad, Integer id) throws ApiException {
        if (id == null) {
            return repositorio.crear(entidad);
        }
        return repositorio.reemplazar(id, entidad);
    }

    public void eliminar(Integer id) throws ApiException {
        repositorio.eliminar(id);
    }
}
