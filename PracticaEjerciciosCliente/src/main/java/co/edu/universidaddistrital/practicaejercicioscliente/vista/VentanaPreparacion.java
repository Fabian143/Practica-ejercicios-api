package co.edu.universidaddistrital.practicaejercicioscliente.vista;

import co.edu.universidaddistrital.practicaejercicioscliente.modelo.Ejercicio;
import co.edu.universidaddistrital.practicaejercicioscliente.modelo.Fuente;
import co.edu.universidaddistrital.practicaejercicioscliente.modelo.Resultado;
import co.edu.universidaddistrital.practicaejercicioscliente.modelo.Sesion;
import co.edu.universidaddistrital.practicaejercicioscliente.modelo.TipoPreparacion;
import co.edu.universidaddistrital.practicaejercicioscliente.repositorio.ApiClient;
import co.edu.universidaddistrital.practicaejercicioscliente.repositorio.ApiException;
import co.edu.universidaddistrital.practicaejercicioscliente.repositorio.EjercicioRepositorio;
import co.edu.universidaddistrital.practicaejercicioscliente.repositorio.FuenteRepositorio;
import co.edu.universidaddistrital.practicaejercicioscliente.repositorio.SesionRepositorio;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

/**
 * Ventana de práctica de parcial. Crea una sesión, sortea ejercicios con la
 * distribución normal (modo normal) y registra si cada uno salió bien o mal.
 * La diferencia entre SUAVE y REALISTA la aplica la API al finalizar la sesión.
 */
public class VentanaPreparacion extends JFrame {

    private final TipoPreparacion preparacion;
    private final FuenteRepositorio fuentesRepo;
    private final SesionRepositorio sesionesRepo;
    private final EjercicioRepositorio ejerciciosRepo;

    private final JTextField txtNombre = new JTextField("Parcial", 18);
    private final JTextField txtDuracion = new JTextField("60", 8);
    private final JTextField txtAumento = new JTextField("0.05", 8);
    private final JTextField txtCantidad = new JTextField("5", 8);

    private final DefaultListModel<Fuente> modeloFuentes = new DefaultListModel<>();
    private final JList<Fuente> listaFuentes = new JList<>(modeloFuentes);
    private final DefaultListModel<Ejercicio> modeloEjercicios = new DefaultListModel<>();
    private final JList<Ejercicio> listaEjercicios = new JList<>(modeloEjercicios);

    private final JButton btnIniciar = new JButton("Iniciar sesión y sortear");
    private final JButton btnSortearMas = new JButton("Sortear más");
    private final JButton btnBien = new JButton("Bien");
    private final JButton btnMal = new JButton("Mal");
    private final JButton btnActualizar = new JButton("Actualizar lista");
    private final JButton btnFinalizar = new JButton("Finalizar sesión");
    private final JLabel estado = new JLabel("Sin sesión activa");

    /** Id de la sesión activa; null mientras no se ha iniciado. */
    private Integer sesionId;

    public VentanaPreparacion(ApiClient api, TipoPreparacion preparacion) {
        super("Práctica de parcial: " + preparacion);
        this.preparacion = preparacion;
        this.fuentesRepo = new FuenteRepositorio(api);
        this.sesionesRepo = new SesionRepositorio(api);
        this.ejerciciosRepo = new EjercicioRepositorio(api);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        listaFuentes.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        add(crearPanelDatos(), BorderLayout.NORTH);
        add(crearPanelFuentes(), BorderLayout.WEST);
        add(crearPanelEjercicios(), BorderLayout.CENTER);
        add(crearPanelBotones(), BorderLayout.SOUTH);

        habilitarControles(false);
        cargarFuentes();
        setSize(860, 500);
        setLocationRelativeTo(null);
    }

