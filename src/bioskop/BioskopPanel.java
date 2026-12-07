package bioskop;

import java.awt.*;
import java.time.LocalTime;
import java.sql.SQLException;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public final class BioskopPanel extends JPanel {
    private final JLabel stanjeSale = new JLabel("", SwingConstants.CENTER);
    private final JList<Projekcija> spisak = new JList<>();
    private final JLabel brojKarata = new JLabel();
    private final Blagajna blagajna;
    private final Set<Integer> izbor = new TreeSet<>();
    private final List<JButton> sedista = new ArrayList<>();
    private final JComboBox<Projekcija> program = new JComboBox<>();
    private final JComboBox<String> tarifa = new JComboBox<>(new String[]{"Standardna", "Studentska"});
    private final JTextField ime = new JTextField(16);
    private final JLabel podnaslov = new JLabel();
    private final JLabel racun = new JLabel();
    private final JLabel poruka = new JLabel("Izaberite projekciju i sedišta.");
    private final JButton ponisti = new JButton("Poništi izbor");
    private final JButton potvrdi = new JButton("Rezerviši");
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"Kupac", "Projekcija", "Sedište", "Karta", "Cena (RSD)"}, 0) {
        @Override
        public boolean isCellEditable(int red, int kolona) { return false; }
    };
    private final JTable tabela = new JTable(model);

    public BioskopPanel(Blagajna blagajna, Runnable odjava) {
        super(new BorderLayout());
        this.blagajna = blagajna;
        for (Projekcija p : blagajna.getProgram()) program.addItem(p);
        JPanel vrh = Izgled.zaglavlje();
        vrh.setBorder(new EmptyBorder(16, 24, 16, 24));
        vrh.add(new JLabel(new ImageIcon(Izgled.ikona(56))), BorderLayout.WEST);
        JPanel tekst = new JPanel(new GridLayout(0, 1));
        tekst.setOpaque(false);
        JLabel naslov = new JLabel("Bioskop Lumen");
        naslov.setForeground(Izgled.PAPIR);
        naslov.setFont(new Font("Serif", Font.BOLD, 34));
        tekst.add(naslov);
        podnaslov.setForeground(Izgled.ZLATO);
        tekst.add(podnaslov);
        vrh.add(tekst, BorderLayout.CENTER);
        JButton izlaz = new JButton("Odjavi se");
        izlaz.addActionListener(e -> odjava.run());
        JPanel nalog = new JPanel(new GridBagLayout());
        nalog.setOpaque(false);
        nalog.add(izlaz);
        vrh.add(nalog, BorderLayout.EAST);
        add(vrh, BorderLayout.NORTH);

        JTabbedPane kartice = new JTabbedPane();
        kartice.setFont(new Font("SansSerif", Font.BOLD, 14));
        kartice.addTab("Rezerviši mesta", novaRezervacija());
        kartice.addTab("Rezervacije", pregled());
        kartice.addTab("Administracija", administracija());
        osveziTabelu();
        add(kartice, BorderLayout.CENTER);
        poruka.setBorder(new EmptyBorder(8, 18, 8, 18));
        add(poruka, BorderLayout.SOUTH);
        program.addActionListener(e -> {
            if (projekcija() == null) return;
            izbor.clear();
            poruka.setText("Izaberite sedišta za novu projekciju.");
            osvezi();
        });
        tarifa.addActionListener(e -> osvezi());
        potvrdi.addActionListener(e -> rezervisi());
        osvezi();
    }

    private JPanel novaRezervacija() {
        JPanel strana = new JPanel(new BorderLayout(22, 15));
        strana.setBackground(Izgled.PAPIR);
        strana.setBorder(new EmptyBorder(18, 20, 18, 20));
        strana.add(program, BorderLayout.NORTH);

        JPanel sala = new JPanel(new BorderLayout(0, 12));
        sala.setBackground(Izgled.NOC);
        sala.setBorder(new EmptyBorder(18, 16, 16, 16));
        JLabel platno = new JLabel("BIOSKOPSKO PLATNO", SwingConstants.CENTER);
        platno.setForeground(Izgled.PAPIR);
        platno.setPreferredSize(new Dimension(0, 34));
        platno.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Izgled.ZLATO));
        sala.add(platno, BorderLayout.NORTH);
        JPanel mreza = new JPanel(new GridLayout(Projekcija.REDOVI, Projekcija.KOLONE, 5, 7));
        mreza.setOpaque(false);
        for (int i = 0; i < Projekcija.REDOVI * Projekcija.KOLONE; i++) {
            final int broj = i;
            JButton dugme = Izgled.sediste(Projekcija.oznaka(i));
            dugme.setMargin(new Insets(6, 4, 6, 4));
            dugme.setOpaque(false);
            dugme.addActionListener(e -> {
                if (!izbor.remove(broj)) izbor.add(broj);
                poruka.setText("Izabrana sedišta: " + izbor.size());
                osvezi();
            });
            mreza.add(dugme);
            sedista.add(dugme);
        }
        sala.add(mreza, BorderLayout.CENTER);
        JPanel legenda = new JPanel(new GridLayout(0, 1, 0, 3));
        legenda.setOpaque(false);
        JLabel pomoc = new JLabel("Kliknite sedište za izbor. Ponovni klik uklanja izbor.", SwingConstants.CENTER);
        pomoc.setForeground(Color.WHITE);
        stanjeSale.setForeground(Izgled.ZLATO);
        legenda.add(pomoc);
        legenda.add(stanjeSale);
        sala.add(legenda, BorderLayout.SOUTH);
        strana.add(sala, BorderLayout.CENTER);

        JPanel forma = new JPanel(new GridLayout(0, 1, 0, 6));
        forma.setOpaque(false);
        JLabel naslovKarte = new JLabel("Vaša karta");
        naslovKarte.setFont(new Font("Serif", Font.BOLD, 26));
        naslovKarte.setForeground(Izgled.BORDO);
        forma.add(naslovKarte);
        forma.add(new JLabel("Ime kupca"));
        forma.add(ime);
        forma.add(new JLabel("Vrsta karte"));
        forma.add(tarifa);
        forma.add(brojKarata);
        racun.setFont(new Font("SansSerif", Font.BOLD, 18));
        forma.add(racun);
        potvrdi.setBackground(Izgled.BORDO);
        potvrdi.setForeground(Color.WHITE);
        forma.add(potvrdi);
        ponisti.addActionListener(e -> {
            izbor.clear();
            osvezi();
            poruka.setText("Izbor sedišta je poništen.");
        });
        forma.add(ponisti);
        JPanel desno = new JPanel(new BorderLayout());
        desno.setBackground(Color.WHITE);
        desno.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(4, 0, 0, 0, Izgled.BORDO), new EmptyBorder(6, 16, 12, 16)));
        desno.add(forma, BorderLayout.CENTER);
        strana.add(desno, BorderLayout.EAST);
        return strana;
    }

    private JPanel pregled() {
        JPanel strana = new JPanel(new BorderLayout(0, 12));
        strana.setBorder(new EmptyBorder(16, 16, 16, 16));
        strana.setBackground(Izgled.PAPIR);
        JLabel naslov = new JLabel("Izdate karte");
        naslov.setFont(new Font("Serif", Font.BOLD, 26));
        strana.add(naslov, BorderLayout.NORTH);
        tabela.setRowHeight(34);
        tabela.setShowVerticalLines(false);
        tabela.setSelectionBackground(Izgled.ZLATO);
        tabela.setSelectionForeground(Izgled.NOC);
        tabela.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        tabela.getTableHeader().setBackground(Izgled.NOC);
        tabela.getTableHeader().setForeground(Color.WHITE);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(200);
        strana.add(new JScrollPane(tabela), BorderLayout.CENTER);
        JButton otkazi = new JButton("Otkaži izabranu kartu");
        JButton izmeni = new JButton("Izmeni kartu");
        izmeni.setEnabled(false);
        tabela.getSelectionModel().addListSelectionListener(e -> izmeni.setEnabled(tabela.getSelectedRow() >= 0));
        izmeni.addActionListener(e -> izmeniKartu());
        otkazi.setEnabled(false);
        tabela.getSelectionModel().addListSelectionListener(e -> otkazi.setEnabled(tabela.getSelectedRow() >= 0));
        otkazi.addActionListener(e -> {
            int red = tabela.getSelectedRow();
            if (red < 0) return;
            Karta karta = blagajna.getKarte().get(red);
            String pitanje = "Otkazati kartu za sedište " + Projekcija.oznaka(karta.getSediste()) + "?";
            if (JOptionPane.showConfirmDialog(this, pitanje, "Otkazivanje", JOptionPane.YES_NO_OPTION)
                    == JOptionPane.YES_OPTION) {
                upisi(() -> blagajna.otkazi(karta), "Karta je otkazana. Sedište je ponovo slobodno.");
            }
        });
        JPanel komande = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        komande.add(izmeni);
        komande.add(otkazi);
        strana.add(komande, BorderLayout.SOUTH);
        return strana;
    }

    private Projekcija projekcija() { return (Projekcija) program.getSelectedItem(); }

    private Karta napraviKartu(int sediste, String kupac) {
        if (tarifa.getSelectedIndex() == 1) return new StudentskaKarta(projekcija(), sediste, kupac);
        return new StandardnaKarta(projekcija(), sediste, kupac);
    }

    private void osvezi() {
        Projekcija p = projekcija();
        int zauzeta = 0;
        if (p == null) {
            podnaslov.setText("Nema projekcija. Dodajte termin u Administraciji.");
        } else {
            long vrednost = blagajna.ukupnaVrednostRezervacija(p);
            podnaslov.setText(p.getZanr() + "   ·   Sala 1   ·   Osnovna cena: " + p.getCena()
                + " RSD   ·   Vrednost rezervacija: " + vrednost + " RSD");
        }
        for (int i = 0; i < sedista.size(); i++) {
            JButton dugme = sedista.get(i);
            boolean zauzeto = p != null && blagajna.zauzeto(p, i);
            if (zauzeto) zauzeta++;
            boolean izabrano = izbor.contains(i);
            dugme.setEnabled(p != null && !zauzeto);
            Color pozadina = izabrano ? Izgled.ZLATO : Izgled.MESTO;
            dugme.setBackground(zauzeto ? new Color(53, 49, 62) : pozadina);
            dugme.setForeground(zauzeto ? Color.LIGHT_GRAY : izabrano ? Izgled.NOC : Color.WHITE);
            String status = p == null ? "Nema projekcije" : zauzeto ? "Zauzeto" : izabrano ? "Izabrano" : "Slobodno";
            dugme.setToolTipText(Projekcija.oznaka(i) + " · " + status);
        }
        stanjeSale.setText(p == null ? "Nema mesta za izbor." :
            "Slobodno: " + (sedista.size() - zauzeta - izbor.size()) + "     Izabrano: " + izbor.size()
            + "     Zauzeto: " + zauzeta);
        int cena = p == null ? 0 : tarifa.getSelectedIndex() == 1 ? StudentskaKarta.cenaZa(p.getCena()) : p.getCena();
        brojKarata.setText("Broj izabranih mesta: " + izbor.size());
        racun.setText("Ukupno: " + (izbor.size() * cena) + " RSD");
        potvrdi.setEnabled(!izbor.isEmpty());
        ponisti.setEnabled(!izbor.isEmpty());
    }

    private void rezervisi() {
        List<Karta> nove = new ArrayList<>();
        try {
            for (int broj : izbor) nove.add(napraviKartu(broj, ime.getText()));
            if (!upisi(() -> blagajna.rezervisi(nove),
                    "Rezervisano za " + ime.getText().trim() + " · Broj karata: " + nove.size())) return;
        } catch (IllegalArgumentException greska) {
            poruka.setText(greska.getMessage());
            ime.requestFocusInWindow();
            return;
        }
        ime.setText("");
    }

    @FunctionalInterface
    private interface Upis { void izvrsi() throws SQLException; }

    private boolean upisi(Upis radnja, String uspeh) {
        try {
            radnja.izvrsi();
        } catch (SQLException greska) {
            String opis = greska.getErrorCode() == 19
                ? "Termin ili sedište je već zauzeto." : greska.getMessage();
            ucitajPrikaz();
            poruka.setText("Izmena nije sačuvana. " + opis);
            return false;
        }
        if (ucitajPrikaz()) poruka.setText(uspeh);
        return true;
    }

    private boolean ucitajPrikaz() {
        int id = projekcija() == null ? 0 : projekcija().getId();
        try {
            blagajna.ucitaj();
        } catch (SQLException greska) {
            poruka.setText("Učitavanje prikaza nije uspelo. " + greska.getMessage());
            return false;
        }
        izbor.clear();
        program.removeAllItems();
        for (Projekcija p : blagajna.getProgram()) {
            program.addItem(p);
            if (p.getId() == id) program.setSelectedItem(p);
        }
        osveziTabelu();
        spisak.setListData(blagajna.getProgram().toArray(Projekcija[]::new));
        osvezi();
        return true;
    }

    private JPanel administracija() {
        JPanel strana = new JPanel(new BorderLayout(12, 16));
        strana.setBackground(Izgled.PAPIR);
        strana.setBorder(new EmptyBorder(22, 24, 22, 24));
        JLabel naslov = new JLabel("Uređivanje projekcija");
        naslov.setFont(new Font("Serif", Font.BOLD, 26));
        strana.add(naslov, BorderLayout.NORTH);
        spisak.setListData(blagajna.getProgram().toArray(Projekcija[]::new));
        spisak.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        spisak.setFixedCellHeight(40);
        strana.add(new JScrollPane(spisak), BorderLayout.CENTER);
        JButton dodaj = new JButton("Dodaj projekciju");
        JButton izmeni = new JButton("Izmeni projekciju");
        JButton obrisi = new JButton("Obriši projekciju");
        izmeni.setEnabled(false);
        obrisi.setEnabled(false);
        spisak.addListSelectionListener(e -> {
            izmeni.setEnabled(spisak.getSelectedValue() != null);
            obrisi.setEnabled(spisak.getSelectedValue() != null);
        });
        dodaj.addActionListener(e -> izmeniProjekciju(null));
        izmeni.addActionListener(e -> izmeniProjekciju(spisak.getSelectedValue()));
        obrisi.addActionListener(e -> {
            Projekcija p = spisak.getSelectedValue();
            if (JOptionPane.showConfirmDialog(this, "Obrisati projekciju " + p + "?", "Brisanje projekcije",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                upisi(() -> blagajna.obrisiProjekciju(p), "Projekcija je obrisana.");
            }
        });
        JPanel komande = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        komande.add(dodaj);
        komande.add(izmeni);
        komande.add(obrisi);
        strana.add(komande, BorderLayout.SOUTH);
        return strana;
    }

    private void izmeniProjekciju(Projekcija p) {
        boolean novaProjekcija = p == null;
        JTextField naziv = new JTextField(novaProjekcija ? "" : p.getFilm());
        JTextField zanr = new JTextField(novaProjekcija ? "" : p.getZanr());
        JTextField vreme = new JTextField(novaProjekcija ? "" : p.getVreme().toString());
        JTextField cena = new JTextField(novaProjekcija ? "" : Integer.toString(p.getCena()));
        Object[] polja = {"Naziv filma", naziv, "Žanr", zanr, "Vreme (HH:mm)", vreme, "Cena (RSD)", cena};
        if (JOptionPane.showConfirmDialog(this, polja, novaProjekcija ? "Nova projekcija" : "Izmena projekcije",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            LocalTime termin = LocalTime.parse(vreme.getText().trim(),
                java.time.format.DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(
                    java.time.format.ResolverStyle.STRICT));
            Projekcija nova = new Projekcija(novaProjekcija ? 0 : p.getId(), naziv.getText(), zanr.getText(),
                termin, Integer.parseInt(cena.getText().trim()));
            upisi(() -> blagajna.sacuvajProjekciju(nova), "Projekcija je sačuvana.");
        } catch (NumberFormatException | DateTimeParseException greska) {
            poruka.setText("Unesite vreme u obliku HH:mm i cenu kao ceo broj.");
        } catch (IllegalArgumentException greska) {
            poruka.setText(greska.getMessage());
        }
    }

    private void izmeniKartu() {
        Karta k = blagajna.getKarte().get(tabela.getSelectedRow());
        JTextField kupac = new JTextField(k.getKupac());
        JComboBox<String> vrsta = new JComboBox<>(new String[]{"Standardna", "Studentska"});
        vrsta.setSelectedItem(k.vrsta());
        JComboBox<String> mesta = new JComboBox<>();
        List<Integer> brojevi = new ArrayList<>();
        for (int i = 0; i < Projekcija.REDOVI * Projekcija.KOLONE; i++) {
            if (i == k.getSediste() || !blagajna.zauzeto(k.getProjekcija(), i)) {
                brojevi.add(i);
                mesta.addItem(Projekcija.oznaka(i));
            }
        }
        mesta.setSelectedItem(Projekcija.oznaka(k.getSediste()));
        Object[] polja = {"Kupac", kupac, "Sedište", mesta, "Vrsta karte", vrsta};
        if (JOptionPane.showConfirmDialog(this, polja, "Izmena karte",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            int broj = brojevi.get(mesta.getSelectedIndex());
            Karta nova = vrsta.getSelectedIndex() == 1
                ? new StudentskaKarta(k.getProjekcija(), broj, kupac.getText())
                : new StandardnaKarta(k.getProjekcija(), broj, kupac.getText());
            upisi(() -> blagajna.izmeniKartu(k, nova), "Izmene karte su sačuvane.");
        } catch (IllegalArgumentException greska) {
            poruka.setText(greska.getMessage());
        }
    }

    private void osveziTabelu() {
        model.setRowCount(0);
        for (Karta karta : blagajna.getKarte()) {
            model.addRow(new Object[]{karta.getKupac(), karta.getProjekcija(),
                Projekcija.oznaka(karta.getSediste()), karta.vrsta(), karta.izracunajCenu()});
        }
    }
}
