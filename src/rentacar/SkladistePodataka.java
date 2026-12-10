package rentacar;

import java.io.*;
import java.nio.file.*;

// Lokalno čuvanje podataka; nema potrebe za bazom ili internetom.
public final class SkladistePodataka {
    private final Path putanja;

    public SkladistePodataka(Path putanja) {
        if (putanja == null) throw new IllegalArgumentException("Putanja nije uneta.");
        this.putanja = putanja;
    }

    public RentACar ucitaj() throws IOException, ClassNotFoundException {
        if (Files.notExists(putanja)) {
            RentACar servis = new RentACar();
            servis.dodajVozilo(new Automobil("BG-101-AA", "Volkswagen", "Golf 8", 3500, false));
            servis.dodajVozilo(new Automobil("BG-202-BB", "Toyota", "Corolla", 4500, true));
            servis.dodajVozilo(new Automobil("BG-505-EE", "Škoda", "Octavia", 4200, false));
            servis.dodajVozilo(new Automobil("BG-606-FF", "Audi", "A4", 6500, true));
            servis.dodajVozilo(new Motocikl("BG-303-CC", "Yamaha", "MT-07", 2800, 689));
            servis.dodajVozilo(new Motocikl("BG-404-DD", "Honda", "CB125R", 1800, 125));
            return servis;
        }
        // Učitavamo samo lokalnu datoteku koju je ova aplikacija napravila.
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(putanja))) {
            return (RentACar) in.readObject();
        }
    }

    public void sacuvaj(RentACar servis) throws IOException {
        Files.createDirectories(putanja.toAbsolutePath().getParent());
        Path temp = Files.createTempFile(putanja.toAbsolutePath().getParent(), "najam-", ".tmp");
        try {
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp))) {
                out.writeObject(servis);
            }
            try {
                Files.move(temp, putanja, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, putanja, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
