package gui;

import clases.*;
import gestion.Sistema;
import javax.swing.*;

/** RF03: gestión de clientes. */
public class frmClientes extends frmCrud {
    private final JTextField txtDoc = form.campo("DNI / RUC", 14), txtNom = form.campo("Nombres / Razón social", 14),
            txtTel = form.campo("Teléfono", 14), txtCor = form.campo("Correo", 14), txtDir = form.campo("Dirección", 14);
    private final JComboBox<String> cboTipo = form.combo("Tipo de cliente", Constantes.TIPOS_CLIENTE);

    public frmClientes(Sistema sis) {
        super(sis, "Mantenimiento de Clientes", new String[]{"Documento", "Nombre / Razón social", "Tipo", "Teléfono", "Correo", "Dirección"});
        terminar(1000, 430);
    }

    @Override protected void listar() {
        modelo.setRowCount(0);
        for (int i = 0; i < sis.clientes.total(); i++) {
            Cliente c = sis.clientes.get(i);
            modelo.addRow(new Object[]{c.getDocumento(), c.getNombre(), c.getTipo(), c.getTelefono(), c.getCorreo(), c.getDireccion()});
        }
    }

    @Override protected void cargar(int f) {
        Cliente c = sis.clientes.buscarPorDocumento(String.valueOf(modelo.getValueAt(f, 0)));
        if (c == null) return;
        txtDoc.setText(c.getDocumento()); txtDoc.setEditable(false);
        txtNom.setText(c.getNombre()); txtTel.setText(c.getTelefono()); txtCor.setText(c.getCorreo());
        txtDir.setText(c.getDireccion()); cboTipo.setSelectedItem(c.getTipo());
    }

    @Override protected void limpiar() {
        super.limpiar();
        txtDoc.setText(""); txtDoc.setEditable(true);
        txtNom.setText(""); txtTel.setText(""); txtCor.setText(""); txtDir.setText("");
        cboTipo.setSelectedIndex(0);
    }

    /** Crea el cliente de la subclase que corresponde al tipo elegido (polimorfismo). */
    private Cliente leer() {
        String d = txtDoc.getText().trim(), n = txtNom.getText().trim(), t = txtTel.getText().trim(),
                c = txtCor.getText().trim(), di = txtDir.getText().trim();
        String tipo = (String) cboTipo.getSelectedItem();
        if (tipo.equals("Mayorista")) return new Mayorista(d, n, t, c, di);
        if (tipo.equals("Institucional")) return new Institucional(d, n, t, c, di);
        return new Minorista(d, n, t, c, di);
    }

    @Override protected String registrar() { return sis.clientes.registrar(leer()); }
    @Override protected String actualizar() { return sis.clientes.actualizar(leer()); }
    @Override protected String eliminar() { return sis.eliminarCliente(seleccionado()); }
}
