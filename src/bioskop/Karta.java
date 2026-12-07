package bioskop;

import java.util.Objects;

public abstract class Karta implements Naplativo {
    private final Projekcija projekcija;
    private final int sediste;
    private final String kupac;
    private final long id;
    private final int osnovica;

    protected Karta(Projekcija projekcija, int sediste, String kupac, long id, int osnovica) {
        this.projekcija = Objects.requireNonNull(projekcija);
        Projekcija.oznaka(sediste); // Provera da li sedište postoji u sali.
        if (kupac == null || kupac.isBlank() || kupac.trim().length() > 60) {
            throw new IllegalArgumentException("Unesite ime kupca (1–60 znakova).");
        }
        this.id = id;
        this.osnovica = osnovica;
        this.sediste = sediste;
        this.kupac = kupac.trim();
    }

    public long getId() { return id; }
    protected int getOsnovica() { return osnovica; }
    public Projekcija getProjekcija() { return projekcija; }
    public int getSediste() { return sediste; }
    public String getKupac() { return kupac; }
    public abstract String vrsta();
}
