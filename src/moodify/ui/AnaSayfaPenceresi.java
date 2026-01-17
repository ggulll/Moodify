package moodify.ui;

import moodify.dao.LoglarDao;
import moodify.dao.ModDao;
import moodify.dao.RaporDao;
import moodify.dao.KullaniciDao;
import moodify.dao.PlaylistDao;
import moodify.model.Mod;
import moodify.util.Tema;
import moodify.ui.components.RoundedPanel;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AnaSayfaPenceresi extends JFrame {
  private final int kullaniciId;
  private final ModDao modDao = new ModDao();
  private final LoglarDao logDao = new LoglarDao();
  private final RaporDao raporDao = new RaporDao();
  private final PlaylistDao playlistDao = new PlaylistDao();
  private final KullaniciDao kullaniciDao = new KullaniciDao();
  private Mod seciliMod;

  public AnaSayfaPenceresi(int kullaniciId) {
    this.kullaniciId = kullaniciId;
    setTitle("Moodify");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    Tema.uygula(getRootPane());
    JPanel root = new JPanel(new BorderLayout());
    root.setBackground(Tema.ARKAPLAN);
    JPanel left = buildSidebar();
    JPanel center = buildCards();
    JPanel bottom = buildActions();
    root.add(left, BorderLayout.WEST);
    root.add(center, BorderLayout.CENTER);
    root.add(bottom, BorderLayout.SOUTH);
    setContentPane(root);
    Tema.uygulaTutarlıPencere(this, 0.78, 0.75);
    Tema.izleBoyut(this);
    Tema.makeResponsive(this);
  }

  private JPanel buildSidebar() {
    JPanel p = new JPanel();
    p.setPreferredSize(new Dimension(160, 0));
    p.setBackground(Tema.PANEL);
    p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
    JLabel logo = new JLabel("Moodify");
    logo.setForeground(Tema.VURGU);
    logo.setFont(Tema.H2);
    JButton home = new JButton("Ana Sayfa");
    JButton reports = new JButton("Raporlar");
    JButton playlists = new JButton("Çalma Listeleri");
    JButton songNotes = new JButton("Şarkı Notları");
    for (JButton b : new JButton[]{home, reports, playlists, songNotes}) {
      b.setHorizontalAlignment(SwingConstants.LEFT);
      Tema.ikincilButon(b);
      b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
    }
    p.add(Box.createVerticalStrut(12));
    p.add(logo);
    p.add(Box.createVerticalStrut(12));
    p.add(home);
    p.add(Box.createVerticalStrut(8));
    p.add(reports);
    p.add(Box.createVerticalStrut(8));
    p.add(playlists);
    p.add(Box.createVerticalStrut(8));
    p.add(songNotes);
    songNotes.addActionListener(e -> {
      try {
        new SarkiNotlariPenceresi(kullaniciId).setVisible(true);
      } catch (RuntimeException ex) {
        JOptionPane.showMessageDialog(this, "Şarkı notları açılamadı: " + ex.getMessage());
      }
    });
    playlists.addActionListener(e -> {
      try {
        new CalmaListeleriPenceresi(kullaniciId).setVisible(true);
      } catch (RuntimeException ex) {
        JOptionPane.showMessageDialog(this, "Çalma listeleri açılamadı: " + ex.getMessage());
      }
    });
    reports.addActionListener(e -> {
      try {
        new RaporlarPenceresi(kullaniciId).setVisible(true);
      } catch (RuntimeException ex) {
        JOptionPane.showMessageDialog(this, "Raporlar açılamadı: " + ex.getMessage());
      }
    });
    p.add(Box.createVerticalGlue());
    JButton userButton = new JButton("👤 " + kullaniciDao.adSoyadVeyaKullaniciAdi(kullaniciId));
    userButton.setHorizontalAlignment(SwingConstants.LEFT);
    Tema.ikincilButon(userButton);
    // Make it look a bit more prominent/distinct in the sidebar
    userButton.setFont(Tema.H2.deriveFont(14f)); 
    userButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
    userButton.addActionListener(e -> new ProfilPenceresi(kullaniciId).setVisible(true));
    p.add(userButton);
    return p;
  }

  private JPanel buildCards() {
    JPanel container = new JPanel(new GridLayout(0, 4, 16, 16));
    container.setBackground(Tema.ARKAPLAN);
    container.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
    List<Mod> modlar = modDao.liste();
    for (Mod m : modlar) {
      RoundedPanel card = new RoundedPanel();
      card.setLayout(new BorderLayout());
      JLabel icon = new JLabel(iconFor(m.ad), SwingConstants.CENTER);
      icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
      JLabel title = new JLabel(m.ad, SwingConstants.CENTER);
      title.setForeground(Tema.METIN);
      title.setFont(new Font("Segoe UI", Font.BOLD, 13));
      card.setPreferredSize(new Dimension(160, 140));
      card.add(icon, BorderLayout.CENTER);
      card.add(title, BorderLayout.SOUTH);
      card.addMouseListener(new java.awt.event.MouseAdapter() {
        public void mouseClicked(java.awt.event.MouseEvent e) {
          seciliMod = m;
          highlightSelection(container, card);
        }
      });
      container.add(card);
      if (seciliMod == null) { seciliMod = m; }
    }
    return container;
  }

  private JPanel buildActions() {
    JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 16));
    p.setBackground(Tema.ARKAPLAN);
    JButton saveAndPlaylist = new JButton("Mood Kaydet ve Playlist Oluştur");
    saveAndPlaylist.setPreferredSize(new Dimension(300, 42));
    Tema.birincilButon(saveAndPlaylist);
    saveAndPlaylist.addActionListener(e -> onSaveAndPlaylist());
    p.add(saveAndPlaylist);
    return p;
  }


  private String iconFor(String modAdi) {
    String a = modAdi.toLowerCase();
    if (a.contains("mutlu")) return "🙂";
    if (a.contains("hüz") || a.contains("üzg")) return "☹";
    if (a.contains("sakin")) return "〰";
    if (a.contains("enerjik")) return "⚡";
    return "😊";
  }

  private void highlightSelection(JPanel container, JPanel selected) {
    for (Component c : container.getComponents()) {
      if (c instanceof JPanel) ((JPanel) c).setBorder(Tema.vurguluCizgi());
    }
    selected.setBorder(BorderFactory.createCompoundBorder(
      BorderFactory.createLineBorder(Tema.VURGU, 3, true),
      BorderFactory.createEmptyBorder(8, 10, 8, 10)
    ));
  }

  private void onSaveAndPlaylist() {
    try {
      if (seciliMod == null) return;
      modDao.moodKaydet(kullaniciId, seciliMod.id);
      logDao.ekle(kullaniciId, "Mood seçildi");
      int n = playlistDao.olusturModIcinAdli(kullaniciId, seciliMod.id, seciliMod.ad);
      if (n > 0) logDao.ekle(kullaniciId, n + " playlist oluşturuldu");
      new CalmaListeleriPenceresi(kullaniciId, seciliMod.id).setVisible(true);
    } catch (RuntimeException ex) {
      JOptionPane.showMessageDialog(this, "Playlist oluşturma başarısız: " + ex.getMessage());
    }
  }

  private void onShowReport() {
    boolean ok = raporDao.haftalikRaporOlustur(kullaniciId);
    if (ok) JOptionPane.showMessageDialog(this, "Haftalık rapor oluşturuldu");
    else JOptionPane.showMessageDialog(this, "Son 7 güne ait kayıt yok");
  }

  private void onGenerateAll() {
    try {
      int n = playlistDao.olusturEksikMoodPlaylistleri(kullaniciId);
      if (n > 0) JOptionPane.showMessageDialog(this, n + " playlist oluşturuldu");
      else JOptionPane.showMessageDialog(this, "Oluşturulacak yeni playlist yok");
      new CalmaListeleriPenceresi(kullaniciId).setVisible(true);
    } catch (RuntimeException ex) {
      JOptionPane.showMessageDialog(this, "Playlistler oluşturulamadı: " + ex.getMessage());
    }
  }
}
