package rentacar;

public class Motocikl extends Vozilo {
    private static final long serialVersionUID = 1L;
    private int kubikaza;

    public Motocikl(String registracija, String marka, String model,
                    double cenaPoDanu, int kubikaza) {
        super(registracija, marka, model, cenaPoDanu);
        setKubikaza(kubikaza);
    }

    public int getKubikaza() {
        return kubikaza;
    }

    public final void setKubikaza(int kubikaza) {
        if (kubikaza <= 0) {
            throw new IllegalArgumentException("Kubikaža mora biti veća od nule.");
        }
        this.kubikaza = kubikaza;
    }

    @Override
    public double izracunajCenu(int brojDana) {
        proveriBrojDana(brojDana);
        // Motocikl iznad 500 kubika košta dodatnih 300 RSD dnevno.
        double dnevnaCena = getCenaPoDanu() + (kubikaza > 500 ? 300 : 0);
        return dnevnaCena * brojDana;
    }

    @Override
    public String toString() {
        return "Motocikl | " + super.toString() + " | Kubikaža: " + kubikaza + " cm3";
    }
}
