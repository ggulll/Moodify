package moodify.ui;

import moodify.dao.ProfilDao;
import moodify.dao.KullaniciDao;
import moodify.dao.NotDao;
import moodify.dao.PlaylistDao;
import moodify.dao.RaporDao;
import moodify.model.Playlist;
import moodify.util.Tema;
import moodify.ui.components.ModernButton;
import moodify.ui.components.RoundedPanel;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.AbstractMap;

public class ProfilPenceresi extends JFrame {
  private final int kullaniciId;
  private final ProfilDao profilDao = new ProfilDao();
  private final KullaniciDao kullaniciDao = new KullaniciDao();
  private final NotDao notDao = new NotDao();
  private final PlaylistDao playlistDao = new PlaylistDao();
  private final RaporDao raporDao = new RaporDao();
  
  private final DefaultListModel<SongItem> likesModel = new DefaultListModel<>();
  private final DefaultListModel<SongItem> sharesModel = new DefaultListModel<>();
  private final DefaultListModel<SongItem> notesModel = new DefaultListModel<>();
  private final DefaultListModel<PlaylistItem> playlistsModel = new DefaultListModel<>();
  
  private final JPanel cardPanel = new JPanel(new CardLayout());
  private final CardLayout cardLayout = (CardLayout) cardPanel.getLayout();
  
  private ModernButton btnLikes;
  private ModernButton btnShares;
  private ModernButton btnNotes;
  private ModernButton btnPlaylists;

  public ProfilPenceresi(int kullaniciId) {
    this.kullaniciId = kullaniciId;
    setTitle("Profilim");
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    Tema.uygula(getRootPane());
    
    JPanel root = new JPanel(new BorderLayout(0, 0));
    root.setBackground(Tema.ARKAPLAN);

    // 1. Header Section
    JPanel header = buildHeader();
    root.add(header, BorderLayout.NORTH);

    // 2. Content Section
    JPanel content = buildContent();
    root.add(content, BorderLayout.CENTER);

    setContentPane(root);
    Tema.uygulaTutarlıPencere(this, 0.6, 0.8);
    Tema.izleBoyut(this);
    Tema.makeResponsive(this);
    
    // Initial Load
    loadLikes();
    loadShares();
    loadNotes();
    loadPlaylists();
    
    // Default View
    showCard("LIKES");
  }

  private JPanel buildHeader() {
    JPanel p = new JPanel(new BorderLayout(16, 16));
    p.setBackground(Tema.PANEL);
    p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
    
    // Avatar Placeholder
    JLabel avatar = new JLabel("👤", SwingConstants.CENTER);
    avatar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
    avatar.setPreferredSize(new Dimension(80, 80));
    avatar.setBorder(BorderFactory.createLineBorder(Tema.VURGU, 2, true));
    
    // User Info
    JPanel info = new JPanel(new GridLayout(2, 1, 0, 4));
    info.setBackground(Tema.PANEL);
    
    String userName = kullaniciDao.adSoyadVeyaKullaniciAdi(kullaniciId);
    JLabel nameLabel = new JLabel(userName);
    nameLabel.setFont(Tema.H1);
    nameLabel.setForeground(Tema.METIN);
    
    String weeklyMood = getHaftalikMod();
    JLabel statusLabel = new JLabel("Haftalık Mod: " + weeklyMood);
    statusLabel.setFont(Tema.GOVDE);
    statusLabel.setForeground(Tema.METIN);
    
    info.add(nameLabel);
    info.add(statusLabel);
    
    p.add(avatar, BorderLayout.WEST);
    p.add(info, BorderLayout.CENTER);
    
    // Navigation Buttons in Header (Bottom)
    // Use GridLayout to ensure all buttons are visible in one row
    JPanel nav = new JPanel(new GridLayout(1, 4, 10, 0));
    nav.setBackground(Tema.PANEL);
    nav.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
    
    btnLikes = new ModernButton("Beğenilenler");
    btnShares = new ModernButton("Paylaşımlar");
    btnNotes = new ModernButton("Notlarım");
    btnPlaylists = new ModernButton("Listelerim");
    
    for (ModernButton b : new ModernButton[]{btnLikes, btnShares, btnNotes, btnPlaylists}) {
      Tema.birincilButon(b);
      b.setPreferredSize(new Dimension(0, 36)); // Let layout handle width
      nav.add(b);
    }
    
    // Navigation Events
    btnLikes.addActionListener(e -> showCard("LIKES"));
    btnShares.addActionListener(e -> showCard("SHARES"));
    btnNotes.addActionListener(e -> showCard("NOTES"));
    btnPlaylists.addActionListener(e -> showCard("PLAYLISTS"));
    
    JPanel headerContent = new JPanel(new BorderLayout());
    headerContent.setBackground(Tema.PANEL);
    headerContent.add(p, BorderLayout.CENTER);
    headerContent.add(nav, BorderLayout.SOUTH);
    
    return headerContent;
  }

