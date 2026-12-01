package gui;

import clases.Empleado;
import gestion.Sistema;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import utilitario.EscritorioPersonalizado;

/**
 * Ventana principal: el menú muestra solo las opciones que el empleado puede usar (RF09).
 * Los permisos se consultan por polimorfismo: puedeAdministrar(), puedeVender(), puedeProducir().
 */
public class frmPrincipal extends JFrame implements ActionListener {
    private final Sistema sis;
    private final EscritorioPersonalizado escritorio = new EscritorioPersonalizado();

    // Cada opción del menú es un atributo para saber cuál se presionó en actionPerformed
    private JMenuItem itCerrar, itSalir, itEmpleados, itModelos, itTelas, itInsumos, itServicios, itPaquetes,
            itClientes, itPedidoNuevo, itSeguimiento, itStock, itTablero, itReportes;

    public frmPrincipal(Sistema sis) {
        super("Sistema de Confecciones Textiles — " + sis.usuario.getRol());
        this.sis = sis;
        setContentPane(escritorio);
        escritorio.setLayout(null);
        setJMenuBar(crearMenu());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1250, 760);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        abrir(new frmTablero(sis));
    }

    private JMenu menu(String texto, String icono) {
        JMenu m = new JMenu(texto);
        m.setIcon(new ImageIcon(getClass().getResource("/imagenes/" + icono)));
        return m;
    }

    private JMenuItem item(JMenu m, String texto) {
        JMenuItem i = new JMenuItem(texto);
        i.addActionListener(this);
        m.add(i);
        return i;
    }

    private JMenuBar crearMenu() {
        Empleado u = sis.usuario;
        JMenuBar bar = new JMenuBar();

        JMenu mArchivo = menu("Sesión", "archivo.png");
        itCerrar = item(mArchivo, "Cerrar sesión");
        itSalir = item(mArchivo, "Salir");
        bar.add(mArchivo);

        if (u.puedeAdministrar() || u.puedeVender()) {
            JMenu mMant = menu("Mantenimiento", "mantenimiento.png");
            if (u.puedeAdministrar()) {
                itEmpleados = item(mMant, "Empleados");
                itModelos = item(mMant, "Modelos de prendas");
                itTelas = item(mMant, "Telas");
                itInsumos = item(mMant, "Insumos y avíos");
                itServicios = item(mMant, "Servicios de acabado");
                itPaquetes = item(mMant, "Paquetes promocionales");
            } else {
                itClientes = item(mMant, "Clientes");
            }
            bar.add(mMant);
        }

        JMenu mPed = menu("Pedidos", "edit.png");
        if (u.puedeVender()) itPedidoNuevo = item(mPed, "Registrar pedido");
        String textoSeg = "Seguimiento de pedidos (consulta)";
        if (u.puedeVender()) textoSeg = "Seguimiento, cobros y despacho";
        else if (u.puedeProducir()) textoSeg = "Producción y control de calidad";
        itSeguimiento = item(mPed, textoSeg);
        bar.add(mPed);

        JMenu mCon = menu("Consultas", "consultar.png");
        itStock = item(mCon, "Stock de telas");
        itTablero = item(mCon, "Tablero de pedidos activos");
        bar.add(mCon);

        if (u.puedeAdministrar()) {
            JMenu mRep = menu("Reportes", "reporte.png");
            itReportes = item(mRep, "Reportes gerenciales");
            bar.add(mRep);
        }

        bar.add(Box.createHorizontalGlue());
        bar.add(new JLabel("Usuario: " + u.getNombreCompleto() + "  (" + u.getRol() + ")   "));
        return bar;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        if (o == itCerrar) {
            sis.usuario = null;
            new frmLogin(sis).setVisible(true);
            dispose();
        } else if (o == itSalir) System.exit(0);
        else if (o == itEmpleados) abrir(new frmEmpleados(sis));
        else if (o == itModelos) abrir(new frmModelos(sis));
        else if (o == itTelas) abrir(new frmTelas(sis));
        else if (o == itInsumos) abrir(new frmInsumos(sis));
        else if (o == itServicios) abrir(new frmServicios(sis));
        else if (o == itPaquetes) abrir(new frmPaquetes(sis));
        else if (o == itClientes) abrir(new frmClientes(sis));
        else if (o == itPedidoNuevo) abrir(new frmPedidoNuevo(sis));
        else if (o == itSeguimiento) abrir(new frmSeguimiento(sis));
        else if (o == itStock) abrir(new frmStockTelas(sis));
        else if (o == itTablero) abrir(new frmTablero(sis));
        else if (o == itReportes) abrir(new frmReportes(sis));
    }

    /** Abre la ventana interna; si ya había una del mismo tipo la cierra para mostrar datos actualizados. */
    private void abrir(JInternalFrame f) {
        JInternalFrame[] abiertas = escritorio.getAllFrames();
        for (int i = 0; i < abiertas.length; i++) {
            if (abiertas[i].getClass() == f.getClass()) abiertas[i].dispose();
        }
        Ui.ubicar(f, escritorio, f.getWidth(), f.getHeight());
        escritorio.add(f);
        f.setVisible(true);
    }
}
