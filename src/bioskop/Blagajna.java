package bioskop;

import java.nio.file.Path;
import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** SQLite čuva trajne podatke, a kolekcije služe za prikaz trenutno učitanog programa. */
public final class Blagajna {
    private final String adresa;
    private List<Projekcija> program = List.of();
    private List<Karta> karte = List.of();

    public Blagajna(Path fajl) throws SQLException {
        adresa = "jdbc:sqlite:" + fajl.toAbsolutePath();
        try (Connection c = otvori(); Statement s = c.createStatement()) {
            c.setAutoCommit(false);
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS projekcije (
                    id INTEGER PRIMARY KEY, film TEXT NOT NULL, zanr TEXT NOT NULL,
                    vreme TEXT NOT NULL UNIQUE, cena INTEGER NOT NULL CHECK(cena BETWEEN 1 AND 1000000))
                """);
            s.executeUpdate("""
                CREATE TABLE IF NOT EXISTS karte (
                    id INTEGER PRIMARY KEY AUTOINCREMENT, projekcija INTEGER NOT NULL REFERENCES projekcije(id),
                    sediste INTEGER NOT NULL CHECK(sediste BETWEEN 0 AND 39), kupac TEXT NOT NULL,
                    vrsta TEXT NOT NULL CHECK(vrsta IN ('Standardna','Studentska')),
                    osnovica INTEGER NOT NULL, UNIQUE(projekcija, sediste))
                """);
            boolean prviStart;
            try (ResultSet r = s.executeQuery("PRAGMA user_version")) {
                prviStart = r.next() && r.getInt(1) == 0;
            }
            if (prviStart) {
                boolean prazno;
                try (ResultSet r = s.executeQuery("SELECT COUNT(*) FROM projekcije")) {
                    prazno = r.next() && r.getInt(1) == 0;
                }
                if (prazno) {
                    s.executeUpdate("""
                        INSERT INTO projekcije(film,zanr,vreme,cena) VALUES
                        ('Poslednji kadar','Misterija','16:30',500),
                        ('Grad od svetlosti','Avantura','18:45',600),
                        ('Signal iz orbite','Naučna fantastika','21:00',700)
                        """);
                }
                s.execute("PRAGMA user_version=1");
            }
            c.commit();
        }
        ucitaj();
    }

    private Connection otvori() throws SQLException {
        Connection c = DriverManager.getConnection(adresa);
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys=ON");
            s.execute("PRAGMA busy_timeout=5000");
        } catch (SQLException greska) {
            c.close();
            throw greska;
        }
        return c;
    }

    public void ucitaj() throws SQLException {
        Map<Integer, Projekcija> termini = new LinkedHashMap<>();
        List<Karta> izdate = new ArrayList<>();
        try (Connection c = otvori(); Statement s = c.createStatement()) {
            c.setAutoCommit(false);
            try (ResultSet r = s.executeQuery("SELECT * FROM projekcije ORDER BY vreme")) {
                while (r.next()) {
                    Projekcija p = new Projekcija(r.getInt("id"), r.getString("film"), r.getString("zanr"),
                        LocalTime.parse(r.getString("vreme")), r.getInt("cena"));
                    termini.put(p.getId(), p);
                }
            }
            try (ResultSet r = s.executeQuery("SELECT * FROM karte ORDER BY id")) {
                while (r.next()) {
                    Projekcija p = termini.get(r.getInt("projekcija"));
                    int sediste = r.getInt("sediste"), osnovica = r.getInt("osnovica");
                    long id = r.getLong("id");
                    String ime = r.getString("kupac");
                    Karta karta = r.getString("vrsta").equals("Studentska")
                        ? new StudentskaKarta(p, sediste, ime, id, osnovica)
                        : new StandardnaKarta(p, sediste, ime, id, osnovica);
                    izdate.add(karta);
                }
            }
            c.commit();
        }
        program = List.copyOf(termini.values());
        karte = List.copyOf(izdate);
    }

    public List<Projekcija> getProgram() { return program; }
    public List<Karta> getKarte() { return karte; }

    public long ukupnaVrednostRezervacija(Projekcija projekcija) {
        long ukupno = 0;
        for (Karta karta : karte) {
            if (karta.getProjekcija().getId() == projekcija.getId()) {
                ukupno += karta.izracunajCenu();
            }
        }
        return ukupno;
    }

    public boolean zauzeto(Projekcija p, int sediste) {
        for (Karta karta : karte) {
            if (karta.getProjekcija().getId() == p.getId() && karta.getSediste() == sediste) return true;
        }
        return false;
    }

    public void rezervisi(List<Karta> nove) throws SQLException {
        if (nove.isEmpty()) throw new IllegalArgumentException("Izaberite bar jedno sedište.");
        String sql = """
            INSERT INTO karte(projekcija,sediste,kupac,vrsta,osnovica)
            SELECT id,?,?,?,cena FROM projekcije WHERE id=? AND cena=? AND film=? AND vreme=?
            """;
        try (Connection c = otvori(); PreparedStatement s = c.prepareStatement(sql)) {
            c.setAutoCommit(false);
            try {
                for (Karta k : nove) {
                    Projekcija p = k.getProjekcija();
                    s.setInt(1, k.getSediste());
                    s.setString(2, k.getKupac());
                    s.setString(3, k.vrsta());
                    s.setInt(4, p.getId());
                    s.setInt(5, p.getCena());
                    s.setString(6, p.getFilm());
                    s.setString(7, p.getVreme().toString());
                    proveriRed(s.executeUpdate());
                }
                c.commit();
            } catch (SQLException greska) {
                c.rollback();
                throw greska;
            }
        }
    }

    private void proveriRed(int broj) throws SQLException {
        if (broj != 1) throw new SQLException("Podaci su promenjeni. Osvežite prikaz i pokušajte ponovo.");
    }

    public void obrisiProjekciju(Projekcija p) throws SQLException {
        String sql = "DELETE FROM projekcije WHERE id=? AND NOT EXISTS (SELECT 1 FROM karte WHERE projekcija=?)";
        try (Connection c = otvori(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setInt(1, p.getId());
            s.setInt(2, p.getId());
            if (s.executeUpdate() == 0) throw new SQLException("Projekcija ima rezervacije ili je već obrisana.");
        }
    }

    public void sacuvajProjekciju(Projekcija p) throws SQLException {
        String sql = p.getId() == 0
            ? "INSERT INTO projekcije(film,zanr,vreme,cena) VALUES(?,?,?,?)"
            : "UPDATE projekcije SET film=?,zanr=?,vreme=?,cena=? WHERE id=?";
        try (Connection c = otvori(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, p.getFilm());
            s.setString(2, p.getZanr());
            s.setString(3, p.getVreme().toString());
            s.setInt(4, p.getCena());
            if (p.getId() != 0) s.setInt(5, p.getId());
            proveriRed(s.executeUpdate());
        }
    }

    public void izmeniKartu(Karta original, Karta nova) throws SQLException {
        try (Connection c = otvori(); PreparedStatement s = c.prepareStatement(
                "UPDATE karte SET kupac=?,sediste=?,vrsta=? WHERE id=?")) {
            s.setString(1, nova.getKupac());
            s.setInt(2, nova.getSediste());
            s.setString(3, nova.vrsta());
            s.setLong(4, original.getId());
            proveriRed(s.executeUpdate());
        }
    }

    public void otkazi(Karta karta) throws SQLException {
        try (Connection c = otvori(); PreparedStatement s = c.prepareStatement("DELETE FROM karte WHERE id=?")) {
            s.setLong(1, karta.getId());
            proveriRed(s.executeUpdate());
        }
    }
}
