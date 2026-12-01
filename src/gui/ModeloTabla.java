package gui;

import javax.swing.table.DefaultTableModel;

/** Modelo de tabla de solo lectura (hereda de DefaultTableModel y sobrescribe isCellEditable). */
public class ModeloTabla extends DefaultTableModel {
    public ModeloTabla(String[] columnas) {
        super(columnas, 0);
    }

    @Override
    public boolean isCellEditable(int fila, int columna) { return false; }
}
