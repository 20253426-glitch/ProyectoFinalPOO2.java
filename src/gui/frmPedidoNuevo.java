package gui;

import clases.*;
import gestion.Sistema;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import utilitario.Util;

/** RF05: registro de pedidos de producción con todas las validaciones. */
public class frmPedidoNuevo extends JInternalFrame implements ActionListener {
    private final Sistema sis;
    private Pedido ped = new Pedido();

    private final JComboBox<Object> cboCliente = new JComboBox<>(), cboModelo = new JComboBox<>(),
            cboServicio = new JComboBox<>(), cboPaquete = new JComboBox<>();
    private final JComboBox<String> cboColor = new JComboBox<>(), cboTalla = new JComboBox<>(Constantes.TALLAS);
    private final JTextField txtEntrega = new JTextField(10);
    private final JSpinner spnPrendas = new JSpinner(new SpinnerNumberModel(50, 1, 5000, 1)),
            spnServ = new JSpinner(new SpinnerNumberModel(50, 1, 5000, 1)), spnPaq = new JSpinner(new SpinnerNumberModel(1, 1, 500, 1));
    private final JLabel lblStock = new JLabel(" "), lblResumen = new JLabel(" ");
    private final DefaultTableModel modelo = Ui.modelo(new String[]{"Tipo", "Descripción", "Cantidad", "Precio unit.", "Subtotal"});
    private final JTable tabla = Ui.tabla(modelo);
    private final JButton btnStock = new JButton("Consultar stock de telas", new ImageIcon(getClass().getResource("/imagenes/consultar.png"))),
            btnP = new JButton("Agregar prendas"), btnS = new JButton("Agregar servicio"), btnK = new JButton("Agregar paquete"),
            btnQuitar = new JButton("Quitar línea seleccionada", new ImageIcon(getClass().getResource("/imagenes/delete_remove.png"))),
            btnReg = new JButton("Validar y registrar pedido", new ImageIcon(getClass().getResource("/imagenes/archivo.png"))),
            btnNuevo = new JButton("Limpiar");

    public frmPedidoNuevo(Sistema sis) {
        super("Registrar Pedido de Producción", true, true, true, true);
        this.sis = sis;
        for (int i = 0; i < sis.clientes.total(); i++) cboCliente.addItem(sis.clientes.get(i));
        for (int i = 0; i < sis.modelos.total(); i++) if (sis.modelos.get(i).isActivo()) cboModelo.addItem(sis.modelos.get(i));
        for (int i = 0; i < sis.servicios.total(); i++) cboServicio.addItem(sis.servicios.get(i));
        for (int i = 0; i < sis.paquetes.total(); i++) cboPaquete.addItem(sis.paquetes.get(i));
        txtEntrega.setText(Fecha.hoy().sumarDias(21).toString());

        // cabecera
        JPanel cab = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        cab.add(new JLabel("Cliente:")); cab.add(cboCliente);
        cab.add(new JLabel("Fecha de entrega (dd/mm/aaaa):")); cab.add(txtEntrega);
        cab.add(new JLabel("Fecha del pedido: " + Fecha.hoy()));
        cab.add(btnStock);

        // secciones
        FormPanel fp = new FormPanel();
        fp.setBorder(BorderFactory.createTitledBorder("Prendas"));
        fp.fila("Modelo", cboModelo); fp.fila("Color", cboColor); fp.fila("Talla", cboTalla); fp.fila("Cantidad", spnPrendas);
        fp.fila("", lblStock);
        fp.fila("", btnP);
        FormPanel fs = new FormPanel();
        fs.setBorder(BorderFactory.createTitledBorder("Servicios de acabado"));
        fs.fila("Servicio", cboServicio); fs.fila("N.º de prendas", spnServ);
        fs.fila("", btnS);
        FormPanel fk = new FormPanel();
        fk.setBorder(BorderFactory.createTitledBorder("Paquetes promocionales"));
        fk.fila("Paquete", cboPaquete); fk.fila("Cantidad", spnPaq);
        fk.fila("", btnK);
        JPanel izq = new JPanel();
        izq.setLayout(new BoxLayout(izq, BoxLayout.Y_AXIS));
        izq.add(fp); izq.add(fs); izq.add(fk);

        // pie
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(btnQuitar); botones.add(btnNuevo); botones.add(btnReg);
        JPanel pie = new JPanel(new BorderLayout());
        lblResumen.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        pie.add(lblResumen, BorderLayout.CENTER);
        pie.add(botones, BorderLayout.SOUTH);

        getContentPane().add(cab, BorderLayout.NORTH);
        getContentPane().add(new JScrollPane(izq), BorderLayout.WEST);
        getContentPane().add(new JScrollPane(tabla), BorderLayout.CENTER);
        getContentPane().add(pie, BorderLayout.SOUTH);

        cboModelo.addActionListener(this);
        cboColor.addActionListener(this);
        cboTalla.addActionListener(this);
        cboCliente.addActionListener(this);
        btnStock.addActionListener(this);
        btnP.addActionListener(this);
        btnS.addActionListener(this);
        btnK.addActionListener(this);
        btnQuitar.addActionListener(this);
        btnNuevo.addActionListener(this);
        btnReg.addActionListener(this);
        cargarColores();
        mostrarStock();
        tabla.getColumnModel().getColumn(1).setPreferredWidth(420);
        refrescar();
        setSize(1180, 600);
    }

