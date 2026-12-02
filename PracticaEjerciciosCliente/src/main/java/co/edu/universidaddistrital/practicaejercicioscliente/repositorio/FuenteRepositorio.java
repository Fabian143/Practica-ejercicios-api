package co.edu.universidaddistrital.practicaejercicioscliente.repositorio;
/**
 *
 * @author Fabian Yesid Londoño Penagos
 * FECHA: 1/12/2026
 */
import co.edu.universidaddistrital.practicaejercicioscliente.modelo.Fuente;

public class FuenteRepositorio extends RepositorioBase<Fuente> {

    public FuenteRepositorio(ApiClient api) {
        super(api, Fuente.class, "/fuentes");
    }
}
