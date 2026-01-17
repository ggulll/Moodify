package moodify.ui;

import moodify.dao.KullaniciDao;
import moodify.util.Tema;
import moodify.ui.components.ModernTextField;
import moodify.ui.components.ModernPasswordField;
import moodify.ui.components.ModernButton;
import moodify.ui.components.OutlineButton;
import moodify.ui.components.RoundedPanel;
import javax.swing.*;
import java.awt.*;

public class KayitDialog extends JDialog {
  private final ModernTextField tfUser = new ModernTextField(18);
  private final ModernPasswordField tfPass = new ModernPasswordField(18);
  private final ModernTextField tfEmail = new ModernTextField(18);
  private final ModernTextField tfAd = new ModernTextField(18);
  private final ModernTextField tfSoyad = new ModernTextField(18);
  private final ModernButton btnCreate = new ModernButton("Hesap Oluştur");
  private final OutlineButton btnGoLogin = new OutlineButton("Hesabım zaten var — Giriş yap");
  private final KullaniciDao users = new KullaniciDao();

  public KayitDialog(Frame owner) {
    super(owner, "Yeni Hesap Oluştur", true);
    Tema.uygula(getRootPane());
    JPanel root = new JPanel(new GridBagLayout());
    root.setBackground(Tema.ARKAPLAN);
    
    // Ana kapsayıcı (GirisPenceresi ile aynı yapı)
    JPanel mainContainer = new JPanel();
    mainContainer.setBackground(Tema.ARKAPLAN);
    mainContainer.setLayout(new BoxLayout(mainContainer, BoxLayout.Y_AXIS));

    JLabel title = new JLabel("Yeni Hesap Oluştur");
    title.setFont(Tema.H1);
    title.setForeground(Tema.METIN);
    title.setAlignmentX(Component.CENTER_ALIGNMENT);

    // Form alanı (RoundedPanel sadece alanları kapsar)
    RoundedPanel formWrap = new RoundedPanel();
    formWrap.setBackground(Tema.ARKAPLAN);
    formWrap.setLayout(new BoxLayout(formWrap, BoxLayout.Y_AXIS));

    Tema.alan(tfUser);
    Tema.alan(tfPass);
    Tema.alan(tfEmail);
    Tema.alan(tfAd);
    Tema.alan(tfSoyad);
    
    // Buton stilleri
    Tema.birincilButon(btnCreate);
    Tema.ikincilButon(btnGoLogin);

    int fieldWidth = Math.min((int)(Tema.ekranGenislik()*0.35), 520);
    Dimension dim = new Dimension(fieldWidth, 40);
    tfUser.setPreferredSize(dim);
    tfUser.setMaximumSize(dim);
    tfUser.setMinimumSize(dim);
    tfPass.setPreferredSize(dim);
    tfPass.setMaximumSize(dim);
    tfPass.setMinimumSize(dim);
    tfEmail.setPreferredSize(dim);
    tfEmail.setMaximumSize(dim);
    tfEmail.setMinimumSize(dim);
    tfAd.setPreferredSize(dim);
    tfAd.setMaximumSize(dim);
    tfAd.setMinimumSize(dim);
    tfSoyad.setPreferredSize(dim);
    tfSoyad.setMaximumSize(dim);
    tfSoyad.setMinimumSize(dim);

    // Modern bileşen placeholderları
    tfAd.setPlaceholder("Ad");
    tfSoyad.setPlaceholder("Soyad");
    tfUser.setPlaceholder("Kullanıcı Adı");
    tfPass.setPlaceholder("Şifre");
    tfEmail.setPlaceholder("E-posta");

    JPanel fields = new JPanel();
    fields.setBackground(Tema.ARKAPLAN); // RoundedPanel içinde ama kendi arkaplanı şeffaf olmalı normalde, ama Tema.ARKAPLAN uyumlu
    fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
    fields.setAlignmentX(Component.CENTER_ALIGNMENT);

    fields.add(tfAd);
    fields.add(Box.createVerticalStrut(8));
    fields.add(tfSoyad);
    fields.add(Box.createVerticalStrut(8));
    fields.add(tfUser);
    fields.add(Box.createVerticalStrut(8));
    fields.add(tfPass);
    fields.add(Box.createVerticalStrut(8));
    fields.add(tfEmail);
    
    formWrap.add(fields);

    JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
    actions.setBackground(Tema.ARKAPLAN);
    actions.setAlignmentX(Component.CENTER_ALIGNMENT);
    actions.add(btnCreate);
    actions.add(btnGoLogin);

    mainContainer.add(title);
    mainContainer.add(Box.createVerticalStrut(12));
    mainContainer.add(formWrap);
    mainContainer.add(Box.createVerticalStrut(12));
    mainContainer.add(actions);

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.CENTER;
    root.add(mainContainer, gbc);
    setContentPane(root);
    btnCreate.addActionListener(e -> onCreate());
    btnGoLogin.addActionListener(e -> { dispose(); java.awt.Window win = getOwner(); if (win != null) win.toFront(); });
    Tema.uygulaTutarlıPencere(this, 0.4, 0.5);
    Tema.izleBoyut(this);
    Tema.makeResponsive(this);
  }

  private void onCreate() {
    String u = tfUser.getText().trim();
    String p = new String(tfPass.getPassword());
    String e = tfEmail.getText().trim();
    if (u.isEmpty() || p.isEmpty() || e.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Tüm alanları doldurun");
      return;
    }
    try {
      users.olustur(u, p, e);
      JOptionPane.showMessageDialog(this, "Hesap oluşturuldu");
      dispose();
    } catch (RuntimeException ex) {
      JOptionPane.showMessageDialog(this, "Hesap oluşturulamadı");
    }
  }
}
