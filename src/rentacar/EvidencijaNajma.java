package rentacar;

import java.io.Serializable;
import java.time.LocalDateTime;

// Jedan zapis čuva podatke o najmu čak i nakon vraćanja vozila.
public class EvidencijaNajma implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String registracija;
    private final String nazivVozila;
    private final String klijent;
    private final String telefon;
    private final int brojDana;
    private final double cena;
    private final LocalDateTime datum;
    private LocalDateTime datumVracanja;

    public EvidencijaNajma(Vozilo vozilo, Klijent osoba, int brojDana, double cena) {
        if (vozilo == null || osoba == null || brojDana <= 0 || !Double.isFinite(cena) || cena <= 0)
            throw new IllegalArgumentException("Neispravni podaci o najmu.");
        this.registracija = vozilo.getRegistracija();
        this.nazivVozila = vozilo.getMarka() + " " + vozilo.getModel();
        this.klijent = osoba.getImePrezime();
        this.telefon = osoba.getTelefon();
        this.brojDana = brojDana;
        this.cena = cena;
        this.datum = LocalDateTime.now();
    }

    public String getRegistracija() { return registracija; }
    public String getNazivVozila() { return nazivVozila; }
    public String getKlijent() { return klijent; }
    public String getTelefon() { return telefon; }
    public int getBrojDana() { return brojDana; }
    public double getCena() { return cena; }
    public LocalDateTime getDatum() { return datum; }
    public LocalDateTime getDatumVracanja() { return datumVracanja; }
    public boolean jeAktivan() { return datumVracanja == null; }

    public void zavrsiNajam() {
        if (!jeAktivan()) throw new IllegalStateException("Najam je već završen.");
        datumVracanja = LocalDateTime.now();
    }
}
