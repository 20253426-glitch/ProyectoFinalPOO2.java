package gui;

import clases.Fecha;
import gestion.Sistema;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

/** RF08: reportes gerenciales en tablas. */
public class frmReportes extends JInternalFrame implements ActionListener {
    private final Sistema sis;
    private final JTextField txtDesde = new JTextField(9), txtHasta = new JTextField(9);
    private final JTable tProd = Ui.tabla(Ui.modelo(new String[0])), tCons = Ui.tabla(Ui.modelo(new String[0])),
            tStock = Ui.tabla(Ui.modelo(new String[0])), tProdu = Ui.tabla(Ui.modelo(new String[0])), tIng = Ui.tabla(Ui.modelo(new String[0]));

    private final JButton btn = new JButton("Generar reportes", new ImageIcon(getClass().getResource("/imagenes/reporte.png")));

    public frmReportes(Sistema sis) {
        super("Reportes Gerenciales", true, true, true, true);
        this.sis = sis;
        txtDesde.setText(Fecha.hoy().sumarDias(-30).toString());
        txtHasta.setText(Fecha.hoy().toString());
        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        norte.add(new JLabel("Desde (dd/mm/aaaa):")); norte.add(txtDesde);
        norte.add(new JLabel("Hasta:")); norte.add(txtHasta); norte.add(btn);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Producción", new JScrollPane(tProd));
        tabs.addTab("Consumo de tela y defectuosas", new JScrollPane(tCons));
        tabs.addTab("Stock bajo el mínimo", new JScrollPane(tStock));
        tabs.addTab("Productividad del personal", new JScrollPane(tProdu));
        tabs.addTab("Ingresos y margen", new JScrollPane(tIng));
        getContentPane().add(norte, BorderLayout.NORTH);
        getContentPane().add(tabs, BorderLayout.CENTER);
        btn.addActionListener(this);
        generar();
        setSize(900, 460);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        generar();
    }

    private void generar() {
        Fecha d = Fecha.parse(txtDesde.getText()), h = Fecha.parse(txtHasta.getText());
        if (d == null || h == null) { Ui.error(this, "Ingrese las fechas con el formato dd/mm/aaaa."); return; }
        if (d.despuesDe(h)) { Ui.error(this, "La fecha inicial no puede ser posterior a la final."); return; }
        Ui.llenar(tProd, sis.reportes.produccion(d, h));
        Ui.llenar(tCons, sis.reportes.consumo(d, h));
        Ui.llenar(tStock, sis.reportes.stockMinimo());
        Ui.llenar(tProdu, sis.reportes.productividad(d, h));
        Ui.llenar(tIng, sis.reportes.ingresos(d, h));
    }
}
