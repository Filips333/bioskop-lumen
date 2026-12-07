package bioskop;

import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public final class Aplikacija {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame prozor = new JFrame("Lumen | Rezervacija karata");
            prozor.setIconImages(java.util.List.of(Izgled.ikona(16), Izgled.ikona(32),
                Izgled.ikona(48), Izgled.ikona(128)));
            prozor.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            prikaziPrijavu(prozor);
            prozor.setMinimumSize(new Dimension(800, 560));
            prozor.setSize(960, 650);
            prozor.setLocationRelativeTo(null);
            prozor.setVisible(true);
        });
    }

    private static void prikaziPrijavu(JFrame prozor) {
        prozor.setContentPane(new Prijava(() -> {
            try {
                java.nio.file.Path folder = java.nio.file.Path.of(System.getProperty("user.home"), "BioskopLumen");
                java.nio.file.Files.createDirectories(folder);
                Blagajna blagajna = new Blagajna(folder.resolve("bioskop.db"));
                prozor.setContentPane(new BioskopPanel(blagajna, () -> prikaziPrijavu(prozor)));
                prozor.revalidate();
                prozor.repaint();
            } catch (java.io.IOException | java.sql.SQLException greska) {
                javax.swing.JOptionPane.showMessageDialog(prozor, "Otvaranje baze nije uspelo. " + greska.getMessage());
            }
        }));
        prozor.revalidate();
        prozor.repaint();
    }
}
