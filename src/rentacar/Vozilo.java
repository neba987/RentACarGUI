package rentacar;

import java.util.Locale;

// Apstraktna roditeljska klasa: zajednički podaci i ponašanje svih vozila.
public abstract class Vozilo implements Iznajmljivanje, java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private final String registracija;
    private String marka;
    private String model;
    private double cenaPoDanu;
    private Klijent trenutniKlijent;

    public Vozilo(String registracija, String marka, String model, double cenaPoDanu) {
        if (registracija == null || registracija.trim().isEmpty()) {
            throw new IllegalArgumentException("Registracija ne sme biti prazna.");
        }
        this.registracija = registracija.trim().toUpperCase(Locale.ROOT);
        if (!this.registracija.matches("[\\p{L}0-9-]{3,15}")) {
            throw new IllegalArgumentException("Neispravan format registracije.");
        }
        setMarka(marka);
        setModel(model);
        setCenaPoDanu(cenaPoDanu);
    }

    public String getRegistracija() {
        return registracija;
    }

    public String getMarka() {
        return marka;
    }

    public final void setMarka(String marka) {
        if (marka == null || marka.trim().isEmpty()) {
            throw new IllegalArgumentException("Marka ne sme biti prazna.");
        }
        this.marka = marka.trim();
    }

    public String getModel() {
        return model;
    }

    public final void setModel(String model) {
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("Model ne sme biti prazan.");
        }
        this.model = model.trim();
    }

    public double getCenaPoDanu() {
        return cenaPoDanu;
    }

    public final void setCenaPoDanu(double cenaPoDanu) {
        if (!Double.isFinite(cenaPoDanu) || cenaPoDanu <= 0) {
            throw new IllegalArgumentException("Cena po danu mora biti pozitivan konačan broj.");
        }
        this.cenaPoDanu = cenaPoDanu;
    }

    public Klijent getTrenutniKlijent() {
        return trenutniKlijent;
    }

    protected void proveriBrojDana(int brojDana) {
        if (brojDana <= 0) {
            throw new IllegalArgumentException("Broj dana mora biti veći od nule.");
        }
    }

    // Naslednici različito računaju cenu.
    public abstract double izracunajCenu(int brojDana);

    @Override
    public boolean jeDostupno() {
        return trenutniKlijent == null;
    }

    @Override
    public double iznajmi(Klijent klijent, int brojDana) {
        if (!jeDostupno()) {
            throw new IllegalStateException("Vozilo je već iznajmljeno.");
        }
        if (klijent == null) {
            throw new IllegalArgumentException("Klijent mora biti unet.");
        }
        // Polimorfizam: izvršava se metoda stvarnog tipa vozila.
        double ukupnaCena = izracunajCenu(brojDana);
        if (!Double.isFinite(ukupnaCena)) {
            throw new IllegalArgumentException("Ukupna cena je prevelika.");
        }
        trenutniKlijent = klijent;
        return ukupnaCena;
    }

    @Override
    public void vrati() {
        if (jeDostupno()) {
            throw new IllegalStateException("Vozilo nije iznajmljeno.");
        }
        trenutniKlijent = null;
    }

    @Override
    public String toString() {
        return registracija + " | " + marka + " " + model
                + " | osnovna cena: " + String.format(Locale.ROOT, "%.2f", cenaPoDanu)
                + " RSD/dan | " + (jeDostupno() ? "Dostupno" : "Iznajmljeno: " + trenutniKlijent);
    }
}
