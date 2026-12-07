package bioskop;

import java.awt.*;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public final class Prijava extends JPanel {
    public Prijava(Runnable poslePrijave) {
        super(new BorderLayout());
        JPanel pozadina = Izgled.zaglavlje();
        pozadina.setLayout(new GridBagLayout());
        add(pozadina);
        JPanel forma = new JPanel(new GridLayout(0, 1, 0, 7));
        forma.setBackground(Izgled.PAPIR);
        forma.setBorder(new EmptyBorder(22, 32, 22, 32));
        JLabel naslov = new JLabel("Bioskop Lumen", new ImageIcon(Izgled.ikona(36)), JLabel.CENTER);
        naslov.setFont(new Font("Serif", Font.BOLD, 26));
        forma.add(naslov);
        forma.add(new JLabel("Administratorska prijava", JLabel.CENTER));
        JTextField ime = new JTextField(22);
        JPasswordField lozinka = new JPasswordField();
        forma.add(new JLabel("Korisničko ime"));
        forma.add(ime);
        forma.add(new JLabel("Lozinka"));
        forma.add(lozinka);
        char znakZaSkrivanje = lozinka.getEchoChar();
        JCheckBox vidljiva = new JCheckBox("Prikaži lozinku");
        vidljiva.setOpaque(false);
        vidljiva.addActionListener(e ->
            lozinka.setEchoChar(vidljiva.isSelected() ? (char) 0 : znakZaSkrivanje));
        forma.add(vidljiva);
        JButton ulaz = new JButton("Prijavi se");
        ulaz.setBackground(Izgled.BORDO);
        ulaz.setForeground(Color.WHITE);
        forma.add(ulaz);
        JLabel poruka = new JLabel(" ");
        poruka.setForeground(Izgled.BORDO);
        forma.add(poruka);
        ulaz.addActionListener(e -> {
            char[] unos = lozinka.getPassword();
            boolean tacno = ime.getText().equals("1") && Arrays.equals(unos, new char[]{'1'});
            Arrays.fill(unos, ' ');
            lozinka.setText("");
            if (tacno) poslePrijave.run();
            else {
                poruka.setText("Pogrešno korisničko ime ili lozinka.");
                lozinka.requestFocusInWindow();
            }
        });
        ime.addActionListener(e -> lozinka.requestFocusInWindow());
        lozinka.addActionListener(e -> ulaz.doClick());
        pozadina.add(forma);
    }
}