  private JPanel buildContent() {
    JPanel p = new JPanel(new BorderLayout());
    p.setBackground(Tema.ARKAPLAN);
    p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
    
    // Likes List
    JList<SongItem> likesList = new JList<>(likesModel);
    configureList(likesList);
    setupLikesMenu(likesList);
    
    // Shares List
    JList<SongItem> sharesList = new JList<>(sharesModel);
    configureList(sharesList);
    setupSharesMenu(sharesList);
    
    // Notes List
    JList<SongItem> notesList = new JList<>(notesModel);
    configureList(notesList);
    setupNotesMenu(notesList);
    
    // Playlists List
    JList<PlaylistItem> playlistsList = new JList<>(playlistsModel);
    configurePlaylistList(playlistsList);
    setupPlaylistsMenu(playlistsList);
    
    cardPanel.setBackground(Tema.ARKAPLAN);
    cardPanel.add(new JScrollPane(likesList), "LIKES");
    cardPanel.add(new JScrollPane(sharesList), "SHARES");
    cardPanel.add(new JScrollPane(notesList), "NOTES");
    cardPanel.add(new JScrollPane(playlistsList), "PLAYLISTS");
    
    p.add(cardPanel, BorderLayout.CENTER);
    
    // Close Button at Bottom Right
    JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    footer.setBackground(Tema.ARKAPLAN);
    ModernButton close = new ModernButton("Kapat");
    Tema.birincilButon(close);
    close.addActionListener(e -> dispose());
    footer.add(close);
    
    p.add(footer, BorderLayout.SOUTH);
    
    return p;
  }
  
  private void showCard(String name) {
    cardLayout.show(cardPanel, name);
    
    Tema.birincilButon(btnLikes);
    Tema.birincilButon(btnShares);
    Tema.birincilButon(btnNotes);
    Tema.birincilButon(btnPlaylists);
    
    JButton active = null;
    if (name.equals("LIKES")) active = btnLikes;
    else if (name.equals("SHARES")) active = btnShares;
    else if (name.equals("NOTES")) active = btnNotes;
    else if (name.equals("PLAYLISTS")) active = btnPlaylists;
    
    if (active != null) {
       active.setBorder(BorderFactory.createCompoundBorder(
         BorderFactory.createLineBorder(Color.WHITE, 2, true),
         BorderFactory.createEmptyBorder(8, 16, 8, 16)
       ));
    }
  }
  
  private void highlightButton(JButton btn, boolean active) {
    // Deprecated/Unused
  }

