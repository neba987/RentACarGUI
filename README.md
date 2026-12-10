# Rent a Car — grafička Java aplikacija

Projekat iz predmeta Objektno orijentisano programiranje. Aplikacija omogućava upravljanje voznim parkom, iznajmljivanje i vraćanje automobila i motocikala, pretragu, filtriranje, izmenu i brisanje slobodnih vozila, pregled istorije najma i ukupne zarade.

## Pokretanje u Eclipse-u

1. Potrebni su Eclipse IDE for Java Developers i JDK 8 ili noviji (preporučeno JDK 17 ili 21).
2. File → Import → General → Existing Projects into Workspace → Next.
3. Select archive file → Browse → izaberite RentACarGUI-Eclipse.zip.
4. Obeležite RentACarGUI i kliknite Finish.
5. Otvorite src/rentacar/Main.java, desni klik → Run As → Java Application.

Koristi se Java Swing, koji dolazi sa JDK-om. Nema dodatnih biblioteka, baze podataka ili internet konekcije.

## Korišćenje

- Na kartici Vozni park izaberite red u tabeli, pa kliknite Iznajmi vozilo, Vrati vozilo, Izmeni ili Obriši. Dugmad zavise od statusa vozila.
- Dodaj vozilo otvara formu za automobil ili motocikl. Registracija mora biti jedinstvena.
- Najam zahteva ime i prezime, telefon i broj dana (1–365). Cena se računa automatski.
- Automatik ima doplatu 500 RSD dnevno, motocikl preko 500 cm³ ima doplatu 300 RSD dnevno.
- Zarada se evidentira prilikom iznajmljivanja; vraćanje vozila ne menja prethodno evidentirani iznos.
- Istorija iznajmljivanja prikazuje aktivne i završene najmove.
- Podaci se automatski čuvaju u lokalnoj datoteci `.rentacar-gui/podaci.dat` unutar korisničkog home direktorijuma. Pri prvom pokretanju aplikacija učitava šest primera vozila. Za resetovanje demonstracionih podataka zatvorite aplikaciju i preimenujte tu datoteku (ili napravite rezervnu kopiju). Ne učitavajte datoteke iz nepoznatih izvora. Aplikacija je namenjena jednom lokalnom korisniku, ne paralelnom radu više instanci.

## OOP

- `Vozilo`: apstraktna klasa, privatni atributi, validacija, apstraktna metoda `izracunajCenu`.
- `Automobil`, `Motocikl`: naslednici, `@Override` različit obračun cene.
- `Iznajmljivanje`: interfejs koji definiše operacije iznajmljivanja, vraćanja i provere dostupnosti.
- `Klijent`: privatni podaci sa proverama ispravnosti.
- `RentACar`: `ArrayList<Vozilo>` i `ArrayList<EvidencijaNajma>`, poslovna logika; polimorfni poziv `vozilo.izracunajCenu(...)`.
- `EvidencijaNajma`: istorija najma i vraćanja.
- `SkladistePodataka`: lokalno učitavanje i čuvanje objekata.
- `GlavniProzor`: Swing komponente i događaji.
- `Main`: pokretanje aplikacije.

## GitHub

Repozitorijum treba da bude javan. `.gitignore` isključuje generisane `.class` fajlove i `bin/`. Verzije projekta evidentirati smislenim commit-ovima tokom stvarnog rada.
