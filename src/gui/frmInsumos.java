package gui;

import clases.Insumo;
import gestion.Sistema;
import javax.swing.*;
import utilitario.Util;

/** RF04: insumos y avíos. */
public class frmInsumos extends frmCrud {
    private final JTextField txtCod = form.campo("Código", 12), txtNom = form.campo("Nombre", 12),
            txtStock = form.campo("Stock (unid.)", 12), txtMin = form.campo("Stock mínimo", 12);

    public frmInsumos(Sistema sis) {
        super(sis, "Mantenimiento de Insumos y Avíos", new String[]{"Código", "Nombre", "Stock", "Mínimo", "Situación"});
        terminar(900, 380);
    }

    @Override protected void listar() {
        modelo.setRowCount(0);
        for (int i = 0; i < sis.insumos.total(); i++) {
            Insumo x = sis.insumos.get(i);
            modelo.addRow(new Object[]{x.getCodigo(), x.getNombre(), Util.num(x.getStock()), Util.num(x.getStockMinimo()),
                x.bajoMinimo() ? "BAJO MÍNIMO" : "Normal"});
        }
    }

    @Override protected void cargar(int f) {
        Insumo x = sis.insumos.buscarPorCodigo(String.valueOf(modelo.getValueAt(f, 0)));
        if (x == null) return;
        txtCod.setText(x.getCodigo()); txtCod.setEditable(false);
        txtNom.setText(x.getNombre()); txtStock.setText(Util.num(x.getStock())); txtMin.setText(Util.num(x.getStockMinimo()));
    }

    @Override protected void limpiar() {
        super.limpiar();
        txtCod.setText(""); txtCod.setEditable(true);
        txtNom.setText(""); txtStock.setText(""); txtMin.setText("");
    }

    private String validar() {
        String e = Util.errorRequerido(txtNom.getText(), "Nombre");
        if (e == null) e = Util.errorNoNegativo(txtStock.getText(), "Stock");
        if (e == null) e = Util.errorNoNegativo(txtMin.getText(), "Stock mínimo");
        return e;
    }

    private Insumo leer() {
        return new Insumo(txtCod.getText().trim(), txtNom.getText().trim(),
                Util.aDecimal(txtStock.getText()), Util.aDecimal(txtMin.getText()));
    }

    @Override protected String registrar() {
        String err = validar();
        if (err != null) return err;
        return sis.insumos.registrar(leer());
    }
    @Override protected String actualizar() {
        String err = validar();
        if (err != null) return err;
        return sis.actualizarInsumo(leer());
    }
    @Override protected String eliminar() { return sis.eliminarInsumo(seleccionado()); }
}