  private void configureList(JList<SongItem> list) {
    list.setBackground(Tema.PANEL);
    list.setForeground(Tema.METIN);
    list.setFont(Tema.GOVDE);
    list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    list.setFixedCellHeight(60); 
    list.setCellRenderer(new DefaultListCellRenderer() {
      @Override
      public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        
        if (value instanceof SongItem) {
          SongItem item = (SongItem) value;
          
          JLabel title = new JLabel(item.ad);
          title.setFont(new Font("Segoe UI", Font.BOLD, 14));
          
          JLabel artist = new JLabel(item.sanatci);
          artist.setFont(new Font("Segoe UI", Font.PLAIN, 12));
          
          JPanel textInfo = new JPanel(new GridLayout(2, 1));
          textInfo.setOpaque(false);
          textInfo.add(title);
          textInfo.add(artist);
          
          JLabel icon = new JLabel("🎵");
          icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
          icon.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
          
          panel.add(icon, BorderLayout.WEST);
          panel.add(textInfo, BorderLayout.CENTER);
          
          if (isSelected) {
            panel.setBackground(Tema.VURGU);
            title.setForeground(Color.WHITE);
            artist.setForeground(new Color(240, 240, 240));
            icon.setForeground(Color.WHITE);
          } else {
            panel.setBackground(Tema.PANEL);
            title.setForeground(Tema.METIN);
            artist.setForeground(Color.GRAY);
            icon.setForeground(Tema.VURGU);
          }
        }
        return panel;
      }
    });
  }
  
  private void configurePlaylistList(JList<PlaylistItem> list) {
    list.setBackground(Tema.PANEL);
    list.setForeground(Tema.METIN);
    list.setFont(Tema.GOVDE);
    list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    list.setFixedCellHeight(60); 
    list.setCellRenderer(new DefaultListCellRenderer() {
      @Override
      public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        
        if (value instanceof PlaylistItem) {
          PlaylistItem item = (PlaylistItem) value;
          
          JLabel title = new JLabel(item.ad);
          title.setFont(new Font("Segoe UI", Font.BOLD, 14));
          
          JLabel desc = new JLabel("Çalma Listesi");
          desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
          
          JPanel textInfo = new JPanel(new GridLayout(2, 1));
          textInfo.setOpaque(false);
          textInfo.add(title);
          textInfo.add(desc);
          
          JLabel icon = new JLabel("📜");
          icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
          icon.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
          
          panel.add(icon, BorderLayout.WEST);
          panel.add(textInfo, BorderLayout.CENTER);
          
          if (isSelected) {
            panel.setBackground(Tema.VURGU);
            title.setForeground(Color.WHITE);
            desc.setForeground(new Color(240, 240, 240));
            icon.setForeground(Color.WHITE);
          } else {
            panel.setBackground(Tema.PANEL);
            title.setForeground(Tema.METIN);
            desc.setForeground(Color.GRAY);
            icon.setForeground(Tema.VURGU);
          }
        }
        return panel;
      }
    });
  }

  private void setupLikesMenu(JList<SongItem> list) {
    JPopupMenu menu = new JPopupMenu();
    JMenuItem item = new JMenuItem("Beğenmekten Vazgeç");
    menu.add(item);
    list.setComponentPopupMenu(menu);
    // Double click to interact
    list.addMouseListener(new java.awt.event.MouseAdapter() {
      public void mouseClicked(java.awt.event.MouseEvent e) {
        if (e.getClickCount() == 2) {
          SongItem sel = list.getSelectedValue();
          if (sel != null) {
            new SarkiEtkilesimDiyalogu(ProfilPenceresi.this, kullaniciId, sel.id, sel.ad, () -> {
              loadLikes();
              loadShares();
              loadNotes();
            }).setVisible(true);
          }
        }
      }
    });

    item.addActionListener(e -> {
      SongItem sel = list.getSelectedValue();
      if (sel != null) {
        profilDao.begeniyiKaldir(kullaniciId, sel.id);
        loadLikes();
      }
    });
  }

  private void setupSharesMenu(JList<SongItem> list) {
    JPopupMenu menu = new JPopupMenu();
    JMenuItem item = new JMenuItem("Paylaşımı Kaldır");
    menu.add(item);
    list.setComponentPopupMenu(menu);
    
    // Double click to interact
    list.addMouseListener(new java.awt.event.MouseAdapter() {
      public void mouseClicked(java.awt.event.MouseEvent e) {
        if (e.getClickCount() == 2) {
          SongItem sel = list.getSelectedValue();
          if (sel != null) {
            new SarkiEtkilesimDiyalogu(ProfilPenceresi.this, kullaniciId, sel.id, sel.ad, () -> {
              loadLikes();
              loadShares();
              loadNotes();
            }).setVisible(true);
          }
        }
      }
    });

    item.addActionListener(e -> {
      SongItem sel = list.getSelectedValue();
      if (sel != null) {
        profilDao.paylasimiKaldir(kullaniciId, sel.id);
        loadShares();
      }
    });
  }

  private void setupNotesMenu(JList<SongItem> list) {
    JPopupMenu menu = new JPopupMenu();
    JMenuItem view = new JMenuItem("Notu Gör / Düzenle");
    JMenuItem del = new JMenuItem("Notu Sil");
    menu.add(view);
    menu.addSeparator();
    menu.add(del);
    list.setComponentPopupMenu(menu);
    
    // Double click to interact
    list.addMouseListener(new java.awt.event.MouseAdapter() {
      public void mouseClicked(java.awt.event.MouseEvent e) {
        if (e.getClickCount() == 2) {
          SongItem sel = list.getSelectedValue();
          if (sel != null) {
            new SarkiEtkilesimDiyalogu(ProfilPenceresi.this, kullaniciId, sel.id, sel.ad, () -> {
              loadLikes();
              loadShares();
              loadNotes();
            }).setVisible(true);
          }
        }
      }
    });
    
    view.addActionListener(e -> {
      SongItem sel = list.getSelectedValue();
      if (sel != null) {
        new NotDuzenlemeDiyalogu(ProfilPenceresi.this, kullaniciId, sel.id, sel.ad, () -> loadNotes()).setVisible(true);
      }
    });
    
    del.addActionListener(e -> {
      SongItem sel = list.getSelectedValue();
      if (sel != null) {
        int opt = JOptionPane.showConfirmDialog(this, "Not silinsin mi?", "Onay", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
          notDao.silNot(kullaniciId, sel.id);
          loadNotes();
        }
      }
    });
  }
  
  private void setupPlaylistsMenu(JList<PlaylistItem> list) {
    JPopupMenu menu = new JPopupMenu();
    JMenuItem open = new JMenuItem("İçeriği Aç");
    JMenuItem rename = new JMenuItem("Yeniden Adlandır");
    JMenuItem delete = new JMenuItem("Listeyi Sil");
    menu.add(open);
    menu.add(rename);
    menu.addSeparator();
    menu.add(delete);
    list.setComponentPopupMenu(menu);
    
    list.addMouseListener(new java.awt.event.MouseAdapter() {
      public void mouseClicked(java.awt.event.MouseEvent e) {
        if (e.getClickCount() == 2) {
          PlaylistItem sel = list.getSelectedValue();
          if (sel != null) {
            showPlaylistContent(sel);
          }
        }
      }
    });
    
    open.addActionListener(e -> {
      PlaylistItem sel = list.getSelectedValue();
      if (sel != null) showPlaylistContent(sel);
    });
    
    rename.addActionListener(e -> {
      PlaylistItem sel = list.getSelectedValue();
      if (sel != null) {
        String yeniAd = JOptionPane.showInputDialog(this, "Yeni isim:", sel.ad);
        if (yeniAd != null && !yeniAd.trim().isEmpty()) {
          playlistDao.playlistGuncelle(sel.id, yeniAd.trim());
          loadPlaylists();
        }
      }
    });
    
    delete.addActionListener(e -> {
      PlaylistItem sel = list.getSelectedValue();
      if (sel != null) {
        int opt = JOptionPane.showConfirmDialog(this, "Çalma listesi silinsin mi?", "Onay", JOptionPane.YES_NO_OPTION);
        if (opt == JOptionPane.YES_OPTION) {
          playlistDao.playlistSil(sel.id);
          loadPlaylists();
        }
      }
    });
  }

  private void showPlaylistContent(PlaylistItem p) {
    JDialog d = new JDialog(this, p.ad, true);
    d.setSize(450, 600);
    d.setLayout(new BorderLayout());
    d.setLocationRelativeTo(this);
    Tema.uygula(d.getRootPane());
    
    JPanel header = new JPanel(new BorderLayout());
    header.setBackground(Tema.PANEL);
    header.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
    
    JLabel title = new JLabel(p.ad);
    title.setFont(Tema.H2);
    title.setForeground(Tema.METIN);
    header.add(title, BorderLayout.WEST);
    
    d.add(header, BorderLayout.NORTH);
    
    DefaultListModel<SongItem> model = new DefaultListModel<>();
    List<Object[]> kayitlar = playlistDao.playlistSarkiKayitlari(p.id);
    for (Object[] row : kayitlar) {
      model.addElement(new SongItem((Integer)row[0], (String)row[1], (String)row[2]));
    }
    
    JList<SongItem> list = new JList<>(model);
    configureList(list);
    
    JPopupMenu menu = new JPopupMenu();
    JMenuItem remove = new JMenuItem("Listeden Çıkar");
    menu.add(remove);
    list.setComponentPopupMenu(menu);
    
    remove.addActionListener(e -> {
      SongItem sel = list.getSelectedValue();
      if (sel != null) {
        playlistDao.playlisttenSarkiKaldir(p.id, sel.id);
        model.removeElement(sel);
      }
    });
    
    d.add(new JScrollPane(list), BorderLayout.CENTER);
    
    JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    footer.setBackground(Tema.PANEL);
    
    ModernButton close = new ModernButton("Kapat");
    Tema.birincilButon(close);
    close.addActionListener(e -> d.dispose());
    
    footer.add(close);
    d.add(footer, BorderLayout.SOUTH);
    
    d.setVisible(true);
  }


  private void loadLikes() {
    likesModel.clear();
    List<Object[]> data = profilDao.getBegenilenSarkilar(kullaniciId);
    for (Object[] row : data) {
      likesModel.addElement(new SongItem((Integer) row[0], (String) row[1], (String) row[2]));
    }
  }

  private void loadShares() {
    sharesModel.clear();
    List<Object[]> data = profilDao.getPaylasilanSarkilar(kullaniciId);
    for (Object[] row : data) {
      sharesModel.addElement(new SongItem((Integer) row[0], (String) row[1], (String) row[2]));
    }
  }
  
  private void loadNotes() {
    notesModel.clear();
    List<Object[]> data = notDao.getNotluSarkilar(kullaniciId);
    for (Object[] row : data) {
      // 4th column is content, but we only show title/artist in list
      notesModel.addElement(new SongItem((Integer) row[0], (String) row[1], (String) row[2]));
    }
  }
  
  private void loadPlaylists() {
    playlistsModel.clear();
    List<Playlist> lists = playlistDao.kullaniciManuelListeleri(kullaniciId);
    for (Playlist p : lists) {
      playlistsModel.addElement(new PlaylistItem(p.id, p.ad));
    }
  }
  
  private String getHaftalikMod() {
    List<AbstractMap.SimpleEntry<String, Integer>> dagilim = raporDao.haftalikDagilim(kullaniciId);
    if (dagilim != null && !dagilim.isEmpty()) {
      // First one is the most frequent due to ORDER BY sayi DESC
      return dagilim.get(0).getKey();
    }
    return "Belirlenmedi";
  }

  private static class SongItem {
    int id;
    String ad;
    String sanatci;

    SongItem(int id, String ad, String sanatci) {
      this.id = id;
      this.ad = ad;
      this.sanatci = sanatci;
    }
    
    public String toString() {
      return ad + " - " + sanatci;
    }
  }
  
  private static class PlaylistItem {
    int id;
    String ad;
    
    PlaylistItem(int id, String ad) {
      this.id = id;
      this.ad = ad;
    }
    
    public String toString() {
      return ad;
    }
  }
}
