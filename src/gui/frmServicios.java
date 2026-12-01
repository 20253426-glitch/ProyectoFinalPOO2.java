package gui;

import clases.ServicioAcabado;
import gestion.Sistema;
import javax.swing.*;
import utilitario.Util;

/** RF04: servicios de acabado. */
public class frmServicios extends frmCrud {
    private final JTextField txtCod = form.campo("Código", 12), txtNom = form.campo("Servicio", 12),
            txtPrecio = form.campo("Precio por prenda (S/)", 12);
    private final JCheckBox chkLogo = form.check("Es de logo (estampado o bordado)");

    public frmServicios(Sistema sis) {
        super(sis, "Mantenimiento de Servicios de Acabado", new String[]{"Código", "Servicio", "Precio por prenda", "Logo"});
        terminar(850, 360);
    }

    @Override protected void listar() {
        modelo.setRowCount(0);
        for (int i = 0; i < sis.servicios.total(); i++) {
            ServicioAcabado s = sis.servicios.get(i);
            modelo.addRow(new Object[]{s.getCodigo(), s.getNombre(), Util.dinero(s.getPrecioPorPrenda()), s.isEsLogo() ? "Sí" : "No"});
        }
    }

    @Override protected void cargar(int f) {
        ServicioAcabado s = sis.servicios.buscarPorCodigo(String.valueOf(modelo.getValueAt(f, 0)));
        if (s == null) return;
        txtCod.setText(s.getCodigo()); txtCod.setEditable(false);
        txtNom.setText(s.getNombre()); txtPrecio.setText(Util.num2(s.getPrecioPorPrenda())); chkLogo.setSelected(s.isEsLogo());
    }

    @Override protected void limpiar() {
        super.limpiar();
        txtCod.setText(""); txtCod.setEditable(true);
        txtNom.setText(""); txtPrecio.setText(""); chkLogo.setSelected(false);
    }

    private String validar() {
        String e = Util.errorRequerido(txtNom.getText(), "Servicio");
        if (e == null) e = Util.errorPositivo(txtPrecio.getText(), "Precio por prenda");
        return e;
    }

    private ServicioAcabado leer() {
        return new ServicioAcabado(txtCod.getText().trim(), txtNom.getText().trim(),
                Util.aDecimal(txtPrecio.getText()), chkLogo.isSelected());
    }

    @Override protected String registrar() {
        String err = validar();
        if (err != null) return err;
        return sis.servicios.registrar(leer());
    }
    @Override protected String actualizar() {
        String err = validar();
        if (err != null) return err;
        return sis.actualizarServicio(leer());
    }
    @Override protected String eliminar() { return sis.eliminarServicio(seleccionado()); }
}
