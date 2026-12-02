package co.edu.universidaddistrital.practicaejercicioscliente.vista;

import co.edu.universidaddistrital.practicaejercicioscliente.repositorio.ApiException;
import java.awt.Component;
import java.awt.Dimension;
import java.util.List;
import java.util.function.Function;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;

/** Mensajes y tablas comunes para toda la interfaz. */
public final class Dialogos {

    private Dialogos() {
    }

    public static void mostrarError(Component padre, ApiException e) {
        JOptionPane.showMessageDialog(padre, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void mostrarAviso(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirmar(Component padre, String mensaje) {
        return JOptionPane.showConfirmDialog(padre, mensaje, "Confirmar", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    /** Muestra los datos en una tabla con todos los campos indicados. */
    public static <T> void mostrarTabla(Component padre, String titulo, List<T> datos,
                                        List<CampoFormulario<T>> campos, Function<T, Integer> idDe) {
        if (datos.isEmpty()) {
            mostrarAviso(padre, "No hay resultados para esta consulta.");
            return;
        }
        ModeloTabla<T> modelo = new ModeloTabla<>(campos, idDe);
        modelo.reemplazarDatos(datos);
        JScrollPane panel = new JScrollPane(new JTable(modelo));
        panel.setPreferredSize(new Dimension(760, 320));
        JOptionPane.showMessageDialog(padre, panel, titulo, JOptionPane.PLAIN_MESSAGE);
    }
}
