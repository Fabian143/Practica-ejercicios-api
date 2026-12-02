package co.edu.universidaddistrital.practicaejercicioscliente.repositorio;
/**
 *
 * @author Fabian Yesid Londoño Penagos
 * FECHA: 1/12/2026
 */
import co.edu.universidaddistrital.practicaejercicioscliente.modelo.Seccion;

public class SeccionRepositorio extends RepositorioBase<Seccion> {

    public SeccionRepositorio(ApiClient api) {
        super(api, Seccion.class, "/secciones");
    }
}
