package co.edu.universidaddistrital.practicaejercicioscliente.vista;

import co.edu.universidaddistrital.practicaejercicioscliente.controlador.CrudControlador;
import co.edu.universidaddistrital.practicaejercicioscliente.repositorio.ApiException;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

/**
 * Ventana genérica de CRUD. Muestra todos los campos en una tabla, así que
 * los cambios se ven al instante sin volver a abrir el formulario.
 *
 * @param <T> tipo del modelo
 */
public class CrudVentana<T> extends JFrame {

    private final String nombre;
    private final CrudControlador<T> controlador;
    private final Supplier<T> nuevo;
    private final Function<T, Integer> idDe;
    private final List<CampoFormulario<T>> campos;
    private final ModeloTabla<T> modelo;
    private final JTable tabla;

    public CrudVentana(String nombre, CrudControlador<T> controlador, Supplier<T> nuevo,
                       Function<T, Integer> idDe, List<CampoFormulario<T>> campos) {
        super(nombre);
        this.nombre = nombre;
        this.controlador = controlador;
        this.nuevo = nuevo;
        this.idDe = idDe;
        this.campos = campos;

        this.modelo = new ModeloTabla<>(campos, idDe);
        this.tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(crearBotones(), BorderLayout.SOUTH);
        setSize(900, 400);
        setLocationRelativeTo(null);
    }

    /** Vuelve a pedir la lista a la API y la muestra en la tabla. */
    public void cargar() {
        try {
            modelo.reemplazarDatos(controlador.listar());
        } catch (ApiException e) {
            Dialogos.mostrarError(this, e);
        }
    }

    private JPanel crearBotones() {
        JPanel panel = new JPanel();
        JButton actualizar = new JButton("Actualizar");
        JButton crear = new JButton("Nuevo");
        JButton editar = new JButton("Editar");
        JButton eliminar = new JButton("Eliminar");
        actualizar.addActionListener(e -> cargar());
        crear.addActionListener(e -> abrirFormulario(null, null));
        editar.addActionListener(e -> editarSeleccionado());
        eliminar.addActionListener(e -> eliminarSeleccionado());
        panel.add(actualizar);
        panel.add(crear);
        panel.add(editar);
        panel.add(eliminar);
        return panel;
    }

    private void editarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            Dialogos.mostrarAviso(this, "Selecciona un registro para editarlo.");
            return;
        }
        T seleccionado = modelo.datoEn(fila);
        abrirFormulario(seleccionado, idDe.apply(seleccionado));
    }

    private void eliminarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            Dialogos.mostrarAviso(this, "Selecciona un registro para eliminarlo.");
            return;
        }
        if (!Dialogos.confirmar(this, "¿Eliminar el registro seleccionado?")) {
            return;
        }
        try {
            controlador.eliminar(idDe.apply(modelo.datoEn(fila)));
            cargar();
        } catch (ApiException e) {
            Dialogos.mostrarError(this, e);
        }
    }

    /** Formulario para crear (objeto nulo) o editar (objeto existente). */
    private void abrirFormulario(T objeto, Integer id) {
        JDialog dialogo = new JDialog(this, nombre, true);

        JPanel formulario = new JPanel(new GridLayout(campos.size(), 2, 8, 8));
        formulario.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        List<JTextField> entradas = new ArrayList<>();
        for (CampoFormulario<T> campo : campos) {
            String valor = objeto == null ? "" : campo.leer().apply(objeto);
            JTextField entrada = new JTextField(valor == null ? "" : valor, 20);
            entradas.add(entrada);
            formulario.add(new JLabel(campo.etiqueta()));
            formulario.add(entrada);
        }

        JButton guardar = new JButton("Guardar");
        JButton cancelar = new JButton("Cancelar");
        cancelar.addActionListener(e -> dialogo.dispose());
        guardar.addActionListener(e -> {
            T destino = objeto != null ? objeto : nuevo.get();
            try {
                for (int i = 0; i < campos.size(); i++) {
                    campos.get(i).escribir().accept(destino, entradas.get(i).getText().trim());
                }
                controlador.guardar(destino, id);
                dialogo.dispose();
                cargar();
            } catch (IllegalArgumentException ex) {
                Dialogos.mostrarAviso(dialogo, "Revisa que los números y las opciones estén bien escritos.");
            } catch (ApiException ex) {
                Dialogos.mostrarError(dialogo, ex);
            }
        });

        JPanel botones = new JPanel();
        botones.add(guardar);
        botones.add(cancelar);

        dialogo.add(formulario, BorderLayout.CENTER);
        dialogo.add(botones, BorderLayout.SOUTH);
        dialogo.pack();
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }
}
