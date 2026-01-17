package moodify.ui;

import moodify.dao.KimlikDao;
import moodify.dao.LoglarDao;
import moodify.util.Tema;
import moodify.ui.components.ModernTextField;
import moodify.ui.components.ModernPasswordField;
import moodify.ui.components.ModernButton;
import moodify.ui.components.OutlineButton;
import moodify.ui.components.RoundedPanel;
import javax.swing.*;
import java.awt.*;

public class GirisPenceresi extends JFrame {
  private final ModernTextField tfUser = new ModernTextField(18);
  private final ModernPasswordField tfPass = new ModernPasswordField(18);
  private final ModernButton btnLogin = new ModernButton("Giriş Yap");
  private final OutlineButton btnRegister = new OutlineButton("Hesap Oluştur");
  private final JLabel lblTitle1 = new JLabel("Giriş Yap");
  private final KimlikDao kimlik = new KimlikDao();
  private final LoglarDao loglar = new LoglarDao();

  public GirisPenceresi() {
    setTitle("Moodify");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    Tema.uygula(getRootPane());
    JPanel root = new JPanel(new GridBagLayout());
    root.setBackground(Tema.ARKAPLAN);
    JPanel center = new JPanel();
    center.setBackground(Tema.ARKAPLAN);
    center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
    lblTitle1.setFont(Tema.H1);
    lblTitle1.setForeground(Tema.METIN);
    tfUser.setToolTipText("Kullanıcı adı veya e-posta");
    tfPass.setToolTipText("Şifre");
    Tema.alan(tfUser);
    Tema.alan(tfPass);
    Tema.birincilButon(btnLogin);
    Tema.ikincilButon(btnRegister);
    JLabel forgot = new JLabel("Şifremi Unuttum");
    forgot.setForeground(Tema.ALT_METIN);
    Tema.etiketYumusat(forgot);
    RoundedPanel formWrap = new RoundedPanel();
    formWrap.setBackground(Tema.ARKAPLAN);
    formWrap.setLayout(new BoxLayout(formWrap, BoxLayout.Y_AXIS));
    int fieldWidth = Math.min((int)(Tema.ekranGenislik()*0.35), 520);
    Dimension fieldSize = new Dimension(fieldWidth, 40);
    tfUser.setPreferredSize(fieldSize);
    tfUser.setMaximumSize(fieldSize);
    tfUser.setMinimumSize(fieldSize);
    tfPass.setPreferredSize(fieldSize);
    tfPass.setMaximumSize(fieldSize);
    tfPass.setMinimumSize(fieldSize);
    tfUser.setPlaceholder("Kullanıcı adı veya e-posta");
    tfPass.setPlaceholder("Şifre");
    JPanel fields = new JPanel();
    fields.setBackground(Tema.ARKAPLAN);
    fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
    fields.add(tfUser);
    fields.add(Box.createVerticalStrut(8));
    fields.add(tfPass);
    formWrap.add(fields);
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
    actions.setBackground(Tema.ARKAPLAN);
    actions.add(btnLogin);
    actions.add(btnRegister);
    lblTitle1.setAlignmentX(Component.CENTER_ALIGNMENT);
    fields.setAlignmentX(Component.CENTER_ALIGNMENT);
    actions.setAlignmentX(Component.CENTER_ALIGNMENT);
    forgot.setAlignmentX(Component.CENTER_ALIGNMENT);
    center.add(lblTitle1);
    center.add(Box.createVerticalStrut(12));
    center.add(formWrap);
    center.add(Box.createVerticalStrut(12));
    center.add(actions);
    center.add(Box.createVerticalStrut(8));
    center.add(forgot);
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.CENTER;
    root.add(center, gbc);
    setContentPane(root);
    btnLogin.addActionListener(e -> onLogin());
    btnRegister.addActionListener(e -> onRegister());
    Tema.uygulaTutarlıPencere(this, 0.4, 0.5);
    Tema.izleBoyut(this);
    Tema.makeResponsive(this);
  }

  private void onLogin() {
    try {
      Integer id = kimlik.dogrula(tfUser.getText(), new String(tfPass.getPassword()));
      if (id != null) {
        loglar.ekle(id, "Giriş başarılı");
        new AnaSayfaPenceresi(id).setVisible(true);
        dispose();
      } else {
        JOptionPane.showMessageDialog(this, "Geçersiz kullanıcı");
      }
    } catch (RuntimeException ex) {
      JOptionPane.showMessageDialog(this, "Giriş yapılamadı: " + ex.getMessage());
    }
  }

  private void onRegister() {
    new KayitDialog(this).setVisible(true);
  }
}
