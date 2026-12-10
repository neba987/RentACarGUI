# RentACarGUI – Rent a Car aplikacija

**Verzija: 1.0.0**

Projekat iz predmeta Objektno orijentisano programiranje, izrađen u programskom jeziku Java u okruženju Eclipse. Aplikacija koristi Java Swing za grafički interfejs i omogućava upravljanje voznim parkom i iznajmljivanje automobila i motocikala.

## Funkcionalnosti

- Pregled, dodavanje, izmena i brisanje slobodnih vozila.
- Pretraga po registraciji, marki, modelu, tipu i klijentu; više reči može biti uneto bilo kojim redosledom, nezavisno od velikih i malih slova.
- Filtriranje po tipu vozila i statusu dostupnosti.
- Iznajmljivanje i vraćanje vozila, automatski obračun cene i ukupne zarade.
- Validacija registracije, imena klijenta, telefona i ostalih podataka.
- Istorija najma i automatsko lokalno čuvanje podataka.

## Pokretanje u Eclipse-u

1. Instalirati Eclipse IDE for Java Developers i JDK 8 ili noviji (preporučeno JDK 17 ili 21).
2. Na GitHub-u izabrati Code → Download ZIP i raspakovati arhivu.
3. U Eclipse-u izabrati File → Import → General → Existing Projects into Workspace → Next.
4. Izabrati Select root directory, pronaći raspakovani folder koji sadrži `.project`, označiti `RentACarGUI` i kliknuti Finish.
5. Otvoriti `src/rentacar/Main.java`, desni klik → Run As → Java Application.

Nisu potrebne dodatne biblioteke, baza podataka ni internet konekcija. Ako Eclipse već ima projekat istog naziva, treba koristiti postojeći projekat sa ažuriranim fajlovima ili novi workspace.

## Obračun cene

- Automobil sa automatskim menjačem: doplata 500 RSD po danu.
- Motocikl sa više od 500 cm³: doplata 300 RSD po danu.
- Najam na sedam ili više dana: popust od 10% na ukupnu cenu.
- Primer: 3.500 RSD po danu × 7 dana × 0,90 = 22.050 RSD.
- Zarada se evidentira prilikom iznajmljivanja; vraćanje vozila ne menja već evidentiranu cenu.

## Primena OOP principa

| Princip | Realizacija |
| --- | --- |
| Enkapsulacija | Privatni atributi, getteri, setteri i validacija u klasama `Vozilo`, `Klijent` i naslednicima. |
| Nasleđivanje | `Automobil` i `Motocikl` nasleđuju klasu `Vozilo`. |
| Polimorfizam | `@Override` metoda `izracunajCenu(int brojDana)`; poziv preko reference tipa `Vozilo` u klasi `RentACar`. |
| Apstrakcija | Apstraktna klasa `Vozilo` i interfejs `Iznajmljivanje`. |
| Kolekcije | `ArrayList<Vozilo>` i `ArrayList<EvidencijaNajma>` u klasi `RentACar`. |

## Struktura projekta

Izvorni kod se nalazi u paketu `rentacar`, u folderu `src`.

| Klasa / interfejs | Namena |
| --- | --- |
| `Vozilo` | Zajednički podaci i ponašanje vozila. |
| `Automobil` | Podaci o menjaču i obračun cene automobila. |
| `Motocikl` | Kubikaža i obračun cene motocikla. |
| `Klijent` | Podaci i validacija klijenta. |
| `Iznajmljivanje` | Interfejs za iznajmljivanje, vraćanje i dostupnost. |
| `RentACar` | Kolekcije, pretraga, upravljanje vozilima i najmovima. |
| `EvidencijaNajma` | Podaci o aktivnim i završenim najmovima. |
| `SkladistePodataka` | Lokalno učitavanje i čuvanje podataka. |
| `GlavniProzor` | Grafički interfejs i korisničke akcije. |
| `Main` | Pokretanje aplikacije. |

## Čuvanje podataka

Podaci se čuvaju u datoteci `.rentacar-gui/podaci.dat` unutar korisničkog home direktorijuma. Pri prvom pokretanju aplikacija učitava šest primera vozila. Za resetovanje demonstracionih podataka zatvoriti aplikaciju i preimenovati datoteku uz pravljenje rezervne kopije. Ne učitavati datoteke iz nepoznatih izvora. Aplikacija je namenjena jednom lokalnom korisniku.

## GitHub

Repozitorijum sadrži izvorni kod i Eclipse konfiguraciju. Generisani `.class` fajlovi i folder `bin/` isključeni su pomoću `.gitignore` fajla. Lokalni podaci korisnika ne postavljaju se na GitHub.
