package bioskop;

public final class StudentskaKarta extends Karta {
    public StudentskaKarta(Projekcija projekcija, int sediste, String kupac) {
        this(projekcija, sediste, kupac, 0, projekcija.getCena());
    }

    StudentskaKarta(Projekcija projekcija, int sediste, String kupac, long id, int osnovica) {
        super(projekcija, sediste, kupac, id, osnovica);
    }

    @Override
    public int izracunajCenu() { return cenaZa(getOsnovica()); }

    public static int cenaZa(int osnovica) {
        return (int) Math.round(osnovica * 0.80);
    }

    @Override
    public String vrsta() { return "Studentska"; }
}
