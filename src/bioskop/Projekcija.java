package bioskop;

import java.time.LocalTime;
import java.util.Objects;

public final class Projekcija {
    public static final int REDOVI = 5;
    public static final int KOLONE = 8;
    private final int id;
    private final String film;
    private final String zanr;
    private final LocalTime vreme;
    private final int cena;

    public Projekcija(int id, String film, String zanr, LocalTime vreme, int cena) {
        if (film == null || film.isBlank() || zanr == null || zanr.isBlank() || cena <= 0 || cena > 1000000) {
            throw new IllegalArgumentException("Unesite film, žanr i cenu od 1 do 1.000.000 RSD.");
        }
        this.id = id;
        this.film = film.trim();
        this.zanr = zanr.trim();
        this.vreme = Objects.requireNonNull(vreme);
        this.cena = cena;
    }

    public int getId() { return id; }
    public LocalTime getVreme() { return vreme; }
    public int getCena() { return cena; }
    public String getFilm() { return film; }
    public String getZanr() { return zanr; }

    public static String oznaka(int sediste) {
        if (sediste < 0 || sediste >= REDOVI * KOLONE) {
            throw new IllegalArgumentException("Sedište ne postoji.");
        }
        char red = (char) ('A' + sediste / KOLONE);
        return "" + red + (sediste % KOLONE + 1);
    }

    @Override
    public String toString() { return vreme + "  ·  " + film; }
}
