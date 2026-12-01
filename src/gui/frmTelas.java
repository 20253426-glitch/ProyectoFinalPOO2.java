package gui;

import clases.Tela;
import gestion.Sistema;
import javax.swing.*;
import utilitario.Util;

/** RF04: telas. */
public class frmTelas extends frmCrud {
    private final JTextField txtCod = form.campo("Código", 12), txtTipo = form.campo("Tipo de tela", 12),
            txtColor = form.campo("Color", 12), txtMetros = form.campo("Metros en stock", 12),
            txtCosto = form.campo("Costo por metro (S/)", 12), txtMin = form.campo("Stock mínimo (m)", 12);

    public frmTelas(Sistema sis) {
        super(sis, "Mantenimiento de Telas", new String[]{"Código", "Tipo", "Color", "Stock (m)", "Costo/m", "Mínimo (m)", "Situación"});
        terminar(980, 400);
    }

    @Override protected void listar() {
        modelo.setRowCount(0);
        for (int i = 0; i < sis.telas.total(); i++) {
            Tela t = sis.telas.get(i);
            modelo.addRow(new Object[]{t.getCodigo(), t.getTipo(), t.getColor(), Util.num2(t.getStock()),
                Util.num2(t.getCostoMetro()), Util.num2(t.getStockMinimo()), t.bajoMinimo() ? "BAJO MÍNIMO" : "Normal"});
        }
    }

    @Override protected void cargar(int f) {
        Tela t = sis.telas.buscarPorCodigo(String.valueOf(modelo.getValueAt(f, 0)));
        if (t == null) return;
        txtCod.setText(t.getCodigo()); txtCod.setEditable(false);
        txtTipo.setText(t.getTipo()); txtColor.setText(t.getColor());
        txtMetros.setText(Util.num2(t.getStock())); txtCosto.setText(Util.num2(t.getCostoMetro()));
        txtMin.setText(Util.num2(t.getStockMinimo()));
    }

    @Override protected void limpiar() {
        super.limpiar();
        txtCod.setText(""); txtCod.setEditable(true);
        txtTipo.setText(""); txtColor.setText(""); txtMetros.setText(""); txtCosto.setText(""); txtMin.setText("");
    }

    private String validar() {
        String e = Util.errorRequerido(txtTipo.getText(), "Tipo de tela");
        if (e == null) e = Util.errorRequerido(txtColor.getText(), "Color");
        if (e == null) e = Util.errorNoNegativo(txtMetros.getText(), "Metros en stock");
        if (e == null) e = Util.errorPositivo(txtCosto.getText(), "Costo por metro");
        if (e == null) e = Util.errorNoNegativo(txtMin.getText(), "Stock mínimo");
        return e;
    }

    private Tela leer() {
        return new Tela(txtCod.getText().trim(), txtTipo.getText().trim(), txtColor.getText().trim(),
                Util.aDecimal(txtMetros.getText()), Util.aDecimal(txtCosto.getText()), Util.aDecimal(txtMin.getText()));
    }

    @Override protected String registrar() {
        String err = validar();
        if (err != null) return err;
        return sis.telas.registrar(leer());
    }
    @Override protected String actualizar() {
        String err = validar();
        if (err != null) return err;
        return sis.actualizarTela(leer());
    }
    @Override protected String eliminar() { return sis.eliminarTela(seleccionado()); }
}
