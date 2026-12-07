package bioskop;

public final class StandardnaKarta extends Karta {
    public StandardnaKarta(Projekcija projekcija, int sediste, String kupac) {
        this(projekcija, sediste, kupac, 0, projekcija.getCena());
    }

    StandardnaKarta(Projekcija projekcija, int sediste, String kupac, long id, int osnovica) {
        super(projekcija, sediste, kupac, id, osnovica);
    }

    @Override
    public int izracunajCenu() { return getOsnovica(); }

    @Override
    public String vrsta() { return "Standardna"; }
}
