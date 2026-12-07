package bioskop;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

final class Izgled {
    static final Color NOC = new Color(34, 29, 46);
    static final Color BORDO = new Color(108, 38, 65);
    static final Color ZLATO = new Color(248, 200, 117);
    static final Color PAPIR = new Color(249, 245, 237);
    static final Color MESTO = new Color(83, 75, 100);
    private Izgled() {}

    static BufferedImage ikona(int velicina) {
        BufferedImage slika = new BufferedImage(velicina, velicina, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = slika.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.scale(velicina / 64.0, velicina / 64.0);
        g.setColor(BORDO);
        g.fillRoundRect(0, 0, 64, 64, 16, 16);
        g.setColor(ZLATO);
        g.fillOval(9, 9, 43, 43);
        g.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new QuadCurve2D.Double(32, 50, 43, 47, 54, 54));
        g.setColor(BORDO);
        for (int i = 0; i < 4; i++) {
            double ugao = i * Math.PI / 2;
            g.fillOval((int)(25 + 12 * Math.cos(ugao)), (int)(25 + 12 * Math.sin(ugao)), 10, 10);
        }
        g.fillOval(28, 28, 5, 5);
        g.dispose();
        return slika;
    }

    static JPanel zaglavlje() {
        return new JPanel(new BorderLayout(14, 0)) {
            @Override
            protected void paintComponent(Graphics grafika) {
                super.paintComponent(grafika);
                Graphics2D g = (Graphics2D) grafika.create();
                int w = getWidth(), h = getHeight();
                g.setPaint(new GradientPaint(0, 0, NOC, w, h, BORDO));
                g.fillRect(0, 0, w, h);
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new Color(255, 220, 155, 42));
                for (int r = 75; r < 290; r += 18) g.drawOval(w - r, -r / 2, r * 2, r * 2);
                g.dispose();
            }
        };
    }

    static JButton sediste(String oznaka) {
        JButton dugme = new JButton(oznaka) {
            @Override
            protected void paintComponent(Graphics grafika) {
                Graphics2D g = (Graphics2D) grafika.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                int sirina = Math.min(61, w - 6), visina = Math.min(44, h - 4);
                int x = (w - sirina) / 2, y = (h - visina) / 2;
                g.setColor(getModel().isRollover() && isEnabled() ? getBackground().brighter() : getBackground());
                g.fillRoundRect(x + 3, y, sirina - 6, visina - 6, 12, 12);
                g.fillRoundRect(x, y + visina - 8, sirina, 7, 6, 6);
                g.setColor(getForeground());
                g.setFont(getFont());
                FontMetrics m = g.getFontMetrics();
                g.drawString(getText(), (w - m.stringWidth(getText())) / 2,
                    y + (visina - 6 - m.getHeight()) / 2 + m.getAscent());
                if (hasFocus()) {
                    g.setColor(Color.WHITE);
                    g.drawRoundRect(x + 3, y, sirina - 6, visina - 6, 12, 12);
                }
                g.dispose();
            }
        };
        dugme.setContentAreaFilled(false);
        dugme.setBorderPainted(false);
        dugme.setFont(new Font("SansSerif", Font.BOLD, 13));
        dugme.setPreferredSize(new Dimension(54, 44));
        return dugme;
    }
}
