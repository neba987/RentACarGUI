package rentacar;

public class Klijent implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private String imePrezime;
    private String telefon;

    public Klijent(String imePrezime, String telefon) {
        setImePrezime(imePrezime);
        setTelefon(telefon);
    }

    public String getImePrezime() {
        return imePrezime;
    }

    public final void setImePrezime(String imePrezime) {
        if (imePrezime == null || imePrezime.trim().isEmpty()) {
            throw new IllegalArgumentException("Ime i prezime ne smeju biti prazni.");
        }
        if (!imePrezime.trim().matches("\\p{L}+(?:[ '-]\\p{L}+)*")) {
            throw new IllegalArgumentException("Ime i prezime mogu sadržati samo slova, razmake, crtice i apostrofe.");
        }
        this.imePrezime = imePrezime.trim();
    }

    public String getTelefon() {
        return telefon;
    }

    public final void setTelefon(String telefon) {
        if (telefon == null || !telefon.trim().matches("\\+?[0-9][0-9 /-]*")) {
            throw new IllegalArgumentException("Unesite ispravan broj telefona.");
        }
        String cifre = telefon.replaceAll("[^0-9]", "");
        if (cifre.length() < 6 || cifre.length() > 15) {
            throw new IllegalArgumentException("Telefon mora imati od 6 do 15 cifara.");
        }
        this.telefon = telefon.trim();
    }

    @Override
    public String toString() {
        return imePrezime + " (" + telefon + ")";
    }
}
