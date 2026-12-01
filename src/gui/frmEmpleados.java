package gui;

import clases.*;
import gestion.Sistema;
import javax.swing.*;

/** RF01: gestión de personal. */
public class frmEmpleados extends frmCrud {
    private final JTextField txtDni = form.campo("DNI", 14), txtNom = form.campo("Nombres", 14),
            txtApe = form.campo("Apellidos", 14), txtUsu = form.campo("Usuario", 14);
    private final JPasswordField txtClave = new JPasswordField(14);
    private final JComboBox<String> cboRol;

    public frmEmpleados(Sistema sis) {
        super(sis, "Mantenimiento de Empleados", new String[]{"DNI", "Nombres", "Apellidos", "Usuario", "Rol"});
        form.fila("Contraseña", txtClave);
        cboRol = form.combo("Rol", Constantes.ROLES);
        terminar(900, 430);
    }

    @Override protected void listar() {
        modelo.setRowCount(0);
        for (int i = 0; i < sis.empleados.total(); i++) {
            Empleado e = sis.empleados.get(i);
            modelo.addRow(new Object[]{e.getDni(), e.getNombres(), e.getApellidos(), e.getUsuario(), e.getRol()});
        }
    }

    @Override protected void cargar(int f) {
        Empleado e = sis.empleados.buscarPorDni(String.valueOf(modelo.getValueAt(f, 0)));
        if (e == null) return;
        txtDni.setText(e.getDni()); txtDni.setEditable(false);
        txtNom.setText(e.getNombres()); txtApe.setText(e.getApellidos());
        txtUsu.setText(e.getUsuario()); txtClave.setText(""); cboRol.setSelectedItem(e.getRol());
    }

    @Override protected void limpiar() {
        super.limpiar();
        txtDni.setText(""); txtDni.setEditable(true);
        txtNom.setText(""); txtApe.setText(""); txtUsu.setText(""); txtClave.setText("");
        cboRol.setSelectedIndex(0);
    }

    /** Crea el empleado de la subclase que corresponde al rol elegido. */
    private Empleado leer(String claveActual) {
        String clave = new String(txtClave.getPassword());
        if (clave.isEmpty() && claveActual != null) clave = claveActual;
        String dni = txtDni.getText().trim(), nom = txtNom.getText().trim(), ape = txtApe.getText().trim(), usu = txtUsu.getText().trim();
        String rol = (String) cboRol.getSelectedItem();
        if (rol.equals(Constantes.ROL_ADMIN)) return new Administrador(dni, nom, ape, usu, clave);
        if (rol.equals(Constantes.ROL_VENTAS)) return new EjecutivoVentas(dni, nom, ape, usu, clave);
        return new JefeProduccion(dni, nom, ape, usu, clave);
    }

    @Override protected String registrar() { return sis.empleados.registrar(leer(null)); }

    @Override protected String actualizar() {
        Empleado actual = sis.empleados.buscarPorDni(txtDni.getText().trim());
        if (actual == null) return "Seleccione un empleado de la tabla. (Si deja la contraseña vacía se conserva la actual.)";
        return sis.empleados.actualizar(leer(actual.getClave()));
    }

    @Override protected String eliminar() { return sis.empleados.eliminar(seleccionado(), sis.usuario); }
}
