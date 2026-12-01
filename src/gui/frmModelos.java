package gui;

import clases.*;
import gestion.Sistema;
import java.awt.event.ActionEvent;
import javax.swing.*;
import utilitario.Util;

/** RF02: modelos de prendas. El costo de producción se calcula de forma polimórfica. */
public class frmModelos extends frmCrud {
    private final JTextField txtCod = form.campo("Código", 12), txtNom = form.campo("Nombre", 12);
    private final JComboBox<String> cboTipo = form.combo("Tipo de prenda", Constantes.TIPOS_PRENDA);
    private final JComboBox<String> cboTela;
    private final JTextField[] txtConsumo = new JTextField[4];
    private final JTextField txtMin, txtPrecio, txtCostura, txtLavado, txtForro, txtAvios, txtCantIns;
    private final JComboBox<Object> cboInsumo = new JComboBox<>();
    private final JComboBox<String> cboEstado;

    public frmModelos(Sistema sis) {
        super(sis, "Mantenimiento de Modelos de Prendas", new String[]{"Código", "Nombre", "Tipo", "Tela principal", "Precio venta", "Costo prod. (talla M)", "Detalle", "Estado"});
        cboTela = new JComboBox<>(sis.telas.tipos());
        cboTela.setEditable(true);
        form.fila("Tela principal", cboTela);
        for (int i = 0; i < 4; i++) txtConsumo[i] = form.campo("Consumo talla " + Constantes.TALLAS[i] + " (m)", 12);
        txtMin = form.campo("Tiempo de confección (min)", 12);
        txtPrecio = form.campo("Precio de venta (S/)", 12);
        txtCostura = form.campo("Costo de costura (S/)", 12);
        txtLavado = form.campo("Costo de lavado (Jean)", 12);
        txtForro = form.campo("Costo de forro (Casaca)", 12);
        txtAvios = form.campo("Costo de avíos (Casaca)", 12);
        cboInsumo.addItem("(ninguno)");
        for (int i = 0; i < sis.insumos.total(); i++) cboInsumo.addItem(sis.insumos.get(i));
        form.fila("Insumo requerido", cboInsumo);
        txtCantIns = form.campo("Cantidad por prenda", 12);
        cboEstado = form.combo("Estado", Constantes.ESTADOS_MODELO);
        cboTipo.addActionListener(this);
        habilitarExtras();
        terminar(1250, 560);
        panelIzq.setPreferredSize(new java.awt.Dimension(380, 400));
    }

    /** Además de los botones de frmCrud, atiende el combo de tipo de prenda. */
    @Override
    public void actionPerformed(ActionEvent e) {
        super.actionPerformed(e);
        if (e.getSource() == cboTipo) habilitarExtras();
    }

    private void habilitarExtras() {
        String t = (String) cboTipo.getSelectedItem();
        txtLavado.setEnabled(t.equals("Jean"));
        txtForro.setEnabled(t.equals("Casaca"));
        txtAvios.setEnabled(t.equals("Casaca"));
    }

    @Override protected void listar() {
        modelo.setRowCount(0);
        for (int i = 0; i < sis.modelos.total(); i++) {
            Prenda p = sis.modelos.get(i);
            String[] cols = sis.telas.colores(p.getTipoTela());
            String costo = "-";
            if (cols.length > 0) {
                Tela t = sis.telas.buscarPorTipoColor(p.getTipoTela(), cols[0]);
                costo = Util.dinero(p.calcularCostoProduccion("M", t.getCostoMetro()));   // polimorfismo
            }
            modelo.addRow(new Object[]{p.getCodigo(), p.getNombre(), p.getTipo(), p.getTipoTela(), Util.dinero(p.getPrecioVenta()),
                costo, p.getDetalleExtra(), p.getEstado()});
        }
    }

    @Override protected void cargar(int f) {
        Prenda p = sis.modelos.buscarPorCodigo(String.valueOf(modelo.getValueAt(f, 0)));
        if (p == null) return;
        txtCod.setText(p.getCodigo()); txtCod.setEditable(false);
        txtNom.setText(p.getNombre());
        cboTipo.setSelectedItem(p.getTipo()); cboTipo.setEnabled(false);
        cboTela.setSelectedItem(p.getTipoTela());
        for (int i = 0; i < 4; i++) txtConsumo[i].setText(Util.num2(p.getConsumos()[i]));
        txtMin.setText(String.valueOf(p.getMinutosConfeccion()));
        txtPrecio.setText(Util.num2(p.getPrecioVenta()));
        txtCostura.setText(Util.num2(p.getCostoCostura()));
        txtLavado.setText(p instanceof Jean ? Util.num2(((Jean) p).getCostoLavado()) : "");
        txtForro.setText(p instanceof Casaca ? Util.num2(((Casaca) p).getCostoForro()) : "");
        txtAvios.setText(p instanceof Casaca ? Util.num2(((Casaca) p).getCostoAvios()) : "");
        cboInsumo.setSelectedItem(p.getInsumoReq() == null ? "(ninguno)" : p.getInsumoReq());
        txtCantIns.setText(p.getInsumoReq() == null ? "" : Util.num(p.getCantInsumo()));
        cboEstado.setSelectedItem(p.getEstado());
    }

