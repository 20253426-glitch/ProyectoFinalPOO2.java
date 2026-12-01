package gui;

import gestion.Sistema;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

/**
 * Ventana base de mantenimiento: formulario + tabla + botones Registrar, Actualizar, Eliminar y Limpiar.
 * Implementa dos interfaces: ActionListener (botones) y ListSelectionListener (fila de la tabla).
 */
public abstract class frmCrud extends JInternalFrame implements ActionListener, ListSelectionListener {
    protected final Sistema sis;
    protected final DefaultTableModel modelo;
    protected final JTable tabla;
    protected final FormPanel form = new FormPanel();
    protected final JPanel panelIzq = new JPanel(new BorderLayout());
    private final JButton btnReg = new JButton("Registrar", new ImageIcon(getClass().getResource("/imagenes/archivo.png")));
    private final JButton btnAct = new JButton("Actualizar", new ImageIcon(getClass().getResource("/imagenes/update_rotation.png")));
    private final JButton btnEli = new JButton("Eliminar", new ImageIcon(getClass().getResource("/imagenes/delete_remove.png")));
    private final JButton btnLim = new JButton("Limpiar");

    protected frmCrud(Sistema sis, String titulo, String[] columnas) {
        super(titulo, true, true, true, true);
        this.sis = sis;
        modelo = Ui.modelo(columnas);
        tabla = Ui.tabla(modelo);
        tabla.getSelectionModel().addListSelectionListener(this);

        btnReg.addActionListener(this);
        btnAct.addActionListener(this);
        btnEli.addActionListener(this);
        btnLim.addActionListener(this);
        JPanel botones = new JPanel(new GridLayout(2, 2, 6, 6));
        botones.setBorder(BorderFactory.createEmptyBorder(6, 10, 10, 10));
        botones.add(btnReg); botones.add(btnAct); botones.add(btnEli); botones.add(btnLim);

        panelIzq.add(new JScrollPane(form), BorderLayout.CENTER);
        panelIzq.add(botones, BorderLayout.SOUTH);
        panelIzq.setPreferredSize(new Dimension(360, 400));
        getContentPane().add(panelIzq, BorderLayout.WEST);
        getContentPane().add(new JScrollPane(tabla), BorderLayout.CENTER);
    }

    /** Las subclases lo llaman al terminar de armar su formulario. */
    protected void terminar(int ancho, int alto) {
        listar();
        setSize(ancho, alto);
    }

    /** Al elegir una fila de la tabla se cargan sus datos en el formulario. */
    @Override
    public void valueChanged(ListSelectionEvent e) {
        if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) cargar(tabla.getSelectedRow());
    }

    /** Las subclases que tienen más controles lo sobrescriben y llaman primero a super.actionPerformed(e). */
    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();
        if (origen == btnReg) {
            terminarAccion(registrar(), "Registro guardado correctamente.");
        } else if (origen == btnAct) {
            terminarAccion(actualizar(), "Registro actualizado correctamente.");
        } else if (origen == btnEli) {
            if (tabla.getSelectedRow() < 0) {
                Ui.error(this, "Seleccione un registro de la tabla.");
            } else if (Ui.confirmar(this, "¿Desea eliminar el registro seleccionado?")) {
                terminarAccion(eliminar(), "Registro eliminado.");
            }
        } else if (origen == btnLim) {
            limpiar();
        }
    }

    private void terminarAccion(String error, String exito) {
        if (error != null) {
            Ui.error(this, error);
            return;
        }
        listar();
        limpiar();
        Ui.info(this, exito);
    }

    protected void limpiar() { tabla.clearSelection(); }

    protected abstract void listar();
    protected abstract void cargar(int fila);
    protected abstract String registrar();
    protected abstract String actualizar();
    protected abstract String eliminar();

    /** Código (primera columna) de la fila seleccionada. */
    protected String seleccionado() {
        int f = tabla.getSelectedRow();
        if (f < 0) return "";
        return String.valueOf(modelo.getValueAt(f, 0));
    }
}
