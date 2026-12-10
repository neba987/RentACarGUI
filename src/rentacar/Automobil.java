package rentacar;

public class Automobil extends Vozilo {
    private static final long serialVersionUID = 1L;
    private boolean automatik;

    public Automobil(String registracija, String marka, String model,
                     double cenaPoDanu, boolean automatik) {
        super(registracija, marka, model, cenaPoDanu);
        setAutomatik(automatik);
    }

    public boolean isAutomatik() {
        return automatik;
    }

    public final void setAutomatik(boolean automatik) {
        this.automatik = automatik;
    }

    @Override
    public double izracunajCenu(int brojDana) {
        proveriBrojDana(brojDana);
        // Automatski menjač povećava dnevnu cenu za 500 RSD.
        double dnevnaCena = getCenaPoDanu() + (automatik ? 500 : 0);
        double ukupnaCena = dnevnaCena * brojDana;
        // Za najam od sedam ili više dana odobravamo 10% popusta.
        if (brojDana >= 7) {
            ukupnaCena *= 0.90;
        }
        return ukupnaCena;
    }

    @Override
    public String toString() {
        return "Automobil | " + super.toString()
                + " | Menjač: " + (automatik ? "automatski" : "manuelni");
    }
}
