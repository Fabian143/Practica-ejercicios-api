package co.edu.universidaddistrital.practicaejercicioscliente.vista;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.swing.table.DefaultTableModel;

/**
 * Tabla de solo lectura: una fila por registro y una columna por cada campo,
 * para ver todos los datos sin abrir el formulario.
 *
 * @param <T> tipo del modelo
 */
public class ModeloTabla<T> extends DefaultTableModel {

    private final List<CampoFormulario<T>> campos;
    private final Function<T, Integer> idDe;
    private final List<T> datos = new ArrayList<>();

    public ModeloTabla(List<CampoFormulario<T>> campos, Function<T, Integer> idDe) {
        super(columnasDe(campos), 0);
        this.campos = campos;
        this.idDe = idDe;
    }

    private static <T> Object[] columnasDe(List<CampoFormulario<T>> campos) {
        List<String> nombres = new ArrayList<>();
        nombres.add("ID");
        for (CampoFormulario<T> campo : campos) {
            nombres.add(campo.etiqueta());
        }
        return nombres.toArray();
    }

    /** Reemplaza todas las filas con los datos recibidos. */
    public void reemplazarDatos(List<T> nuevos) {
        datos.clear();
        datos.addAll(nuevos);
        setRowCount(0);
        for (T dato : datos) {
            Object[] fila = new Object[campos.size() + 1];
            fila[0] = idDe.apply(dato);
            for (int i = 0; i < campos.size(); i++) {
                String valor = campos.get(i).leer().apply(dato);
                fila[i + 1] = valor == null ? "" : valor;
            }
            addRow(fila);
        }
    }

    /** Devuelve el dato que corresponde a una fila. */
    public T datoEn(int fila) {
        return datos.get(fila);
    }

    @Override
    public boolean isCellEditable(int fila, int columna) {
        return false;
    }
}
