package gui;

import clases.*;
import gestion.Sistema;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import utilitario.Util;

/** RF10: tablero con los pedidos activos agrupados por etapa de producción. */
public class frmTablero extends JInternalFrame implements ActionListener {
    private final Sistema sis;
    private final DefaultTableModel modelo = Ui.modelo(new String[]{"Etapa", "Pedido", "Cliente", "Prendas", "Fecha de entrega", "Días restantes"});
    private final JLabel lblEtapas = new JLabel(" ");
    private final JLabel lblMontos = new JLabel(" ");
    private final JButton btn = new JButton("Actualizar", new ImageIcon(getClass().getResource("/imagenes/update_rotation.png")));

    public frmTablero(Sistema sis) {
        super("Tablero de Pedidos Activos", true, true, true, true);
        this.sis = sis;
        btn.addActionListener(this);
        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.add(lblEtapas);
        textos.add(lblMontos);
        JPanel norte = new JPanel(new BorderLayout());
        norte.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        norte.add(textos, BorderLayout.CENTER);
        norte.add(btn, BorderLayout.EAST);
        getContentPane().add(norte, BorderLayout.NORTH);
        getContentPane().add(new JScrollPane(Ui.tabla(modelo)), BorderLayout.CENTER);
        refrescar();
        setSize(820, 380);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        refrescar();
    }

    private void refrescar() {
        modelo.setRowCount(0);
        String res = "<html>";
        Fecha hoy = Fecha.hoy();
        for (int e = 0; e < Constantes.ESTADOS_PEDIDO.length - 2; e++) {   // sin Entregado ni Cancelado
            String etapa = Constantes.ESTADOS_PEDIDO[e];
            int n = 0;
            for (int i = 0; i < sis.pedidos.total(); i++) {
                Pedido p = sis.pedidos.get(i);
                if (!p.getEstado().equals(etapa)) continue;
                n++;
                int dias = hoy.diasHasta(p.getFechaEntrega());
                String restan = "" + dias;
                if (dias < 0) restan = "Vencido (" + (-dias) + ")";
                modelo.addRow(new Object[]{etapa, p.getNumero(), p.getCliente().getNombre(), p.totalPrendas(), p.getFechaEntrega(), restan});
            }
            res += etapa + ": <b>" + n + "</b> &nbsp; ";
        }
        lblEtapas.setText(res + "</html>");

        Pedido mayor = sis.pedidos.pedidoMayorMonto();
        Pedido menor = sis.pedidos.pedidoMenorMonto();
        if (mayor == null) lblMontos.setText("Aún no hay pedidos registrados.");
        else lblMontos.setText("Mayor monto: pedido " + mayor.getNumero() + " (" + Util.dinero(mayor.calcularTotal())
                + ")   |   Menor monto: pedido " + menor.getNumero() + " (" + Util.dinero(menor.calcularTotal()) + ")");
    }
}
