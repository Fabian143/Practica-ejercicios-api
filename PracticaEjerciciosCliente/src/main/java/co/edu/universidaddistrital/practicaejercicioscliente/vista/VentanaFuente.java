package co.edu.universidaddistrital.practicaejercicioscliente.vista;



/**
 *
 * @author flond
 */
import co.edu.universidaddistrital.practicaejercicioscliente.modelo.Fuente;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class VentanaFuente extends JFrame {

    public VentanaFuente(Fuente fuente) {
        setTitle("Fuente");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(5, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        agregarFila(panel, "ID:", String.valueOf(fuente.getId()));
        agregarFila(panel, "Título:", fuente.getTitulo());
        agregarFila(panel, "Autor:", fuente.getAutor());
        agregarFila(panel, "Área:", fuente.getArea());
        agregarFila(panel, "Peso:", String.valueOf(fuente.getPesoProbabilidad()));

        add(panel);
        pack();
        setLocationRelativeTo(null);
    }

    private void agregarFila(JPanel panel, String etiqueta, String valor) {
        panel.add(new JLabel(etiqueta));
        panel.add(new JLabel(valor));
    }
}
