package co.edu.universidaddistrital.practicaejercicioscliente.vista;

import co.edu.universidaddistrital.practicaejercicioscliente.controlador.ConsultasControlador;
import co.edu.universidaddistrital.practicaejercicioscliente.controlador.CrudControlador;
import co.edu.universidaddistrital.practicaejercicioscliente.modelo.Ejercicio;
import co.edu.universidaddistrital.practicaejercicioscliente.modelo.EstadoEjercicio;
import co.edu.universidaddistrital.practicaejercicioscliente.modelo.Fuente;
import co.edu.universidaddistrital.practicaejercicioscliente.modelo.Seccion;
import co.edu.universidaddistrital.practicaejercicioscliente.modelo.Sesion;
import co.edu.universidaddistrital.practicaejercicioscliente.modelo.TipoPreparacion;
import co.edu.universidaddistrital.practicaejercicioscliente.repositorio.ApiClient;
import co.edu.universidaddistrital.practicaejercicioscliente.repositorio.ApiException;
import co.edu.universidaddistrital.practicaejercicioscliente.repositorio.EjercicioRepositorio;
import co.edu.universidaddistrital.practicaejercicioscliente.repositorio.FuenteRepositorio;
import co.edu.universidaddistrital.practicaejercicioscliente.repositorio.SeccionRepositorio;
import co.edu.universidaddistrital.practicaejercicioscliente.repositorio.SesionRepositorio;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;

/** Ventana principal: menú de datos (CRUD) y menú de consultas. */
public class VentanaPrincipal extends JFrame {

