package rentacar;

import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;

// Grafički sloj: prikazuje podatke i poziva poslovne metode klase RentACar.
public class GlavniProzor extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final Color POZADINA = new Color(239, 243, 249);
    private static final Color TAMNA = new Color(20, 38, 63);
    private static final Color PLAVA = new Color(28, 99, 203);
    private static final Color SIVA = new Color(91, 106, 125);
    private static final Color ZELENA = new Color(20, 117, 77);
    private static final DateTimeFormatter DATUM = DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm");
    private final RentACar servis;
    private final SkladistePodataka skladiste;
    private final JTextField pretraga = new JTextField(20);
    private final JComboBox<String> tipFilter = new JComboBox<>(new String[]{"Svi tipovi", "Automobili", "Motocikli"});
    private final JComboBox<String> statusFilter = new JComboBox<>(new String[]{"Svi statusi", "Dostupno", "Iznajmljeno"});
    private final DefaultTableModel modelVozila = model(new String[]{"Registracija", "Vozilo", "Tip", "Specifikacija", "Cena / dan", "Status", "Klijent"});
    private final DefaultTableModel modelNajma = model(new String[]{"Datum najma", "Registracija", "Vozilo", "Klijent", "Telefon", "Dana", "Ukupna cena", "Vraćeno"});
    private final JTable tabela = new JTable(modelVozila);
    private final JTable istorija = new JTable(modelNajma);
    private final JLabel brojVozila = new JLabel();
    private final JLabel brojDostupnih = new JLabel();
    private final JLabel brojIznajmljenih = new JLabel();
    private final JLabel zarada = new JLabel();
    private final JLabel poruka = new JLabel("Spremno za rad.");
    private final JLabel brojRezultata = new JLabel();
    private final JLabel detalji = new JLabel("Izaberite vozilo iz tabele.");
    private final JButton iznajmi = dugme("Iznajmi vozilo", PLAVA);
    private final JButton vrati = dugme("Vrati vozilo", ZELENA);
    private final JButton izmeni = dugme("Izmeni", null);
    private final JButton obrisi = dugme("Obriši", null);
    private boolean nesacuvano;

    public GlavniProzor(RentACar servis, SkladistePodataka skladiste) {
        super("Rent a Car | Upravljanje voznim parkom");
        this.servis = servis;
        this.skladiste = skladiste;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                if (!nesacuvano || sacuvaj() || JOptionPane.showConfirmDialog(GlavniProzor.this,
                        "Izmene nisu sačuvane. Ipak zatvoriti aplikaciju?", "Upozorenje", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) dispose();
            }
        });
        setMinimumSize(new Dimension(980, 680));
        setSize(1200, 820);
        setLocationRelativeTo(null);
        setContentPane(napraviSadrzaj());
        poveziDogadjaje();
        osvezi();
    }

    private JPanel napraviSadrzaj() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(POZADINA);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(TAMNA);
        header.setBorder(new EmptyBorder(14, 28, 14, 28));
        JPanel naslovi = new JPanel(new GridLayout(2, 1, 0, 4));
        naslovi.setOpaque(false);
        JLabel naziv = label("RENT A CAR", 26, Font.BOLD, Color.WHITE);
        naslovi.add(naziv);
        naslovi.add(label("Upravljanje voznim parkom i iznajmljivanjem", 13, Font.PLAIN, new Color(182, 202, 227)));
        header.add(naslovi, BorderLayout.WEST);
        header.add(label("LOKALNA EVIDENCIJA  /  RSD", 12, Font.BOLD, new Color(182, 202, 227)), BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(20, 24, 12, 24));
        JPanel statistika = new JPanel(new GridLayout(1, 4, 14, 0));
        statistika.setOpaque(false);
        statistika.add(kartica("Ukupno vozila", brojVozila, TAMNA));
        statistika.add(kartica("Dostupna vozila", brojDostupnih, ZELENA));
        statistika.add(kartica("Iznajmljena vozila", brojIznajmljenih, PLAVA));
        statistika.add(kartica("Ukupna zarada (RSD)", zarada, TAMNA));
        body.add(statistika, BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 14));
        tabs.addTab("Vozni park", panelVozila());
        tabs.addTab("Istorija iznajmljivanja", panelIstorije());
        body.add(tabs, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);
        poruka.setBorder(new EmptyBorder(9, 25, 12, 25));
        poruka.setForeground(SIVA);
        root.add(poruka, BorderLayout.SOUTH);
        return root;
    }

    private JPanel panelVozila() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(18, 18, 16, 18));
        JPanel top = new JPanel(new BorderLayout(8, 12));
        top.setOpaque(false);
        JPanel titleRow = new JPanel(new BorderLayout()); titleRow.setOpaque(false);
        titleRow.add(label("Vozni park", 21, Font.BOLD, TAMNA), BorderLayout.WEST);
        JButton dodaj = dugme("+ Dodaj vozilo", PLAVA);
        dodaj.addActionListener(e -> formaVozila(null));
        titleRow.add(dodaj, BorderLayout.EAST);
        top.add(titleRow, BorderLayout.NORTH);
        JPanel filteri = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0)); filteri.setOpaque(false);
        filteri.add(label("Pretraga:", 13, Font.PLAIN, SIVA)); filteri.add(pretraga);
        filteri.add(tipFilter); filteri.add(statusFilter);
        JButton reset = dugme("Poništi filtere", null);
        reset.addActionListener(e -> { pretraga.setText(""); tipFilter.setSelectedIndex(0); statusFilter.setSelectedIndex(0); });
        filteri.add(reset);
        top.add(filteri, BorderLayout.CENTER);
        panel.add(top, BorderLayout.NORTH);
        pripremiTabelu(tabela);
        tabela.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t,v,selected,focus,row,col);
                setBorder(new EmptyBorder(0,9,0,5));
                if (!selected) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(246,249,253));
                    setForeground(col == 5 ? ("Dostupno".equals(v) ? ZELENA : new Color(174,91,22)) : TAMNA);
                }
                setFont(t.getFont().deriveFont(col == 5 ? Font.BOLD : Font.PLAIN));
                return this;
            }
        });
        int[] widths = {110,165,85,105,105,105,150};
        for(int i=0;i<widths.length;i++) tabela.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        panel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        JPanel donji = new JPanel(new BorderLayout(0, 10)); donji.setOpaque(false);
        JPanel info = new JPanel(new BorderLayout()); info.setOpaque(false);
        detalji.setForeground(TAMNA); brojRezultata.setForeground(SIVA);
        info.add(detalji, BorderLayout.CENTER); info.add(brojRezultata, BorderLayout.EAST);
        donji.add(info, BorderLayout.NORTH);
        JPanel akcije = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); akcije.setOpaque(false);
        akcije.add(iznajmi); akcije.add(vrati); akcije.add(izmeni); akcije.add(obrisi);
        donji.add(akcije, BorderLayout.SOUTH);
        panel.add(donji, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel panelIstorije() {
        JPanel p = new JPanel(new BorderLayout(0,12)); p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(18,18,18,18));
        p.add(label("Svi ugovoreni najmovi", 21, Font.BOLD, TAMNA), BorderLayout.NORTH);
        pripremiTabelu(istorija);
        int[] widths = {140,100,145,125,115,55,100,140};
        for (int i=0;i<widths.length;i++) istorija.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        p.add(new JScrollPane(istorija), BorderLayout.CENTER);
        p.add(label("Zarada se evidentira pri iznajmljivanju. Vraćeni najmovi ostaju u istoriji.", 13, Font.PLAIN, SIVA), BorderLayout.SOUTH);
        return p;
    }

    private static DefaultTableModel model(String[] kolone) {
        return new DefaultTableModel(kolone, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int row,int column) { return false; }
        };
    }
    private static JLabel label(String tekst, int velicina, int stil, Color boja) {
        JLabel l = new JLabel(tekst); l.setFont(new Font("SansSerif",stil,velicina)); l.setForeground(boja); return l;
    }
    private static JPanel kartica(String naziv, JLabel vrednost, Color boja) {
        JPanel p = new JPanel(new BorderLayout(0,8)); p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(3,0,0,0,boja),new EmptyBorder(13,16,15,16)));
        p.add(label(naziv,13,Font.PLAIN,SIVA), BorderLayout.NORTH);
        vrednost.setFont(new Font("SansSerif",Font.BOLD,25)); vrednost.setForeground(boja);
        p.add(vrednost,BorderLayout.CENTER); return p;
    }
    private static JButton dugme(String tekst, Color boja) {
        JButton b = new JButton(tekst); b.setFont(new Font("SansSerif",Font.BOLD,13));
        b.setMargin(new Insets(8,15,8,15)); b.setFocusPainted(false);
        if (boja != null) { b.setBackground(boja); b.setForeground(Color.WHITE); }
        return b;
    }
    private static void pripremiTabelu(JTable t) {
        t.setRowHeight(32); t.setFont(new Font("SansSerif",Font.PLAIN,13));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFillsViewportHeight(true); t.setShowGrid(false);
        t.setSelectionBackground(new Color(211,230,255)); t.setSelectionForeground(TAMNA);
        t.getTableHeader().setFont(new Font("SansSerif",Font.BOLD,12));
        t.getTableHeader().setReorderingAllowed(false); t.getTableHeader().setPreferredSize(new Dimension(0,36));
    }
    private static String novac(double iznos) {
        NumberFormat nf = NumberFormat.getNumberInstance(new Locale("sr","RS"));
        nf.setMinimumFractionDigits(2); nf.setMaximumFractionDigits(2); return nf.format(iznos);
    }
    private void poveziDogadjaje() {
        pretraga.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { osveziTabelu(); }
            public void removeUpdate(DocumentEvent e) { osveziTabelu(); }
            public void changedUpdate(DocumentEvent e) { osveziTabelu(); }
        });
        tipFilter.addActionListener(e -> osveziTabelu()); statusFilter.addActionListener(e -> osveziTabelu());
        tabela.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) osveziIzbor(); });
        iznajmi.addActionListener(e -> formaNajma());
        vrati.addActionListener(e -> vracanje());
        izmeni.addActionListener(e -> { Vozilo v = izabranoVozilo(); if(v != null) formaVozila(v); });
        obrisi.addActionListener(e -> brisanje());
    }
    private Vozilo izabranoVozilo() {
        int red = tabela.getSelectedRow();
        return red < 0 ? null : servis.pronadjiVozilo((String) modelVozila.getValueAt(tabela.convertRowIndexToModel(red), 0));
    }
    private void osveziIzbor() {
        Vozilo v = izabranoVozilo(); boolean dostupan = v != null && v.jeDostupno();
        iznajmi.setEnabled(dostupan); izmeni.setEnabled(dostupan); obrisi.setEnabled(dostupan); vrati.setEnabled(v != null && !dostupan);
        if (v == null) detalji.setText("Izaberite vozilo iz tabele.");
        else if (dostupan) detalji.setText(v.getMarka()+" "+v.getModel()+"  |  "+novac(v.izracunajCenu(1))+" RSD / dan");
        else {
            EvidencijaNajma n = servis.getAktivniNajam(v.getRegistracija());
            detalji.setText(n == null ? "Vozilo je iznajmljeno." : "Klijent: "+n.getKlijent()+"  |  "+n.getBrojDana()+" dana  |  "+novac(n.getCena())+" RSD");
        }
    }
    private void osveziTabelu() {
        modelVozila.setRowCount(0);
        String q = pretraga.getText().trim().toLowerCase(Locale.ROOT);
        for (Vozilo v : servis.getVozila()) {
            boolean auto = v instanceof Automobil;
            String tip = auto ? "Automobil" : "Motocikl";
            String klijent = v.jeDostupno() ? "—" : v.getTrenutniKlijent().getImePrezime();
            String tekst = (v.getRegistracija()+" "+v.getMarka()+" "+v.getModel()+" "+tip+" "+klijent).toLowerCase(Locale.ROOT);
            if (!tekst.contains(q)) continue;
            if (tipFilter.getSelectedIndex()==1 && !auto || tipFilter.getSelectedIndex()==2 && auto) continue;
            if (statusFilter.getSelectedIndex()==1 && !v.jeDostupno() || statusFilter.getSelectedIndex()==2 && v.jeDostupno()) continue;
            String spec = auto ? (((Automobil)v).isAutomatik() ? "Automatik" : "Manuelni") : ((Motocikl)v).getKubikaza()+" cm³";
            // Poziv preko promenljive roditeljskog tipa (polimorfizam).
            modelVozila.addRow(new Object[]{v.getRegistracija(),v.getMarka()+" "+v.getModel(),tip,spec,novac(v.izracunajCenu(1)),v.jeDostupno()?"Dostupno":"Iznajmljeno",klijent});
        }
        brojRezultata.setText("Prikazano: "+modelVozila.getRowCount());
        osveziIzbor();
    }
    private void osvezi() {
        int ukupno = servis.getVozila().size(), slobodno = servis.getBrojDostupnih();
        brojVozila.setText(String.valueOf(ukupno)); brojDostupnih.setText(String.valueOf(slobodno));
        brojIznajmljenih.setText(String.valueOf(ukupno-slobodno)); zarada.setText(novac(servis.getUkupnaZarada()));
        osveziTabelu(); modelNajma.setRowCount(0);
        java.util.ArrayList<EvidencijaNajma> zapisi = servis.getIstorija();
        for (int i=zapisi.size()-1;i>=0;i--) {
            EvidencijaNajma n=zapisi.get(i);
            modelNajma.addRow(new Object[]{n.getDatum().format(DATUM),n.getRegistracija(),n.getNazivVozila(),n.getKlijent(),n.getTelefon(),n.getBrojDana(),novac(n.getCena()),n.jeAktivan()?"Aktivan najam":n.getDatumVracanja().format(DATUM)});
        }
    }
    private boolean sacuvaj() {
        try { skladiste.sacuvaj(servis); nesacuvano=false; return true; }
        catch (IOException e) { nesacuvano=true; greska("Podaci nisu sačuvani: "+e.getMessage()); return false; }
    }
    private void promena(String tekst) { osvezi(); poruka.setText(sacuvaj() ? tekst+"  |  Podaci sačuvani." : tekst+"  |  Izmene nisu sačuvane!"); }
    private void greska(String tekst) { JOptionPane.showMessageDialog(this,tekst,"Greška",JOptionPane.ERROR_MESSAGE); }
    private static JPanel forma() { JPanel p=new JPanel(new GridLayout(0,2,10,10)); p.setBorder(new EmptyBorder(8,4,8,4)); return p; }
    private static void polje(JPanel p,String naslov,Component c) { p.add(new JLabel(naslov)); p.add(c); }

    private void formaVozila(Vozilo staro) {
        JPanel p=forma();
        JComboBox<String> tip=new JComboBox<>(new String[]{"Automobil","Motocikl"});
        JTextField reg=new JTextField(16), marka=new JTextField(), model=new JTextField(), cena=new JTextField();
        JCheckBox automatik=new JCheckBox("Automatski menjač"); JTextField kubikaza=new JTextField("125");
        JLabel dodatno=new JLabel("Menjač:"); JPanel izbor=new JPanel(new CardLayout()); izbor.add(automatik,"auto"); izbor.add(kubikaza,"moto");
        tip.addActionListener(e -> { boolean auto=tip.getSelectedIndex()==0; dodatno.setText(auto?"Menjač:":"Kubikaža (cm³):"); ((CardLayout)izbor.getLayout()).show(izbor,auto?"auto":"moto"); });
        polje(p,"Tip vozila:",tip); polje(p,"Registracija:",reg); polje(p,"Marka:",marka); polje(p,"Model:",model); polje(p,"Osnovna cena / dan (RSD):",cena); p.add(dodatno); p.add(izbor);
        if(staro!=null) { reg.setText(staro.getRegistracija()); reg.setEditable(false); marka.setText(staro.getMarka()); model.setText(staro.getModel()); cena.setText(String.valueOf(staro.getCenaPoDanu())); tip.setSelectedIndex(staro instanceof Automobil?0:1); if(staro instanceof Automobil) automatik.setSelected(((Automobil)staro).isAutomatik()); else kubikaza.setText(String.valueOf(((Motocikl)staro).getKubikaza())); }
        while(JOptionPane.showConfirmDialog(this,p,staro==null?"Dodavanje vozila":"Izmena vozila",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION) {
            try {
                double iznos=Double.parseDouble(cena.getText().trim().replace(',','.'));
                Vozilo v=tip.getSelectedIndex()==0 ? new Automobil(reg.getText(),marka.getText(),model.getText(),iznos,automatik.isSelected()) : new Motocikl(reg.getText(),marka.getText(),model.getText(),iznos,Integer.parseInt(kubikaza.getText().trim()));
                if(staro==null) servis.dodajVozilo(v); else servis.izmeniVozilo(staro.getRegistracija(),v);
                promena(staro==null?"Vozilo je dodato.":"Vozilo je izmenjeno."); return;
            } catch(NumberFormatException e) { greska("Unesite ispravnu cenu i kubikažu (za motocikl)."); }
              catch(IllegalArgumentException | IllegalStateException e) { greska(e.getMessage()); }
        }
    }
    private void formaNajma() {
        Vozilo v=izabranoVozilo(); if(v==null || !v.jeDostupno()) return;
        JPanel p=forma(); JTextField ime=new JTextField(20), telefon=new JTextField();
        JSpinner dani=new JSpinner(new SpinnerNumberModel(1,1,365,1));
        JLabel iznos=label(novac(v.izracunajCenu(1))+" RSD",16,Font.BOLD,ZELENA);
        dani.addChangeListener(e -> iznos.setText(novac(v.izracunajCenu((Integer)dani.getValue()))+" RSD"));
        polje(p,"Vozilo:",new JLabel(v.getMarka()+" "+v.getModel())); polje(p,"Ime i prezime:",ime); polje(p,"Telefon:",telefon); polje(p,"Broj dana:",dani); polje(p,"Ukupna cena:",iznos);
        while(JOptionPane.showConfirmDialog(this,p,"Iznajmljivanje: "+v.getRegistracija(),JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION) {
            try { dani.commitEdit(); int brojDana=(Integer)dani.getValue(); if(brojDana<1 || brojDana>365) throw new IllegalArgumentException("Unesite broj dana od 1 do 365."); double ukupno=servis.iznajmiVozilo(v.getRegistracija(),new Klijent(ime.getText(),telefon.getText()),brojDana); promena("Najam evidentiran. Cena: "+novac(ukupno)+" RSD."); return; }
            catch(java.text.ParseException e) { greska("Unesite broj dana od 1 do 365."); }
            catch(IllegalArgumentException | IllegalStateException e) { greska(e.getMessage()); }
        }
    }
    private void vracanje() {
        Vozilo v=izabranoVozilo(); if(v==null) return;
        if(JOptionPane.showConfirmDialog(this,"Potvrdite vraćanje vozila "+v.getRegistracija()+"?","Vraćanje vozila",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
            try { servis.vratiVozilo(v.getRegistracija()); promena("Vozilo je vraćeno."); } catch(IllegalArgumentException | IllegalStateException e) { greska(e.getMessage()); }
        }
    }
    private void brisanje() {
        Vozilo v=izabranoVozilo(); if(v==null) return;
        if(JOptionPane.showConfirmDialog(this,"Obrisati vozilo "+v.getRegistracija()+"? Istorija najma ostaje sačuvana.","Brisanje vozila",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
            try { servis.obrisiVozilo(v.getRegistracija()); promena("Vozilo je obrisano."); } catch(IllegalArgumentException | IllegalStateException e) { greska(e.getMessage()); }
        }
    }
}
