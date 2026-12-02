package co.edu.universidaddistrital.practicaejercicioscliente.repositorio;
/**
 *
 * @author Fabian Yesid Londoño Penagos
 * FECHA: 1/12/2026
 */
import java.util.List;

/**
 * Operaciones CRUD que cada modelo necesita para hablar con la API.
 *
 * @param <T> tipo del modelo
 * @param <ID> tipo del identificador
 */
public interface Repositorio<T, ID> {

    List<T> listar() throws ApiException;

    T obtener(ID id) throws ApiException;

    T crear(T entidad) throws ApiException;

    T reemplazar(ID id, T entidad) throws ApiException;

    void eliminar(ID id) throws ApiException;
}
