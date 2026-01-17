package moodify.ui;

import moodify.dao.LoglarDao;
import moodify.dao.ModDao;
import moodify.model.Mod;
import moodify.model.Sarki;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ModSecimPenceresi extends JFrame {
  private final int kullaniciId;
  private final ModDao service = new ModDao();
  private final LoglarDao logs = new LoglarDao();
  private final JComboBox<Mod> cbMod = new JComboBox<>();
  private final JButton btnKaydet = new JButton("Kaydet");
  private final DefaultListModel<String> songsModel = new DefaultListModel<>();
  private final JList<String> lstSongs = new JList<>(songsModel);

  public ModSecimPenceresi(int kullaniciId) {
    this.kullaniciId = kullaniciId;
    setTitle("Moodify Mod Seçimi");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLayout(new BorderLayout());
    JPanel top = new JPanel(new FlowLayout());
    top.add(new JLabel("Mood"));
    top.add(cbMod);
    top.add(btnKaydet);
    add(top, BorderLayout.NORTH);
    lstSongs.setBorder(BorderFactory.createTitledBorder("Önerilen Şarkılar"));
    add(new JScrollPane(lstSongs), BorderLayout.CENTER);
    btnKaydet.addActionListener(e -> onSave());
    cbMod.addActionListener(e -> onModChange());
    loadModlar();
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 16));
    actions.setBackground(moodify.util.Tema.ARKAPLAN);
    moodify.ui.components.ModernButton btnBack = new moodify.ui.components.ModernButton("Ana Sayfaya Dön");
    moodify.util.Tema.birincilButon(btnBack);
    actions.add(btnBack);
    add(actions, BorderLayout.SOUTH);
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
    pack();
    moodify.util.Tema.uygulaTutarlıPencere(this, 0.45, 0.5);
    moodify.util.Tema.izleBoyut(this);
    moodify.util.Tema.makeResponsive(this);
  }

  private void loadModlar() {
    List<Mod> modlar = service.liste();
    DefaultComboBoxModel<Mod> model = new DefaultComboBoxModel<>();
    for (Mod m : modlar) model.addElement(m);
    cbMod.setModel(model);
    if (modlar.size() > 0) cbMod.setSelectedIndex(0);
    onModChange();
  }

  private void onModChange() {
    Mod m = (Mod) cbMod.getSelectedItem();
    songsModel.clear();
    if (m != null) {
      for (Sarki s : service.onerilenSarkilar(m.id)) songsModel.addElement(s.toString());
    }
  }

  private void onSave() {
    Mod m = (Mod) cbMod.getSelectedItem();
    if (m == null) return;
    service.moodKaydet(kullaniciId, m.id);
    logs.ekle(kullaniciId, "Mood seçildi");
    JOptionPane.showMessageDialog(this, "Mood kaydedildi");
  }
}