    private JPanel crearPanelDatos() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("Nombre de la sesión:"));
        panel.add(txtNombre);
        panel.add(new JLabel("Duración objetivo (min):"));
        panel.add(txtDuracion);
        panel.add(new JLabel("Aumento de dificultad (0 a 1):"));
        panel.add(txtAumento);
        panel.add(new JLabel("Ejercicios a sortear:"));
        panel.add(txtCantidad);
        return panel;
    }

    private JPanel crearPanelFuentes() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 5));
        panel.add(new JLabel("Fuentes (Ctrl + clic para varias):"), BorderLayout.NORTH);
        panel.add(new JScrollPane(listaFuentes), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelEjercicios() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 10));
        panel.add(new JLabel("Ejercicios de la sesión (selecciona uno para registrar):"), BorderLayout.NORTH);
        panel.add(new JScrollPane(listaEjercicios), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelBotones() {
        btnIniciar.addActionListener(e -> iniciarSesion());
        btnSortearMas.addActionListener(e -> sortearMas());
        btnBien.addActionListener(e -> registrar(Resultado.BIEN));
        btnMal.addActionListener(e -> registrar(Resultado.MAL));
        btnActualizar.addActionListener(e -> recargarEjercicios());
        btnFinalizar.addActionListener(e -> finalizarSesion());

        JPanel botones = new JPanel();
        botones.add(btnIniciar);
        botones.add(btnSortearMas);
        botones.add(btnBien);
        botones.add(btnMal);
        botones.add(btnActualizar);
        botones.add(btnFinalizar);

        estado.setBorder(BorderFactory.createEmptyBorder(6, 10, 0, 10));
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(estado, BorderLayout.NORTH);
        panel.add(botones, BorderLayout.CENTER);
        return panel;
    }

    private void cargarFuentes() {
        try {
            modeloFuentes.clear();
            for (Fuente fuente : fuentesRepo.listar()) {
                modeloFuentes.addElement(fuente);
            }
        } catch (ApiException e) {
            Dialogos.mostrarError(this, e);
        }
    }

    private void iniciarSesion() {
        try {
            Sesion nueva = new Sesion();
            nueva.setNombreSesion(txtNombre.getText().trim());
            nueva.setDuracionObjetivoMin(enteroPositivo(txtDuracion, "La duración objetivo"));
            nueva.setAumentoDificultad(decimalEntre0Y1(txtAumento, "El aumento de dificultad"));
            nueva.setPreparacion(preparacion);

            Sesion creada = sesionesRepo.crear(nueva);
            sesionId = creada.getId();
            btnIniciar.setEnabled(false);
            habilitarControles(true);
            estado.setText("Sesión activa: " + creada.getNombreSesion() + " (" + preparacion + ")");
            sortearMas();
        } catch (IllegalArgumentException e) {
            Dialogos.mostrarAviso(this, e.getMessage());
        } catch (ApiException e) {
            Dialogos.mostrarError(this, e);
        }
    }

    private void sortearMas() {
        if (sesionId == null) {
            return;
        }
        List<Integer> fuenteIds = fuentesSeleccionadas();
        if (fuenteIds.isEmpty()) {
            Dialogos.mostrarAviso(this, "Selecciona al menos una fuente.");
            return;
        }
        try {
            int cantidad = enteroPositivo(txtCantidad, "La cantidad a sortear");
            sesionesRepo.sortearEjercicios(sesionId, cantidad, fuenteIds);
            recargarEjercicios();
        } catch (IllegalArgumentException e) {
            Dialogos.mostrarAviso(this, e.getMessage());
        } catch (ApiException e) {
            Dialogos.mostrarError(this, e);
        }
    }

    /** Vuelve a pedir a la API los ejercicios de la sesión y los muestra. */
    private void recargarEjercicios() {
        if (sesionId == null) {
            return;
        }
        try {
            modeloEjercicios.clear();
            for (Ejercicio ejercicio : sesionesRepo.listarEjerciciosDeSesion(sesionId)) {
                modeloEjercicios.addElement(ejercicio);
            }
        } catch (ApiException e) {
            Dialogos.mostrarError(this, e);
        }
    }

    private void registrar(Resultado resultado) {
        Ejercicio seleccionado = listaEjercicios.getSelectedValue();
        if (seleccionado == null) {
            Dialogos.mostrarAviso(this, "Selecciona un ejercicio de la lista.");
            return;
        }
        String texto = JOptionPane.showInputDialog(this, "Dificultad del ejercicio (0 a 10, opcional):");
        if (texto == null) {
            return;
        }
        try {
            Integer dificultad = null;
            if (!texto.isBlank()) {
                dificultad = Integer.valueOf(texto.trim());
                if (dificultad < 0 || dificultad > 10) {
                    Dialogos.mostrarAviso(this, "La dificultad debe estar entre 0 y 10.");
                    return;
                }
            }
            ejerciciosRepo.registrarRealizacion(seleccionado.getId(), resultado, dificultad);
            recargarEjercicios();
        } catch (NumberFormatException e) {
            Dialogos.mostrarAviso(this, "La dificultad debe ser un número entero entre 0 y 10.");
        } catch (ApiException e) {
            Dialogos.mostrarError(this, e);
        }
    }

    private void finalizarSesion() {
        if (sesionId == null) {
            return;
        }
        if (!Dialogos.confirmar(this, "¿Finalizar la sesión? Ya no se podrán sortear más ejercicios.")) {
            return;
        }
        try {
            sesionesRepo.finalizar(sesionId);
            btnSortearMas.setEnabled(false);
            btnFinalizar.setEnabled(false);
            if (preparacion == TipoPreparacion.SUAVE) {
                // En SUAVE, los ejercicios en curso quedan pendientes y todavía se pueden registrar.
                estado.setText("Sesión finalizada (SUAVE). Los ejercicios en curso quedan pendientes.");
            } else {
                // En REALISTA, los ejercicios sin resultado vuelven a DEFAULT.
                btnBien.setEnabled(false);
                btnMal.setEnabled(false);
                estado.setText("Sesión finalizada (REALISTA). Los ejercicios sin resultado volvieron a estar disponibles.");
            }
            recargarEjercicios();
        } catch (ApiException e) {
            Dialogos.mostrarError(this, e);
        }
    }

    private void habilitarControles(boolean activo) {
        btnSortearMas.setEnabled(activo);
        btnBien.setEnabled(activo);
        btnMal.setEnabled(activo);
        btnActualizar.setEnabled(activo);
        btnFinalizar.setEnabled(activo);
    }

    private List<Integer> fuentesSeleccionadas() {
        List<Integer> ids = new ArrayList<>();
        for (Fuente fuente : listaFuentes.getSelectedValuesList()) {
            ids.add(fuente.getId());
        }
        return ids;
    }

    private int enteroPositivo(JTextField campo, String nombre) {
        try {
            int valor = Integer.parseInt(campo.getText().trim());
            if (valor <= 0) {
                throw new IllegalArgumentException(nombre + " debe ser mayor que 0.");
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + " debe ser un número entero.");
        }
    }

    private double decimalEntre0Y1(JTextField campo, String nombre) {
        try {
            double valor = Double.parseDouble(campo.getText().trim());
            if (valor < 0 || valor > 1) {
                throw new IllegalArgumentException(nombre + " debe estar entre 0 y 1.");
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + " debe ser un número, por ejemplo 0.05.");
        }
    }
}
