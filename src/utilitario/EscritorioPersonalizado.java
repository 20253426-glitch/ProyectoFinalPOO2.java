package utilitario;

import java.awt.*;
import javax.swing.JDesktopPane;

/** Escritorio de la aplicación con un fondo dibujado (degradado y patrón de costura). */
public class EscritorioPersonalizado extends JDesktopPane {
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, new Color(38, 50, 72), getWidth(), getHeight(), new Color(86, 104, 140)));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(new Color(255, 255, 255, 18));
        g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{7f, 7f}, 0f));
        for (int y = 30; y < getHeight(); y += 44) g2.drawLine(0, y, getWidth(), y);
        g2.setColor(new Color(255, 255, 255, 60));
        g2.setFont(new Font("SansSerif", Font.BOLD, 40));
        String t = "Confecciones Gamarra";
        g2.drawString(t, getWidth() - g2.getFontMetrics().stringWidth(t) - 30, getHeight() - 40);
        g2.dispose();
    }
}