    private final ApiClient api;
    private final ConsultasControlador consultas;
 
    
    /** Metodo constructor que se encarga de crear la ventana inici
     * @param api*/
    public VentanaPrincipal(ApiClient api) {
        super("Práctica de ejercicios");//Se le asigna el titulo a la ventana principal
        this.api = api;
        this.consultas = new ConsultasControlador(new EjercicioRepositorio(api));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setJMenuBar(crearBarra());

        JLabel mensaje = new JLabel("Elige una opción del menú para comenzar.", SwingConstants.CENTER);
        mensaje.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));
        add(mensaje);
        pack();
        setLocationRelativeTo(null);
    }

    private JMenuBar crearBarra() {
        //barra de la ventana
        JMenuBar barra = new JMenuBar();
        //se crea una opción a presionar
        JMenu datos = new JMenu("Datos");
        //creación de menu despegable al presionar
        datos.add(itemMenu("Fuentes", this::abrirFuentes));
        datos.add(itemMenu("Secciones", this::abrirSecciones));
        datos.add(itemMenu("Sesiones", this::abrirSesiones));
        
        //segunda opción al presionar
        JMenu consultasMenu = new JMenu("Consultas");
        //opciónes dentro del despiegle2
        consultasMenu.add(itemMenu("Ejercicios de una sección", this::consultarPorSeccion));
        consultasMenu.add(itemMenu("Ejercicios por estado", this::consultarPorEstado));
        
        
        //Tercera opción al presionar
        JMenu preparacion = new JMenu("Preparación Parcial");
        preparacion.add(itemMenu("SUAVE",this::preparacionSUAVE));
        preparacion.add(itemMenu("REALISTA",this::preparacionREALISTA));
        //se añaden las barras despeglables al menu
        barra.add(datos);
        barra.add(consultasMenu);
        barra.add(preparacion);
        return barra;
    }

    private JMenuItem itemMenu(String texto, Runnable accion) {
        JMenuItem item = new JMenuItem(texto);
        item.addActionListener(e -> accion.run());
        return item;
    }

    private void abrirFuentes() {
        abrir(new CrudVentana<>("Fuentes",
                new CrudControlador<>(new FuenteRepositorio(api)),
                Fuente::new, Fuente::getId, camposFuente()));
    }

    private void abrirSecciones() {
        abrir(new CrudVentana<>("Secciones",
                new CrudControlador<>(new SeccionRepositorio(api)),
                Seccion::new, Seccion::getId, camposSeccion()));
    }

    private void abrirSesiones() {
        abrir(new CrudVentana<>("Sesiones",
                new CrudControlador<>(new SesionRepositorio(api)),
                Sesion::new, Sesion::getId, camposSesion()));
    }

    private void abrir(CrudVentana<?> ventana) {
        ventana.setVisible(true);
        ventana.cargar();
    }

    private void consultarPorSeccion() {
        String texto = JOptionPane.showInputDialog(this, "ID de la sección:");
        if (texto == null) {
            return;
        }
        try {
            int id = Integer.parseInt(texto.trim());
            List<Ejercicio> ejercicios = consultas.ejerciciosDeSeccion(id);
            Dialogos.mostrarTabla(this, "Ejercicios de la sección " + id, ejercicios, camposEjercicio(), Ejercicio::getId);
        } catch (NumberFormatException e) {
            Dialogos.mostrarAviso(this, "El ID debe ser un número entero.");
        } catch (ApiException e) {
            Dialogos.mostrarError(this, e);
        }
    }

    private void consultarPorEstado() {
        Object elegido = JOptionPane.showInputDialog(this, "Elige el estado:", "Consulta por estado",
                JOptionPane.QUESTION_MESSAGE, null, EstadoEjercicio.values(), EstadoEjercicio.DEFAULT);
        if (elegido == null) {
            return;
        }
        try {
            List<Ejercicio> ejercicios = consultas.ejerciciosPorEstado((EstadoEjercicio) elegido);
            Dialogos.mostrarTabla(this, "Ejercicios " + elegido, ejercicios, camposEjercicio(), Ejercicio::getId);
        } catch (ApiException e) {
            Dialogos.mostrarError(this, e);
        }
    }

    private List<CampoFormulario<Ejercicio>> camposEjercicio() {
        return List.of(
                CampoFormulario.<Ejercicio>soloLectura("Número", e -> String.valueOf(e.getNumeroEjercicio())),
                CampoFormulario.<Ejercicio>soloLectura("Estado", e -> e.getEstado() == null ? "" : e.getEstado().name()),
                CampoFormulario.<Ejercicio>soloLectura("Dificultad", e -> e.getDificultad() == null ? "" : String.valueOf(e.getDificultad())),
                CampoFormulario.<Ejercicio>soloLectura("Enunciado", Ejercicio::getEnunciado),
                CampoFormulario.<Ejercicio>soloLectura("Sección", e -> String.valueOf(e.getSeccionId())));
    }

    private List<CampoFormulario<Fuente>> camposFuente() {
        return List.of(
                new CampoFormulario<>("Título", Fuente::getTitulo, Fuente::setTitulo),
                new CampoFormulario<>("Autor", Fuente::getAutor, Fuente::setAutor),
                new CampoFormulario<>("Área", Fuente::getArea, Fuente::setArea),
                new CampoFormulario<>("Peso (mayor que 0)",
                        f -> String.valueOf(f.getPesoProbabilidad()),
                        (f, v) -> f.setPesoProbabilidad(Double.parseDouble(v))));
    }

    private List<CampoFormulario<Seccion>> camposSeccion() {
        return List.of(
                new CampoFormulario<>("Nombre", Seccion::getNombre, Seccion::setNombre),
                new CampoFormulario<>("Descripción", Seccion::getDescripcion, Seccion::setDescripcion),
                new CampoFormulario<>("Cantidad de ejercicios",
                        s -> String.valueOf(s.getCantidadEjercicios()),
                        (s, v) -> s.setCantidadEjercicios(Integer.parseInt(v))),
                new CampoFormulario<>("Peso (mayor que 0)",
                        s -> String.valueOf(s.getPesoProbabilidad()),
                        (s, v) -> s.setPesoProbabilidad(Double.parseDouble(v))),
                new CampoFormulario<>("ID de la fuente",
                        s -> String.valueOf(s.getFuenteId()),
                        (s, v) -> s.setFuenteId(Integer.parseInt(v))));
    }

    private List<CampoFormulario<Sesion>> camposSesion() {
        return List.of(
                new CampoFormulario<>("Nombre", Sesion::getNombreSesion, Sesion::setNombreSesion),
                new CampoFormulario<>("Aumento de dificultad (0 a 1)",
                        s -> String.valueOf(s.getAumentoDificultad()),
                        (s, v) -> s.setAumentoDificultad(Double.parseDouble(v))),
                new CampoFormulario<>("Duración objetivo (min)",
                        s -> String.valueOf(s.getDuracionObjetivoMin()),
                        (s, v) -> s.setDuracionObjetivoMin(Integer.parseInt(v))),
                new CampoFormulario<>("Preparación (SUAVE o REALISTA)",
                        s -> s.getPreparacion() == null ? "" : s.getPreparacion().name(),
                        (s, v) -> s.setPreparacion(TipoPreparacion.valueOf(v.toUpperCase()))));
    }

    private void preparacionSUAVE() {
        new VentanaPreparacion(api, TipoPreparacion.SUAVE).setVisible(true);
    }

    private void preparacionREALISTA() {
        new VentanaPreparacion(api, TipoPreparacion.REALISTA).setVisible(true);
    }
}
