package moodify.ui;

import moodify.dao.NotDao;
import moodify.dao.PlaylistDao;
import moodify.dao.ProfilDao;
import moodify.util.Tema;
import moodify.ui.components.ModernButton;
import moodify.ui.components.ModernTextField;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class SarkiNotlariPenceresi extends JFrame {
  private final int kullaniciId;
  private final NotDao notDao = new NotDao();
  private final PlaylistDao playlistDao = new PlaylistDao();
  private final ProfilDao profilDao = new ProfilDao();
  private final DefaultListModel<SongItem> searchModel = new DefaultListModel<>();
  private final DefaultListModel<SongItem> notesModel = new DefaultListModel<>();

  public SarkiNotlariPenceresi(int kullaniciId) {
    this.kullaniciId = kullaniciId;
    setTitle("Şarkı Notları");
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    Tema.uygula(getRootPane());
    
    JPanel root = new JPanel(new BorderLayout(16, 16));
    root.setBackground(Tema.ARKAPLAN);
    root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

    // Header
    JPanel header = new JPanel(new BorderLayout());
    header.setBackground(Tema.ARKAPLAN);
    JLabel title = new JLabel("Şarkı Notları");
    title.setFont(Tema.H1);
    title.setForeground(Tema.METIN);
    header.add(title, BorderLayout.WEST);
    root.add(header, BorderLayout.NORTH);

    // Content
    JPanel content = new JPanel(new GridLayout(1, 2, 16, 0));
    content.setBackground(Tema.ARKAPLAN);

    // Left: Search
    JPanel left = new JPanel(new BorderLayout(0, 12));
    left.setBackground(Tema.ARKAPLAN);
    left.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(Tema.VURGU), "Şarkı Ara", 0, 0, Tema.H2, Tema.VURGU
    ));

    JPanel searchBox = new JPanel(new BorderLayout(8, 0));
    searchBox.setBackground(Tema.ARKAPLAN);
    ModernTextField tfSearch = new ModernTextField(20);
    tfSearch.setPlaceholder("Şarkı veya sanatçı...");
    Tema.alan(tfSearch);
    ModernButton btnSearch = new ModernButton("Ara");
    Tema.birincilButon(btnSearch);
    searchBox.add(tfSearch, BorderLayout.CENTER);
    searchBox.add(btnSearch, BorderLayout.EAST);
    left.add(searchBox, BorderLayout.NORTH);

    JList<SongItem> searchList = new JList<>(searchModel);
    configureList(searchList);
    left.add(new JScrollPane(searchList), BorderLayout.CENTER);

    // Right: Existing Notes
    JPanel right = new JPanel(new BorderLayout(0, 12));
    right.setBackground(Tema.ARKAPLAN);
    right.setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(Tema.VURGU), "Notlarım", 0, 0, Tema.H2, Tema.VURGU
    ));

    JList<SongItem> notesList = new JList<>(notesModel);
    configureList(notesList);
    right.add(new JScrollPane(notesList), BorderLayout.CENTER);

    content.add(left);
    content.add(right);
    root.add(content, BorderLayout.CENTER);

    // Footer
    JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    footer.setBackground(Tema.ARKAPLAN);
    ModernButton close = new ModernButton("Ana Sayfaya Dön");
    Tema.birincilButon(close); // Use primary button style
    footer.add(close);
    root.add(footer, BorderLayout.SOUTH);

    // Events
    btnSearch.addActionListener(e -> searchSongs(tfSearch.getText()));
    tfSearch.addActionListener(e -> searchSongs(tfSearch.getText()));
    
    searchList.addMouseListener(new java.awt.event.MouseAdapter() {
      public void mouseClicked(java.awt.event.MouseEvent e) {
        if (e.getClickCount() == 2) {
          SongItem item = searchList.getSelectedValue();
          if (item != null) {
            new SarkiEtkilesimDiyalogu(SarkiNotlariPenceresi.this, kullaniciId, item.id, item.ad, SarkiNotlariPenceresi.this::loadMyNotes).setVisible(true);
          }
        }
      }
    });

    notesList.addMouseListener(new java.awt.event.MouseAdapter() {
      public void mouseClicked(java.awt.event.MouseEvent e) {
        if (e.getClickCount() == 2) {
          SongItem item = notesList.getSelectedValue();
          if (item != null) {
            new SarkiEtkilesimDiyalogu(SarkiNotlariPenceresi.this, kullaniciId, item.id, item.ad, SarkiNotlariPenceresi.this::loadMyNotes).setVisible(true);
          }
        }
      }
    });

    close.addActionListener(e -> dispose());

    setContentPane(root);
    Tema.uygulaTutarlıPencere(this, 0.7, 0.7);
    Tema.izleBoyut(this);
    Tema.makeResponsive(this);
    
    searchSongs(""); // Load all songs initially
    loadMyNotes();
  }

  private void configureList(JList<SongItem> list) {
    list.setBackground(Tema.PANEL);
    list.setForeground(Tema.METIN);
    list.setFont(Tema.GOVDE);
    list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    list.setCellRenderer(new DefaultListCellRenderer() {
      @Override
      public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
        JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        if (value instanceof SongItem) {
          SongItem item = (SongItem) value;
          l.setText("<html><b>" + item.ad + "</b> - " + item.sanatci + "</html>");
        }
        l.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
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
  }

  private void searchSongs(String query) {
    searchModel.clear();
    List<Object[]> results;
    if (query == null || query.trim().isEmpty()) {
      results = playlistDao.tumSarkilar();
    } else {
      results = playlistDao.araSarki(query.trim());
    }
    
    if (results.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Sonuç bulunamadı.");
      return;
    }
    for (Object[] row : results) {
      searchModel.addElement(new SongItem((Integer) row[0], (String) row[1], (String) row[2]));
    }
  }

  private void loadMyNotes() {
    notesModel.clear();
    List<Object[]> notes = notDao.getNotluSarkilar(kullaniciId);
    for (Object[] row : notes) {
      notesModel.addElement(new SongItem((Integer) row[0], (String) row[1], (String) row[2]));
    }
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
}
