package moodify.ui;

import moodify.dao.NotDao;
import moodify.util.Tema;
import javax.swing.*;
import java.awt.*;

public class NotDuzenlemeDiyalogu extends JDialog {
    private final int kullaniciId;
    private final int sarkiId;
    private final NotDao notDao = new NotDao();
    private final Runnable onSave;

    public NotDuzenlemeDiyalogu(Window owner, int kullaniciId, int sarkiId, String sarkiAdi, Runnable onSave) {
        super(owner, "Not: " + sarkiAdi, ModalityType.APPLICATION_MODAL);
        this.kullaniciId = kullaniciId;
        this.sarkiId = sarkiId;
        this.onSave = onSave;
        
        Tema.uygula(getRootPane());
        initUI();
    }

    private void initUI() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBackground(Tema.ARKAPLAN);
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JTextArea ta = new JTextArea(10, 30);
        String existingNote = notDao.getNot(kullaniciId, sarkiId);
        ta.setText(existingNote == null ? "" : existingNote);
        
        ta.setFont(Tema.GOVDE);
        ta.setForeground(Tema.METIN);
        ta.setBackground(Tema.PANEL);
        ta.setCaretColor(Tema.METIN);
        ta.setBorder(BorderFactory.createCompoundBorder(
            Tema.vurguluCizgi(),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);

        p.add(new JScrollPane(ta), BorderLayout.CENTER);

        JButton save = new JButton("Kaydet");
        Tema.birincilButon(save);
        JButton delete = new JButton("Notu Sil");
        Tema.ikincilButon(delete);
        delete.setForeground(new Color(220, 53, 69));
        JButton cancel = new JButton("İptal");
        Tema.ikincilButon(cancel);

        JPanel acts = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acts.setBackground(Tema.ARKAPLAN);
        acts.add(delete);
        acts.add(cancel);
        acts.add(save);
        p.add(acts, BorderLayout.SOUTH);

        save.addActionListener(e -> {
            try {
                notDao.kaydetNot(kullaniciId, sarkiId, ta.getText());
                JOptionPane.showMessageDialog(this, "Not kaydedildi.");
                dispose();
                if (onSave != null) onSave.run();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
            }
        });

        delete.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Bu notu silmek istediğinize emin misiniz?", "Notu Sil", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    notDao.silNot(kullaniciId, sarkiId);
                    JOptionPane.showMessageDialog(this, "Not silindi.");
                    dispose();
                    if (onSave != null) onSave.run();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
                }
            }
        });

        cancel.addActionListener(e -> dispose());

        setContentPane(p);
        pack();
        setLocationRelativeTo(getOwner());
        Tema.makeResponsive(this);
    }
}
