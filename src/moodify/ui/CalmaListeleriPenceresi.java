package moodify.ui;

import moodify.dao.PlaylistDao;
import moodify.dao.ModDao;
import moodify.model.Playlist;
import moodify.model.Mod;
import moodify.util.Tema;
import moodify.ui.components.ModernButton;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CalmaListeleriPenceresi extends JFrame {
  private final int kullaniciId;
  private final Integer modIdFilter;
  private final PlaylistDao dao = new PlaylistDao();
  private final ModDao modDao = new ModDao();
  private final DefaultListModel<Playlist> playlistsModel = new DefaultListModel<>();
  private JPanel gridRef;

  public CalmaListeleriPenceresi(int kullaniciId) {
    this.kullaniciId = kullaniciId;
    this.modIdFilter = null;
    setTitle("Çalma Listeleri");
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    Tema.uygula(getRootPane());
    JPanel root = new JPanel(new BorderLayout());
    root.setBackground(Tema.ARKAPLAN);
    JPanel top = new JPanel(new BorderLayout());
    top.setBackground(Tema.ARKAPLAN);
    JLabel title = new JLabel("Çalma Listeleri");
    title.setForeground(Tema.METIN);
    title.setFont(Tema.H1);
    JButton add = new JButton("Yeni Çalma Listesi Oluştur");
    Tema.birincilButon(add);
    top.add(title, BorderLayout.WEST);
    top.add(add, BorderLayout.EAST);
    root.add(top, BorderLayout.NORTH);

    JPanel grid = new JPanel(new GridLayout(0, 4, 16, 16));
    grid.setBackground(Tema.ARKAPLAN);
    this.gridRef = grid;
    JScrollPane sc = new JScrollPane(grid);
    sc.getVerticalScrollBar().setUnitIncrement(16);
    root.add(sc, BorderLayout.CENTER);
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 16));
    actions.setBackground(Tema.ARKAPLAN);
    ModernButton btnBack = new ModernButton("Ana Sayfaya Dön");
    Tema.birincilButon(btnBack);
    actions.add(btnBack);
    root.add(actions, BorderLayout.SOUTH);
    setContentPane(root);
    loadPlaylists(grid);
    Tema.uygulaTutarlıPencere(this, 0.6, 0.6);
    Tema.izleBoyut(this);
    Tema.makeResponsive(this);
    add.addActionListener(e -> showCreateDialog());
    btnBack.addActionListener(e -> {
      for (java.awt.Frame f : java.awt.Frame.getFrames()) {
        if (f instanceof AnaSayfaPenceresi) {
          f.toFront();
          dispose();
          return;
        }
      }
      dispose();
      new AnaSayfaPenceresi(kullaniciId).setVisible(true);
    });
  }

  public CalmaListeleriPenceresi(int kullaniciId, int modId) {
    this.kullaniciId = kullaniciId;
    this.modIdFilter = modId;
    setTitle("Çalma Listeleri");
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    Tema.uygula(getRootPane());
    JPanel root = new JPanel(new BorderLayout());
    root.setBackground(Tema.ARKAPLAN);
    JPanel top = new JPanel(new BorderLayout());
    top.setBackground(Tema.ARKAPLAN);
    JLabel title = new JLabel("Çalma Listeleri");
    title.setForeground(Tema.METIN);
    title.setFont(Tema.H1);
    JButton add = new JButton("Yeni Çalma Listesi Oluştur");
    Tema.birincilButon(add);
    top.add(title, BorderLayout.WEST);
    top.add(add, BorderLayout.EAST);
    root.add(top, BorderLayout.NORTH);

    JPanel grid = new JPanel(new GridLayout(0, 4, 16, 16));
    grid.setBackground(Tema.ARKAPLAN);
    this.gridRef = grid;
    JScrollPane sc = new JScrollPane(grid);
    sc.getVerticalScrollBar().setUnitIncrement(16);
    root.add(sc, BorderLayout.CENTER);
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 16));
    actions.setBackground(Tema.ARKAPLAN);
    ModernButton btnBack = new ModernButton("Ana Sayfaya Dön");
    Tema.birincilButon(btnBack);
    actions.add(btnBack);
    root.add(actions, BorderLayout.SOUTH);
    setContentPane(root);
    loadPlaylists(grid);
    Tema.uygulaTutarlıPencere(this, 0.6, 0.6);
    Tema.izleBoyut(this);
    add.addActionListener(e -> showCreateDialog());
    btnBack.addActionListener(e -> {
      for (java.awt.Frame f : java.awt.Frame.getFrames()) {
        if (f instanceof AnaSayfaPenceresi) {
          f.toFront();
          dispose();
          return;
        }
      }
      dispose();
      new AnaSayfaPenceresi(kullaniciId).setVisible(true);
    });
  }

  private void loadPlaylists(JPanel grid) {
    try {
      playlistsModel.clear();
      grid.removeAll();
      List<Playlist> pls = modIdFilter == null ? dao.kullaniciListeleri(kullaniciId) : dao.kullaniciListeleriModda(kullaniciId, modIdFilter);
      for (Playlist p : pls) {
        playlistsModel.addElement(p);
        JPanel card = new moodify.ui.components.RoundedPanel();
        card.setLayout(new BorderLayout());
        JLabel cover = new JLabel(iconFor(p), SwingConstants.CENTER);
        cover.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        JLabel name = new JLabel(p.ad, SwingConstants.CENTER);
        name.setForeground(Tema.METIN);
        name.setFont(new Font("Segoe UI", Font.BOLD, 14));
        card.add(cover, BorderLayout.CENTER);
        card.add(name, BorderLayout.SOUTH);
        card.addMouseListener(new java.awt.event.MouseAdapter(){
          public void mouseClicked(java.awt.event.MouseEvent e){
            try {
              showSongsDialog(p);
            } catch (RuntimeException ex) {
              JOptionPane.showMessageDialog(CalmaListeleriPenceresi.this, "Şarkılar açılamadı: " + ex.getMessage());
            }
          }
        });
        grid.add(card);
      }
      grid.revalidate();
      grid.repaint();
    } catch (RuntimeException ex) {
      JOptionPane.showMessageDialog(this, "Çalma listeleri yüklenemedi: " + ex.getMessage());
    }
  }

  private void showSongsDialog(Playlist p) {
    DefaultListModel<String> model = new DefaultListModel<>();
    java.util.List<Object[]> kayitlar = dao.playlistSarkiKayitlari(p.id);
    for (Object[] r : kayitlar) model.addElement((String) r[1] + " — " + (String) r[2]);
    JList<String> list = new JList<>(model);
    list.setForeground(Tema.METIN);
    list.setBackground(Tema.PANEL);
    list.setFont(Tema.GOVDE);
    
    JScrollPane sp = new JScrollPane(list);
    sp.setPreferredSize(new Dimension(480, 320));
    sp.getViewport().setBackground(Tema.PANEL);
    JDialog dlg = new JDialog(this, p.ad, true);
    Tema.uygula(dlg.getRootPane());
    JPanel root = new JPanel(new BorderLayout(12,12));
    root.setBackground(Tema.ARKAPLAN);
    root.add(sp, BorderLayout.CENTER);
    JButton remove = new JButton("Seçili Şarkıyı Kaldır");
    JButton delete = new JButton("Listeyi Sil");
    JButton close = new JButton("Kapat");
    Tema.ikincilButon(remove);
    Tema.ikincilButon(delete);
    delete.setForeground(new Color(220, 53, 69)); // Red color for danger
    Tema.birincilButon(close);
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
    actions.setBackground(Tema.ARKAPLAN);
    actions.add(delete);
    actions.add(remove);
    actions.add(close);
    root.add(actions, BorderLayout.SOUTH);

    list.addMouseListener(new java.awt.event.MouseAdapter() {
      public void mouseClicked(java.awt.event.MouseEvent e) {
        if (e.getClickCount() == 2) {
          int index = list.locationToIndex(e.getPoint());
          if (index >= 0) {
             Object[] data = kayitlar.get(index);
             int sarkiId = (Integer) data[0];
             String sarkiAdi = (String) data[1];
             new SarkiEtkilesimDiyalogu(dlg, kullaniciId, sarkiId, sarkiAdi, null).setVisible(true);
          }
        }
      }
    });

    delete.addActionListener(e -> {
      int confirm = JOptionPane.showConfirmDialog(dlg, 
          "'" + p.ad + "' çalma listesini silmek istediğinize emin misiniz?", 
          "Listeyi Sil", 
          JOptionPane.YES_NO_OPTION,
          JOptionPane.WARNING_MESSAGE);
      if (confirm == JOptionPane.YES_OPTION) {
        try {
          dao.playlistSil(p.id);
          JOptionPane.showMessageDialog(this, "Çalma listesi silindi.");
          dlg.dispose();
          loadPlaylists(gridRef);
        } catch (RuntimeException ex) {
          JOptionPane.showMessageDialog(dlg, "Silme işlemi başarısız: " + ex.getMessage());
        }
      }
    });
    remove.addActionListener(e -> {
      int idx = list.getSelectedIndex();
      if (idx >= 0) {
        int sarkiId = (Integer) kayitlar.get(idx)[0];
        int n = dao.playlisttenSarkiKaldir(p.id, sarkiId);
        if (n > 0) model.remove(idx);
      }
    });
    close.addActionListener(e -> dlg.dispose());
    dlg.setContentPane(root);
    dlg.setSize(640, 420);
    dlg.setLocationRelativeTo(this);
    dlg.setVisible(true);
  }

  private void showCreateDialog() {
    JDialog dlg = new JDialog(this, "Yeni Çalma Listesi", true);
    Tema.uygula(dlg.getRootPane());
    JPanel root = new JPanel(new BorderLayout(12,12));
    root.setBackground(Tema.ARKAPLAN);
    JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
    top.setBackground(Tema.ARKAPLAN);
    moodify.ui.components.ModernTextField tfAd = new moodify.ui.components.ModernTextField(18);
    tfAd.setPlaceholder("Çalma listesi adı");
    tfAd.setMaximumSize(new Dimension(320, 36));
    Tema.alan(tfAd);
    JComboBox<Mod> cbMod = new JComboBox<>();
    cbMod.setBackground(Tema.PANEL);
    cbMod.setForeground(Tema.METIN);
    cbMod.setFont(Tema.GOVDE);
    // Combo box border styling similar to text fields
    cbMod.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Tema.VURGU, 2, true),
        BorderFactory.createEmptyBorder(2, 5, 2, 5)
    ));
    for (Mod m : modDao.liste()) cbMod.addItem(m);
    cbMod.setRenderer(new DefaultListCellRenderer() {
      public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
        JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        if (value instanceof Mod) l.setText(((Mod) value).ad);
        
        // Daha görünür tasarım
        l.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10)); // Dolgu
        l.setFont(new Font("Segoe UI", Font.PLAIN, 14)); // Daha büyük font
        
        if (isSelected) {
            l.setBackground(Tema.VURGU);
            l.setForeground(Color.WHITE);
        } else {
            l.setBackground(Tema.PANEL);
            l.setForeground(Tema.METIN);
        }
        return l;
      }
    });
    top.add(new JLabel("Ad:"));
    top.add(tfAd);
    top.add(new JLabel("Mood:"));
    top.add(cbMod);
    root.add(top, BorderLayout.NORTH);

    String[] cols = {"Seç", "Şarkı", "Sanatçı", "Mood"};
    DefaultTableModel tm = new DefaultTableModel(cols, 0) {
      public Class<?> getColumnClass(int columnIndex) {
        return columnIndex == 0 ? Boolean.class : String.class;
      }
      public boolean isCellEditable(int row, int column) {
        return column == 0;
      }
    };
    
    List<Object[]> all = dao.tumSarkilar();
    List<Integer> sarkiIds = new ArrayList<>();
    for (Object[] r : all) {
      sarkiIds.add((Integer) r[0]);
      tm.addRow(new Object[]{ Boolean.FALSE, r[1], r[2], r[4] });
    }

    JTable table = new JTable(tm);
    table.setRowHeight(24);
    table.setForeground(Tema.METIN);
    table.setBackground(Tema.PANEL);
    table.setGridColor(Tema.VURGU);
    table.getColumnModel().getColumn(0).setMaxWidth(40);
    JScrollPane sp = new JScrollPane(table);
    sp.getViewport().setBackground(Tema.PANEL);
    root.add(sp, BorderLayout.CENTER);
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
    actions.setBackground(Tema.ARKAPLAN);
    JButton olustur = new JButton("Oluştur");
    Tema.birincilButon(olustur);
    JButton iptal = new JButton("İptal");
    Tema.ikincilButon(iptal);
    actions.add(iptal);
    actions.add(olustur);
    root.add(actions, BorderLayout.SOUTH);
    dlg.setContentPane(root);
    dlg.setSize(720, 480);
    dlg.setLocationRelativeTo(this);
    iptal.addActionListener(e -> dlg.dispose());
    olustur.addActionListener(e -> {
      try {
        String ad = tfAd.getText().trim();
        Mod secili = (Mod) cbMod.getSelectedItem();
        if (ad.isEmpty() || secili == null) {
          JOptionPane.showMessageDialog(dlg, "Ad ve mood seçilmelidir");
          return;
        }
        List<Integer> selectedIds = new ArrayList<>();
        for (int i=0; i<tm.getRowCount(); i++) {
          if ((Boolean) tm.getValueAt(i, 0)) {
            selectedIds.add(sarkiIds.get(i));
          }
        }
        dao.olusturVeSeciliSarkilariEkle(kullaniciId, secili.id, ad, selectedIds);
        JOptionPane.showMessageDialog(dlg, "Çalma listesi oluşturuldu");
        dlg.dispose();
        loadPlaylists(gridRef);
      } catch (RuntimeException ex2) {
        JOptionPane.showMessageDialog(dlg, "Oluşturma başarısız: " + ex2.getMessage());
      }
    });
    dlg.setVisible(true);
  }

  private String iconFor(Playlist p) {
    String a = p.ad.toLowerCase();
    if (a.contains("mutlu") || a.contains("vibes") || a.contains("hits")) return "🙂";
    if (a.contains("melankoli") || a.contains("hüz") || a.contains("duygusal") || a.contains("üzg")) return "☹";
    if (a.contains("enerjik") || a.contains("workout") || a.contains("speed")) return "⚡";
    if (a.contains("lo‑fi") || a.contains("sakin") || a.contains("meditation")) return "〰";
    return "🎵";
  }
}
