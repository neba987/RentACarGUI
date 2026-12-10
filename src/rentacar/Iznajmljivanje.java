package rentacar;

// Interfejs definiše operacije koje vozilo može da izvrši.
public interface Iznajmljivanje {
    boolean jeDostupno();
    double iznajmi(Klijent klijent, int brojDana);
    void vrati();
}
