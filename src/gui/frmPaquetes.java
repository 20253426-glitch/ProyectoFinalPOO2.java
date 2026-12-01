package gui;

import clases.*;
import gestion.Sistema;
import java.awt.event.ActionEvent;
import javax.swing.*;
import utilitario.Util;

/** RF04: paquetes promocionales (prendas y servicios con precio cerrado). */
public class frmPaquetes extends frmCrud {
    private final JTextField txtCod = form.campo("Código", 12), txtNom = form.campo("Nombre", 12),
            txtPrecio = form.campo("Precio promocional (S/)", 12);
    private final JComboBox<Object> cboModelo = new JComboBox<>(), cboServicio = new JComboBox<>();
    private final JComboBox<String> cboTalla = new JComboBox<>(Constantes.TALLAS), cboColor = new JComboBox<>();
    private final JSpinner spnCant = new JSpinner(new SpinnerNumberModel(1, 1, 500, 1));
    private final JTextArea txtContenido = new JTextArea(6, 14);
    private final JButton btnAddP = new JButton("Agregar prenda"), btnQuitP = new JButton("Quitar última prenda"),
            btnAddS = new JButton("Agregar servicio"), btnQuitS = new JButton("Quitar último servicio");
    private Paquete trabajo = new Paquete("", "", 0);

    public frmPaquetes(Sistema sis) {
        super(sis, "Mantenimiento de Paquetes Promocionales", new String[]{"Código", "Nombre", "Precio promocional", "Prendas", "Servicios"});
        for (int i = 0; i < sis.modelos.total(); i++) if (sis.modelos.get(i).isActivo()) cboModelo.addItem(sis.modelos.get(i));
        for (int i = 0; i < sis.servicios.total(); i++) cboServicio.addItem(sis.servicios.get(i));
        cboColor.setEditable(true);
        cboModelo.addActionListener(this);
        cargarColores();
        form.fila("Modelo", cboModelo);
        form.fila("Talla", cboTalla);
        form.fila("Color", cboColor);
        form.fila("Cantidad", spnCant);
        JPanel pp = new JPanel(new java.awt.GridLayout(1, 2, 4, 0)); pp.add(btnAddP); pp.add(btnQuitP);
        form.fila("", pp);
        form.fila("Servicio", cboServicio);
        JPanel ps = new JPanel(new java.awt.GridLayout(1, 2, 4, 0)); ps.add(btnAddS); ps.add(btnQuitS);
        form.fila("", ps);
        txtContenido.setEditable(false);
        form.fila("Contenido", new JScrollPane(txtContenido));

        btnAddP.addActionListener(this);
        btnQuitP.addActionListener(this);
        btnAddS.addActionListener(this);
        btnQuitS.addActionListener(this);
        terminar(1150, 640);
        panelIzq.setPreferredSize(new java.awt.Dimension(400, 400));
    }

    /** Además de los botones de frmCrud, atiende el combo de modelo y los botones del contenido del paquete. */
    @Override
    public void actionPerformed(ActionEvent e) {
        super.actionPerformed(e);
        Object o = e.getSource();
        if (o == cboModelo) cargarColores();
        else if (o == btnAddP) agregarPrenda();
        else if (o == btnQuitP) { trabajo.quitarUltimoItem(); mostrar(); }
        else if (o == btnAddS) agregarServicio();
        else if (o == btnQuitS) { trabajo.quitarUltimoServicio(); mostrar(); }
    }

    private void agregarPrenda() {
        if (!(cboModelo.getSelectedItem() instanceof Prenda)) { Ui.error(this, "No hay modelos activos."); return; }
        Object col = cboColor.getSelectedItem();
        if (col == null || col.toString().trim().isEmpty()) { Ui.error(this, "Ingrese el color."); return; }
        ItemPaquete item = new ItemPaquete((Prenda) cboModelo.getSelectedItem(), (String) cboTalla.getSelectedItem(),
                col.toString().trim(), (Integer) spnCant.getValue());
        if (!trabajo.agregarItem(item)) Ui.error(this, "El paquete ya tiene el máximo de prendas.");
        mostrar();
    }

    private void agregarServicio() {
        if (cboServicio.getSelectedItem() instanceof ServicioAcabado) {
            if (!trabajo.agregarServicio((ServicioAcabado) cboServicio.getSelectedItem())) {
                Ui.error(this, "Ese servicio ya está en el paquete.");
            }
        }
        mostrar();
    }

    private void cargarColores() {
        cboColor.removeAllItems();
        if (cboModelo.getSelectedItem() instanceof Prenda) {
            String[] cs = sis.telas.colores(((Prenda) cboModelo.getSelectedItem()).getTipoTela());
            for (int i = 0; i < cs.length; i++) cboColor.addItem(cs[i]);
        }
    }

    private void mostrar() {
        String s = "";
        for (int i = 0; i < trabajo.getNItems(); i++) s += "• " + trabajo.getItem(i) + "\n";
        for (int i = 0; i < trabajo.getNServicios(); i++) s += "+ " + trabajo.getServicio(i).getNombre() + "\n";
        txtContenido.setText(s);
    }

    @Override protected void listar() {
        modelo.setRowCount(0);
        for (int i = 0; i < sis.paquetes.total(); i++) {
            Paquete p = sis.paquetes.get(i);
            modelo.addRow(new Object[]{p.getCodigo(), p.getNombre(), Util.dinero(p.getPrecioPromocional()), p.totalPrendas(), p.getNServicios()});
        }
    }

    @Override protected void cargar(int f) {
        Paquete p = sis.paquetes.buscarPorCodigo(String.valueOf(modelo.getValueAt(f, 0)));
        if (p == null) return;
        txtCod.setText(p.getCodigo()); txtCod.setEditable(false);
        txtNom.setText(p.getNombre()); txtPrecio.setText(Util.num2(p.getPrecioPromocional()));
        trabajo = new Paquete(p.getCodigo(), p.getNombre(), p.getPrecioPromocional());
        trabajo.copiarContenidoDe(p);
        mostrar();
    }

    @Override protected void limpiar() {
        super.limpiar();
        txtCod.setText(""); txtCod.setEditable(true); txtNom.setText(""); txtPrecio.setText("");
        trabajo = new Paquete("", "", 0);
        mostrar();
    }

    private String validar() {
        String e = Util.errorRequerido(txtCod.getText(), "Código");
        if (e == null) e = Util.errorRequerido(txtNom.getText(), "Nombre");
        if (e == null) e = Util.errorPositivo(txtPrecio.getText(), "Precio promocional");
        return e;
    }

    private Paquete leer() {
        Paquete p = new Paquete(txtCod.getText().trim(), txtNom.getText().trim(), Util.aDecimal(txtPrecio.getText()));
        p.copiarContenidoDe(trabajo);
        return p;
    }

    @Override protected String registrar() {
        String err = validar();
        if (err != null) return err;
        return sis.paquetes.registrar(leer());
    }
    @Override protected String actualizar() {
        String err = validar();
        if (err != null) return err;
        return sis.actualizarPaquete(leer());
    }
    @Override protected String eliminar() { return sis.eliminarPaquete(seleccionado()); }
}
