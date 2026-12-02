package co.edu.universidaddistrital.practicaejercicioscliente.repositorio;
/**
 *
 * @author Fabian Yesid Londoño Penagos
 * FECHA: 1/12/2026
 */
import java.util.List;

/**
 * Implementa el CRUD una sola vez. Cada modelo solo indica su modelo y su ruta.
 *
 * @param <T> tipo del modelo
 */
public abstract class RepositorioBase<T> implements Repositorio<T, Integer> {

    private final ApiClient api;
    private final Class<T> tipo;
    private final String ruta;

    protected RepositorioBase(ApiClient api, Class<T> tipo, String ruta) {
        this.api = api;
        this.tipo = tipo;
        this.ruta = ruta;
    }

    @Override
    public List<T> listar() throws ApiException {
        return api.leerLista(api.get(ruta), tipo);
    }

    @Override
    public T obtener(Integer id) throws ApiException {
        return api.leer(api.get(ruta + "/" + id), tipo);
    }

    @Override
    public T crear(T entidad) throws ApiException {
        return api.leer(api.post(ruta, entidad), tipo);
    }

    @Override
    public T reemplazar(Integer id, T entidad) throws ApiException {
        return api.leer(api.put(ruta + "/" + id, entidad), tipo);
    }

    @Override
    public void eliminar(Integer id) throws ApiException {
        api.delete(ruta + "/" + id);
    }

    protected ApiClient Getapi() {
        return api;
    }

    protected Class<T> tipo() {
        return tipo;
    }
}
