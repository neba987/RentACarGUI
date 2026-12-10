package rentacar;

import java.nio.file.Paths;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception e) {
                // Ako Nimbus nije dostupan, koristimo podrazumevani izgled.
            }
            try {
                SkladistePodataka skladiste = new SkladistePodataka(
                    Paths.get(System.getProperty("user.home"), ".rentacar-gui", "podaci.dat"));
                RentACar servis = skladiste.ucitaj();
                skladiste.sacuvaj(servis);
                new GlavniProzor(servis, skladiste).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Podaci se ne mogu otvoriti ili sačuvati:\n" + e.getMessage(),
                        "Greška", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
