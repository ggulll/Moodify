package moodify.ui;

import moodify.dao.ProfilDao;
import moodify.util.Tema;
import moodify.ui.components.ModernButton;
import javax.swing.*;
import java.awt.*;

public class SarkiEtkilesimDiyalogu extends JDialog {
    private final int kullaniciId;
    private final int sarkiId;
    private final String sarkiAdi;
    private final ProfilDao profilDao = new ProfilDao();
    private final Runnable onNoteChange;

    public SarkiEtkilesimDiyalogu(Window owner, int kullaniciId, int sarkiId, String sarkiAdi, Runnable onNoteChange) {
        super(owner, "Şarkı İşlemleri: " + sarkiAdi, ModalityType.APPLICATION_MODAL);
        this.kullaniciId = kullaniciId;
        this.sarkiId = sarkiId;
        this.sarkiAdi = sarkiAdi;
        this.onNoteChange = onNoteChange;
        
        Tema.uygula(getRootPane());
        initUI();
    }

    private void initUI() {
        JPanel p = new JPanel(new GridLayout(3, 1, 10, 10));
        p.setBackground(Tema.ARKAPLAN);
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        ModernButton btnLike = new ModernButton("Beğen");
        ModernButton btnShare = new ModernButton("Profilimde Paylaş");
        ModernButton btnNote = new ModernButton("Not Ekle / Düzenle");
        
        Tema.birincilButon(btnLike);
        Tema.birincilButon(btnShare);
        Tema.birincilButon(btnNote);
        
        btnLike.addActionListener(e -> {
            try {
                profilDao.begen(kullaniciId, sarkiId);
                JOptionPane.showMessageDialog(this, "Şarkı beğenilenlere eklendi.");
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
            }
        });
        
        btnShare.addActionListener(e -> {
            try {
                profilDao.paylas(kullaniciId, sarkiId);
                JOptionPane.showMessageDialog(this, "Şarkı profilinizde paylaşıldı.");
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
            }
        });
        
        btnNote.addActionListener(e -> {
            dispose();
            new NotDuzenlemeDiyalogu(getOwner(), kullaniciId, sarkiId, sarkiAdi, onNoteChange).setVisible(true);
        });
        
        p.add(btnLike);
        p.add(btnShare);
        p.add(btnNote);
        
        setContentPane(p);
        pack();
        setSize(300, 250);
        setLocationRelativeTo(getOwner());
        Tema.makeResponsive(this);
    }
}
