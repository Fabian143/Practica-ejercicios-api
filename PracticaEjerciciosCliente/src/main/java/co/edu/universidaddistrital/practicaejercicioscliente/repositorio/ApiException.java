package co.edu.universidaddistrital.practicaejercicioscliente.repositorio;

/**
 *
 * @author Fabian Yesid Londoño Penagos
 * FECHA: 1/12/2026
 */
public class ApiException extends Exception {

    private final int codigo;

    public ApiException(int codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public int getCodigo() {
        return codigo;
    }
}