    @Override protected void limpiar() {
        super.limpiar();
        txtCod.setText(""); txtCod.setEditable(true); txtNom.setText("");
        cboTipo.setEnabled(true); cboTipo.setSelectedIndex(0);
        if (cboTela.getItemCount() > 0) cboTela.setSelectedIndex(0);
        for (int i = 0; i < 4; i++) txtConsumo[i].setText("");
        txtMin.setText(""); txtPrecio.setText(""); txtCostura.setText(""); txtLavado.setText("");
        txtForro.setText(""); txtAvios.setText(""); txtCantIns.setText("");
        cboInsumo.setSelectedIndex(0); cboEstado.setSelectedIndex(0);
    }

    private String validar() {
        String e = Util.errorRequerido(txtCod.getText(), "Código");
        if (e == null) e = Util.errorRequerido(txtNom.getText(), "Nombre");
        Object telaSel = cboTela.getSelectedItem();
        if (e == null) e = Util.errorRequerido(telaSel == null ? "" : telaSel.toString(), "Tela principal");
        for (int i = 0; i < 4 && e == null; i++) {
            e = Util.errorPositivo(txtConsumo[i].getText(), "Consumo talla " + Constantes.TALLAS[i]);
        }
        if (e == null) e = Util.errorEntero(txtMin.getText(), "Tiempo de confección");
        if (e == null) e = Util.errorPositivo(txtPrecio.getText(), "Precio de venta");
        if (e == null) e = Util.errorNoNegativo(txtCostura.getText(), "Costo de costura");
        String tipo = (String) cboTipo.getSelectedItem();
        if (e == null && tipo.equals("Jean")) e = Util.errorNoNegativo(txtLavado.getText(), "Costo de lavado");
        if (e == null && tipo.equals("Casaca")) {
            e = Util.errorNoNegativo(txtForro.getText(), "Costo de forro");
            if (e == null) e = Util.errorNoNegativo(txtAvios.getText(), "Costo de avíos");
        }
        if (e == null && cboInsumo.getSelectedItem() instanceof Insumo) {
            e = Util.errorPositivo(txtCantIns.getText(), "Cantidad de insumo por prenda");
        }
        return e;
    }

    /** Crea la prenda de la subclase que corresponde al tipo elegido (se llama después de validar). */
    private Prenda leer() {
        String cod = txtCod.getText().trim(), nom = txtNom.getText().trim();
        String tela = cboTela.getSelectedItem().toString().trim();
        double[] cons = new double[4];
        for (int i = 0; i < 4; i++) cons[i] = Util.aDecimal(txtConsumo[i].getText());
        int min = Util.aEntero(txtMin.getText());
        double precio = Util.aDecimal(txtPrecio.getText()), costura = Util.aDecimal(txtCostura.getText());
        String estado = (String) cboEstado.getSelectedItem();
        String tipo = (String) cboTipo.getSelectedItem();
        Prenda p;
        if (tipo.equals("Jean")) {
            p = new Jean(cod, nom, tela, cons, min, precio, costura, estado, Util.aDecimal(txtLavado.getText()));
        } else if (tipo.equals("Casaca")) {
            p = new Casaca(cod, nom, tela, cons, min, precio, costura, estado,
                    Util.aDecimal(txtForro.getText()), Util.aDecimal(txtAvios.getText()));
        } else {
            p = new Polo(cod, nom, tela, cons, min, precio, costura, estado);
        }
        if (cboInsumo.getSelectedItem() instanceof Insumo) {
            p.setInsumoReq((Insumo) cboInsumo.getSelectedItem(), Util.aDecimal(txtCantIns.getText()));
        }
        return p;
    }

    @Override protected String registrar() {
        String err = validar();
        if (err != null) return err;
        return sis.modelos.registrar(leer());
    }
    @Override protected String actualizar() {
        String err = validar();
        if (err != null) return err;
        return sis.actualizarModelo(leer());
    }
    @Override protected String eliminar() { return sis.eliminarModelo(seleccionado()); }
}