    /** Un solo método atiende todos los controles; se distingue el origen con e.getSource(). */
    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        if (o == cboModelo) { cargarColores(); mostrarStock(); }
        else if (o == cboColor || o == cboTalla) mostrarStock();
        else if (o == cboCliente) refrescar();
        else if (o == btnStock) abrirStock();
        else if (o == btnP) agregarPrendas();
        else if (o == btnS) agregarServicio();
        else if (o == btnK) agregarPaquete();
        else if (o == btnQuitar) quitarLinea();
        else if (o == btnNuevo) { ped = new Pedido(); refrescar(); }
        else if (o == btnReg) registrar();
    }

    private void abrirStock() {
        frmStockTelas f = new frmStockTelas(sis);
        getDesktopPane().add(f);
        f.setLocation(60, 60);
        f.setVisible(true);
    }

    private void agregarServicio() {
        if (!(cboServicio.getSelectedItem() instanceof ServicioAcabado)) return;
        ped.agregarServicio(new LineaServicio((ServicioAcabado) cboServicio.getSelectedItem(), (Integer) spnServ.getValue()));
        refrescar();
    }

    private void agregarPaquete() {
        if (!(cboPaquete.getSelectedItem() instanceof Paquete)) return;
        ped.agregarPaquete(new LineaPaquete((Paquete) cboPaquete.getSelectedItem(), (Integer) spnPaq.getValue()));
        refrescar();
    }

    private void quitarLinea() {
        if (tabla.getSelectedRow() < 0) { Ui.error(this, "Seleccione una línea de la tabla."); return; }
        ped.quitarLinea(tabla.getSelectedRow());
        refrescar();
    }

    private void cargarColores() {
        cboColor.removeAllItems();
        if (cboModelo.getSelectedItem() instanceof Prenda) {
            String[] cs = sis.telas.colores(((Prenda) cboModelo.getSelectedItem()).getTipoTela());
            for (int i = 0; i < cs.length; i++) cboColor.addItem(cs[i]);
        }
    }

    /** Muestra la tela disponible para el modelo, color y talla elegidos. */
    private void mostrarStock() {
        lblStock.setText(" ");
        if (!(cboModelo.getSelectedItem() instanceof Prenda) || cboColor.getSelectedItem() == null) return;
        Prenda p = (Prenda) cboModelo.getSelectedItem();
        Tela t = sis.telas.buscarPorTipoColor(p.getTipoTela(), (String) cboColor.getSelectedItem());
        if (t == null) return;
        double disp = t.getStock() - sis.pedidos.reservado(t);
        double porPrenda = p.getConsumo((String) cboTalla.getSelectedItem()) * (1 + Constantes.MERMA);
        lblStock.setText("<html>Tela disponible: <b>" + Util.num(disp) + " m</b> → alcanza para ~<b>" + (int) (disp / porPrenda) + "</b> prendas</html>");
    }

    private void agregarPrendas() {
        if (!(cboModelo.getSelectedItem() instanceof Prenda) || cboColor.getSelectedItem() == null) {
            Ui.error(this, "Seleccione un modelo y un color.");
            return;
        }
        // sobrecarga de método: agregarDetalle(Prenda, color, talla, cantidad)
        if (!ped.agregarDetalle((Prenda) cboModelo.getSelectedItem(), (String) cboColor.getSelectedItem(),
                (String) cboTalla.getSelectedItem(), (Integer) spnPrendas.getValue())) Ui.error(this, "El pedido alcanzó el máximo de líneas.");
        refrescar();
    }

    private Cliente clienteElegido() {
        if (cboCliente.getSelectedItem() instanceof Cliente) return (Cliente) cboCliente.getSelectedItem();
        return null;
    }

    private void refrescar() {
        ped.setCliente(clienteElegido());
        modelo.setRowCount(0);
        for (int i = 0; i < ped.getNDetalles(); i++) {
            DetallePedido d = ped.getDetalle(i);
            modelo.addRow(new Object[]{"Prenda", d.getPrenda().getNombre() + " - talla " + d.getTalla() + " - " + d.getColor(),
                d.getCantidad(), Util.dinero(d.getPrecioUnit()), Util.dinero(d.getSubtotal())});
        }
        for (int i = 0; i < ped.getNServicios(); i++) {
            LineaServicio s = ped.getServicio(i);
            modelo.addRow(new Object[]{"Servicio", s.getServicio().getNombre(), s.getCantidad(),
                Util.dinero(s.getPrecioUnit()), Util.dinero(s.getSubtotal())});
        }
        for (int i = 0; i < ped.getNPaquetes(); i++) {
            LineaPaquete k = ped.getPaquete(i);
            modelo.addRow(new Object[]{"Paquete", k.getPaquete().getNombre(), k.getCantidad(),
                Util.dinero(k.getPrecioUnit()), Util.dinero(k.getSubtotal())});
        }
        lblResumen.setText("<html>Prendas: <b>" + ped.totalPrendas() + "</b> &nbsp;|&nbsp; Subtotal: <b>" + Util.dinero(ped.calcularSubtotal())
                + "</b> &nbsp;|&nbsp; Descuento: <b>" + Util.dinero(ped.calcularDescuento()) + "</b> &nbsp;|&nbsp; IGV: <b>"
                + Util.dinero(ped.calcularIGV()) + "</b> &nbsp;|&nbsp; Total: <b>" + Util.dinero(ped.calcularTotal())
                + "</b> &nbsp;|&nbsp; Adelanto 50 %: <b>" + Util.dinero(ped.calcularAdelanto()) + "</b></html>");
        mostrarStock();
    }

    private void registrar() {
        ped.setCliente(clienteElegido());
        ped.setFechaEntrega(Fecha.parse(txtEntrega.getText()));
        ped.setEjecutivo(sis.usuario);
        String err = sis.pedidos.registrar(ped, Fecha.hoy());
        if (err != null) {
            Ui.error(this, "El pedido fue rechazado por los siguientes motivos:\n\n" + err);
            return;
        }
        Ui.info(this, "Pedido N.º " + ped.getNumero() + " registrado en estado «Registrado».\nTotal: " + Util.dinero(ped.calcularTotal())
                + " — Adelanto a cobrar para confirmar: " + Util.dinero(ped.calcularAdelanto()));
        ped = new Pedido();
        refrescar();
    }
}
