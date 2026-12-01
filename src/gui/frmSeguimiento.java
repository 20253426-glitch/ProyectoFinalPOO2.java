package gui;

import clases.*;
import gestion.Sistema;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import utilitario.Util;

/** RF06 y RF07: seguimiento del estado del pedido, control de calidad, despacho y facturación. */
public class frmSeguimiento extends JInternalFrame implements ActionListener, ListSelectionListener {
    private final Sistema sis;
    private final DefaultTableModel modelo = Ui.modelo(new String[]{"N.º", "Fecha", "Cliente", "Entrega", "Prendas", "Total", "Estado"});
    private final JTable tabla = Ui.tabla(modelo);
    private final JTextArea detalle = new JTextArea();
    private final JComboBox<String> cboFiltro = new JComboBox<>();
    private final JButton btnConf = new JButton("Confirmar (cobrar adelanto)"), btnCorte = new JButton("Iniciar corte"),
            btnAvanzar = new JButton("Avanzar etapa"), btnDef = new JButton("Registrar defectuosas"),
            btnRecon = new JButton("Reconfeccionar"), btnAprobar = new JButton("Aprobar calidad"),
            btnDesp = new JButton("Despachar y facturar"), btnCancel = new JButton("Cancelar pedido");

    public frmSeguimiento(Sistema sis) {
        super("Seguimiento de Pedidos", true, true, true, true);
        this.sis = sis;
        cboFiltro.addItem("Todos");
        for (int i = 0; i < Constantes.ESTADOS_PEDIDO.length; i++) cboFiltro.addItem(Constantes.ESTADOS_PEDIDO[i]);
        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        norte.add(new JLabel("Filtrar por estado:")); norte.add(cboFiltro);
        detalle.setEditable(false);
        detalle.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tabla), new JScrollPane(detalle));
        split.setResizeWeight(0.45);
        JPanel botones = new JPanel(new GridLayout(2, 4, 6, 6));
        botones.add(btnConf); botones.add(btnCorte); botones.add(btnAvanzar); botones.add(btnDef);
        botones.add(btnRecon); botones.add(btnAprobar); botones.add(btnDesp); botones.add(btnCancel);
        getContentPane().add(norte, BorderLayout.NORTH);
        getContentPane().add(split, BorderLayout.CENTER);
        getContentPane().add(botones, BorderLayout.SOUTH);

        cboFiltro.addActionListener(this);
        tabla.getSelectionModel().addListSelectionListener(this);
        btnConf.addActionListener(this);
        btnCorte.addActionListener(this);
        btnAvanzar.addActionListener(this);
        btnDef.addActionListener(this);
        btnRecon.addActionListener(this);
        btnAprobar.addActionListener(this);
        btnDesp.addActionListener(this);
        btnCancel.addActionListener(this);
        listar();
        setSize(1100, 640);
        split.setDividerLocation(240);
    }

    /** Cambio de fila en la tabla. */
    @Override
    public void valueChanged(ListSelectionEvent e) {
        if (!e.getValueIsAdjusting()) mostrar();
    }

    /** Filtro y botones: cada botón llama a la operación de GestionPedidos que le corresponde. */
    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        if (o == cboFiltro) { listar(); return; }
        Pedido p = actual();
        if (p == null) return;
        Fecha hoy = Fecha.hoy();
        String err = null;
        if (o == btnConf) err = sis.pedidos.confirmar(p, sis.usuario, hoy);
        else if (o == btnCorte) err = sis.pedidos.iniciarCorte(p, sis.usuario, hoy);
        else if (o == btnAvanzar) err = sis.pedidos.avanzar(p, sis.usuario, hoy);
        else if (o == btnRecon) err = sis.pedidos.reconfeccionar(p, sis.usuario, hoy);
        else if (o == btnAprobar) err = sis.pedidos.aprobarCalidad(p, sis.usuario, hoy);
        else if (o == btnDef) {
            if (!pedirDefectuosas(p, hoy)) return;
        } else if (o == btnDesp) {
            if (!pedirDespacho(p, hoy)) return;
        } else if (o == btnCancel) {
            if (!confirmarCancelacion(p)) return;
            err = sis.pedidos.cancelar(p, sis.usuario, hoy);
        }
        if (err != null) Ui.error(this, err);
        reseleccionar(p.getNumero());
    }

    private Pedido actual() {
        int f = tabla.getSelectedRow();
        if (f < 0) { Ui.error(this, "Seleccione un pedido de la tabla."); return null; }
        return sis.pedidos.buscarPorNumero((Integer) modelo.getValueAt(f, 0));
    }

    /** Vuelve a cargar la tabla y deja seleccionado el pedido indicado. */
    private void reseleccionar(int numero) {
        listar();
        for (int i = 0; i < modelo.getRowCount(); i++) {
            if ((Integer) modelo.getValueAt(i, 0) == numero) tabla.setRowSelectionInterval(i, i);
        }
    }

    private void listar() {
        int sel = -1;
        if (tabla.getSelectedRow() >= 0) sel = (Integer) modelo.getValueAt(tabla.getSelectedRow(), 0);
        modelo.setRowCount(0);
        String f = (String) cboFiltro.getSelectedItem();
        for (int i = sis.pedidos.total() - 1; i >= 0; i--) {
            Pedido p = sis.pedidos.get(i);
            if (f != null && !f.equals("Todos") && !p.getEstado().equals(f)) continue;
            modelo.addRow(new Object[]{p.getNumero(), p.getFecha(), p.getCliente().getNombre(), p.getFechaEntrega(), p.totalPrendas(),
                Util.dinero(p.calcularTotal()), p.getEstado()});
        }
        for (int i = 0; i < modelo.getRowCount(); i++) {
            if ((Integer) modelo.getValueAt(i, 0) == sel) tabla.setRowSelectionInterval(i, i);
        }
        mostrar();
    }

    private void mostrar() {
        int f = tabla.getSelectedRow();
        Pedido p = null;
        if (f >= 0) p = sis.pedidos.buscarPorNumero((Integer) modelo.getValueAt(f, 0));
        habilitar(p);
        if (p == null) { detalle.setText("Seleccione un pedido para ver su detalle e historial."); return; }
        String s = p.imprimir();   // Imprimible: el propio pedido arma su texto
        if (p.getComprobante() != null) s += "\n" + p.getComprobante().imprimir();
        detalle.setText(s);
        detalle.setCaretPosition(0);
    }

    /** Cada rol solo ve habilitadas las acciones que le corresponden (RF09, por polimorfismo) y según el estado del pedido. */
    private void habilitar(Pedido p) {
        Empleado u = sis.usuario;
        boolean ven = u.puedeVender(), prod = u.puedeProducir();
        String e = "";
        if (p != null) e = p.getEstado();
        btnConf.setEnabled(ven && e.equals(Constantes.REGISTRADO));
        btnCancel.setEnabled(ven && p != null && p.esActivo());
        btnDesp.setEnabled(ven && e.equals(Constantes.LISTO));
        btnCorte.setEnabled(prod && e.equals(Constantes.CONFIRMADO));
        btnAvanzar.setEnabled(prod && (e.equals(Constantes.EN_CORTE) || (e.equals(Constantes.EN_CONFECCION) && p.incluyeAcabado())));
        boolean calidad = prod && (e.equals(Constantes.EN_CONFECCION) || e.equals(Constantes.EN_ACABADO));
        btnDef.setEnabled(calidad);
        btnRecon.setEnabled(calidad && p.totalPendientes() > 0);
        btnAprobar.setEnabled(calidad);
    }

    private boolean confirmarCancelacion(Pedido p) {
        String aviso = "El pedido ya fue cortado: el adelanto quedará retenido.";
        if (p.getAdelanto() <= 0) aviso = "No tiene adelanto registrado.";
        else if (p.getEstado().equals(Constantes.CONFIRMADO)) aviso = "Se devolverá el adelanto.";
        return Ui.confirmar(this, "¿Cancelar el pedido N.º " + p.getNumero() + "?\n" + aviso);
    }

    /** Pide talla y cantidad; si el usuario acepta, registra las defectuosas. Devuelve false si canceló. */
    private boolean pedirDefectuosas(Pedido p, Fecha hoy) {
        JComboBox<String> cbo = new JComboBox<>(Constantes.TALLAS);
        JSpinner spn = new JSpinner(new SpinnerNumberModel(1, 1, 5000, 1));
        JPanel pan = new JPanel(new GridLayout(2, 2, 6, 6));
        pan.add(new JLabel("Talla:")); pan.add(cbo); pan.add(new JLabel("Prendas defectuosas:")); pan.add(spn);
        if (JOptionPane.showConfirmDialog(this, pan, "Control de calidad", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return false;
        String err = sis.pedidos.registrarDefectuosas(p, (String) cbo.getSelectedItem(), (Integer) spn.getValue(), sis.usuario, hoy);
        if (err != null) Ui.error(this, err);
        reseleccionar(p.getNumero());
        return false;   // ya se actualizó la pantalla aquí
    }

    /** Pide los datos del comprobante; si el usuario acepta, despacha y factura. */
    private boolean pedirDespacho(Pedido p, Fecha hoy) {
        JRadioButton rbB = new JRadioButton("Boleta", true), rbF = new JRadioButton("Factura");
        ButtonGroup g = new ButtonGroup();
        g.add(rbB); g.add(rbF);
        String doc = p.getCliente().getDocumento();
        String ruc = "", razon = "";
        if (doc.length() == 11) { ruc = doc; razon = p.getCliente().getNombre(); }
        JTextField txtRuc = new JTextField(ruc), txtRazon = new JTextField(razon);
        JPanel pan = new JPanel(new GridLayout(4, 2, 6, 6));
        JPanel rb = new JPanel(); rb.add(rbB); rb.add(rbF);
        pan.add(new JLabel("Comprobante:")); pan.add(rb);
        pan.add(new JLabel("RUC (solo Factura):")); pan.add(txtRuc);
        pan.add(new JLabel("Razón social:")); pan.add(txtRazon);
        pan.add(new JLabel("Saldo a cobrar:")); pan.add(new JLabel(Util.dinero(p.calcularTotal() - p.getAdelanto())));
        if (JOptionPane.showConfirmDialog(this, pan, "Despacho y facturación", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return false;
        String err = sis.pedidos.despachar(p, sis.usuario, hoy, rbF.isSelected(), txtRuc.getText(), txtRazon.getText());
        if (err != null) Ui.error(this, err);
        reseleccionar(p.getNumero());
        return false;
    }
}
