package gui;

import clases.Empleado;
import gestion.DatosIniciales;
import gestion.Sistema;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

/** RF09: autenticación de empleados. */
public class frmLogin extends JFrame implements ActionListener {
    private final Sistema sis;
    private final JTextField txtUsuario = new JTextField(16);
    private final JPasswordField txtClave = new JPasswordField(16);
    private final JLabel lblMsg = new JLabel(" ", SwingConstants.CENTER);
    private final JButton btn = new JButton("Ingresar", Ui.icono("llaves.png", 22));
    private final JButton btnSalir = new JButton("Salir");
    private int intentos = 0;

    public frmLogin(Sistema sis) {
        super("Ingreso al sistema");
        this.sis = sis;
        JLabel titulo = new JLabel("Sistema de Confecciones Textiles", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
        JLabel sub = new JLabel("Empresa de Confecciones — Gamarra, Lima", SwingConstants.CENTER);
        FormPanel form = new FormPanel();
        form.fila("Usuario", txtUsuario);
        form.fila("Contraseña", txtClave);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        botones.add(btn); botones.add(btnSalir);
        lblMsg.setForeground(new Color(180, 30, 30));

        JPanel norte = new JPanel(new GridLayout(2, 1));
        norte.setBorder(BorderFactory.createEmptyBorder(14, 10, 4, 10));
        norte.add(titulo); norte.add(sub);
        JPanel sur = new JPanel(new BorderLayout());
        sur.add(lblMsg, BorderLayout.NORTH); sur.add(botones, BorderLayout.CENTER);
        getContentPane().add(norte, BorderLayout.NORTH);
        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(sur, BorderLayout.SOUTH);

        btn.addActionListener(this);
        btnSalir.addActionListener(this);
        getRootPane().setDefaultButton(btn);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 290);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btn) ingresar();
        else if (e.getSource() == btnSalir) System.exit(0);
    }

    private void ingresar() {
        Empleado e = sis.empleados.login(txtUsuario.getText().trim(), new String(txtClave.getPassword()));
        if (e == null) {
            intentos++;
            lblMsg.setText("Acceso denegado: usuario o contraseña incorrectos" + (intentos > 1 ? " (intento " + intentos + ")" : ""));
            txtClave.setText("");
            txtClave.requestFocus();
            return;
        }
        sis.usuario = e;
        new frmPrincipal(sis).setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        Sistema sis = new Sistema();
        DatosIniciales.cargar(sis);   // datos de ejemplo; quite esta línea para iniciar con el sistema vacío
        new frmLogin(sis).setVisible(true);
    }
}
