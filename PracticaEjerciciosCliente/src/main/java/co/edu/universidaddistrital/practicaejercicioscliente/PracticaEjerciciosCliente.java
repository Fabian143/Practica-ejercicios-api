package co.edu.universidaddistrital.practicaejercicioscliente;
/**
 *
 * @author flond
 */
import co.edu.universidaddistrital.practicaejercicioscliente.modelo.Fuente;
import co.edu.universidaddistrital.practicaejercicioscliente.repositorio.ApiClient;
import co.edu.universidaddistrital.practicaejercicioscliente.repositorio.ApiException;
import co.edu.universidaddistrital.practicaejercicioscliente.vista.VentanaFuente;
import com.fasterxml.jackson.core.type.TypeReference;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class PracticaEjerciciosCliente {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                ApiClient api = new ApiClient();
                String json = api.get("/fuentes");
                List<Fuente> fuentes = api.getMapper().readValue(json, new TypeReference<List<Fuente>>() {});
                if (fuentes.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "No hay fuentes registradas.");
                    return;
                }
                new VentanaFuente(fuentes.get(0)).setVisible(true);
            } catch (ApiException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Error (" + e.getCodigo() + ")", JOptionPane.ERROR_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "No se pudo leer la respuesta: " + e.getMessage());
            }
        });
    }
}
