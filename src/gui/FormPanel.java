package gui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Panel de formulario: etiqueta a la izquierda y control a la derecha. */
public class FormPanel extends JPanel {
    private int fila = 0;

    public FormPanel() {
        super(new GridBagLayout());
        setBorder(new EmptyBorder(6, 6, 6, 6));
    }

    public void fila(String etiqueta, JComponent c) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = fila; g.anchor = GridBagConstraints.WEST; g.insets = new Insets(3, 4, 3, 8);
        add(new JLabel(etiqueta), g);
        g = new GridBagConstraints();
        g.gridx = 1; g.gridy = fila; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1; g.insets = new Insets(3, 0, 3, 4);
        add(c, g);
        fila++;
    }

    public JTextField campo(String etiqueta, int cols) {
        JTextField t = new JTextField(cols);
        fila(etiqueta, t);
        return t;
    }

    public JComboBox<String> combo(String etiqueta, String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        fila(etiqueta, c);
        return c;
    }

    public JCheckBox check(String texto) {
        JCheckBox c = new JCheckBox(texto);
        fila("", c);
        return c;
    }
}
