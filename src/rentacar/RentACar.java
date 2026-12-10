package rentacar;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Locale;

public class RentACar implements Serializable {
    private static final long serialVersionUID = 1L;
    // Roditeljski tip: ista lista čuva automobile i motocikle.
    private final ArrayList<Vozilo> vozila = new ArrayList<>();
    private final ArrayList<EvidencijaNajma> istorija = new ArrayList<>();
    private double ukupnaZarada;

    public void dodajVozilo(Vozilo vozilo) {
        if (vozilo == null) throw new IllegalArgumentException("Vozilo nije uneto.");
        if (pronadjiVozilo(vozilo.getRegistracija()) != null)
            throw new IllegalArgumentException("Vozilo sa tom registracijom već postoji.");
        vozila.add(vozilo);
    }

    public Vozilo pronadjiVozilo(String registracija) {
        if (registracija != null) {
            for (Vozilo vozilo : vozila) {
                if (vozilo.getRegistracija().equalsIgnoreCase(registracija.trim())) return vozilo;
            }
        }
        return null;
    }

    // Pretraga po svim unetim rečima, bez obzira na redosled i veličinu slova.
    public ArrayList<Vozilo> pretraziVozila(String upit) {
        ArrayList<Vozilo> rezultati = new ArrayList<>();
        if (upit == null || upit.trim().isEmpty()) return getVozila();
        String[] reci = upit.trim().toLowerCase(Locale.ROOT).split("\\s+");
        for (Vozilo v : vozila) {
            String tip = v instanceof Automobil ? "Automobil" : "Motocikl";
            String klijent = v.jeDostupno() ? "—" : v.getTrenutniKlijent().getImePrezime();
            String tekst = (v.getRegistracija() + " " + v.getMarka() + " "
                    + v.getModel() + " " + tip + " " + klijent).toLowerCase(Locale.ROOT);
            boolean odgovara = true;
            for (String rec : reci) {
                if (!tekst.contains(rec)) {
                    odgovara = false;
                    break;
                }
            }
            if (odgovara) rezultati.add(v);
        }
        return rezultati;
    }

    // Vraćamo kopiju liste, tako da se original ne može direktno menjati.
    public ArrayList<Vozilo> getVozila() { return new ArrayList<>(vozila); }
    public ArrayList<EvidencijaNajma> getIstorija() { return new ArrayList<>(istorija); }

    public int getBrojDostupnih() {
        int broj = 0;
        for (Vozilo v : vozila) if (v.jeDostupno()) broj++;
        return broj;
    }

    public void obrisiVozilo(String registracija) {
        Vozilo v = zahtevajVozilo(registracija);
        if (!v.jeDostupno()) throw new IllegalStateException("Prvo vratite iznajmljeno vozilo.");
        vozila.remove(v);
    }

    public void izmeniVozilo(String registracija, Vozilo novo) {
        Vozilo staro = zahtevajVozilo(registracija);
        if (!staro.jeDostupno()) throw new IllegalStateException("Iznajmljeno vozilo ne može da se menja.");
        if (novo == null || !staro.getRegistracija().equals(novo.getRegistracija()))
            throw new IllegalArgumentException("Registracija se ne može menjati.");
        vozila.set(vozila.indexOf(staro), novo);
    }

    public double iznajmiVozilo(String registracija, Klijent klijent, int brojDana) {
        Vozilo vozilo = zahtevajVozilo(registracija);
        // Polimorfizam: metoda naslednika se bira prema stvarnom tipu vozila.
        double cena = vozilo.izracunajCenu(brojDana);
        if (!Double.isFinite(ukupnaZarada + cena)) throw new IllegalArgumentException("Iznos je prevelik.");
        EvidencijaNajma zapis = new EvidencijaNajma(vozilo, klijent, brojDana, cena);
        vozilo.iznajmi(klijent, brojDana);
        istorija.add(zapis);
        ukupnaZarada += cena;
        return cena;
    }

    public void vratiVozilo(String registracija) {
        Vozilo vozilo = zahtevajVozilo(registracija);
        EvidencijaNajma zapis = getAktivniNajam(registracija);
        if (zapis == null) throw new IllegalStateException("Vozilo nije iznajmljeno.");
        vozilo.vrati();
        zapis.zavrsiNajam();
    }

    public EvidencijaNajma getAktivniNajam(String registracija) {
        for (EvidencijaNajma zapis : istorija) {
            if (zapis.jeAktivan() && zapis.getRegistracija().equalsIgnoreCase(registracija)) return zapis;
        }
        return null;
    }

    public double getUkupnaZarada() { return ukupnaZarada; }

    private Vozilo zahtevajVozilo(String registracija) {
        Vozilo v = pronadjiVozilo(registracija);
        if (v == null) throw new IllegalArgumentException("Vozilo nije pronađeno.");
        return v;
    }
}
