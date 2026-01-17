package moodify.ui;

import moodify.dao.RaporDao;
import moodify.util.Tema;
import moodify.ui.components.RoundedPanel;
import moodify.ui.components.ModernButton;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.AbstractMap;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class RaporlarPenceresi extends JFrame {
  private final int kullaniciId;
  private final RaporDao dao = new RaporDao();

  public RaporlarPenceresi(int kullaniciId) {
    this.kullaniciId = kullaniciId;
    setTitle("Haftalık Mood Analizi");
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    Tema.uygula(getRootPane());
    JPanel root = new JPanel(new BorderLayout());
    root.setBackground(Tema.ARKAPLAN);

    JLabel header = new JLabel("Haftalık Mood Analizi");
    header.setForeground(Tema.METIN);
    header.setFont(Tema.H1);
    JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
    top.setBackground(Tema.ARKAPLAN);
    top.add(header);
    root.add(top, BorderLayout.NORTH);

    JPanel center = new JPanel(new GridLayout(1, 3, 16, 16));
    center.setBackground(Tema.ARKAPLAN);
    List<AbstractMap.SimpleEntry<String,Integer>> data = dao.haftalikDagilim(kullaniciId);
    int total = 0; 
    String topMood = null;
    int topCount = -1;

    for (var e : data) {
      total += e.getValue();
      if (e.getValue() > topCount) {
        topCount = e.getValue();
        topMood = e.getKey();
      }
    }


    JPanel donutCard = new RoundedPanel();
    donutCard.setLayout(new BorderLayout());
    donutCard.add(new DonutChartPanel(data), BorderLayout.CENTER);

    JPanel legendPanel = new JPanel(new GridLayout(0, 2, 8, 4));
    legendPanel.setOpaque(false);
    legendPanel.setBorder(BorderFactory.createEmptyBorder(10, 16, 5, 16));
    for (var e : data) {
      JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
      item.setOpaque(false);
      JLabel colorBox = new JLabel("   ");
      colorBox.setOpaque(true);
      colorBox.setBackground(colorForName(e.getKey()));
      colorBox.setPreferredSize(new Dimension(14, 14));
      JLabel lbl = new JLabel(e.getKey());
      lbl.setForeground(Tema.METIN);
      lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
      item.add(colorBox);
      item.add(lbl);
      legendPanel.add(item);
    }
    
    JPanel bottomWrapper = new JPanel(new BorderLayout());
    bottomWrapper.setOpaque(false);
    bottomWrapper.add(legendPanel, BorderLayout.CENTER);
    donutCard.add(bottomWrapper, BorderLayout.SOUTH);


    JPanel tableCard = new RoundedPanel();
    tableCard.setLayout(new BorderLayout());
    JLabel lblOzet = new JLabel("Özet");
    lblOzet.setForeground(Tema.METIN);
    lblOzet.setFont(Tema.H2);
    lblOzet.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    tableCard.add(lblOzet, BorderLayout.NORTH);

    String[] cols = {"Mood Adı","Kayıt","Yüzde"};
    String[][] rows = new String[data.size()][3];
    for (int i=0;i<data.size();i++) {
      var e = data.get(i);
      int pct = total==0?0:(int)Math.round(e.getValue()*100.0/total);
      rows[i] = new String[]{e.getKey(), String.valueOf(e.getValue()), pct+"%"};
    }
    JTable table = new JTable(rows, cols);
    table.setRowHeight(32);
    table.setForeground(Tema.METIN);
    table.setBackground(Tema.PANEL);
    table.setGridColor(Tema.ARKAPLAN);
    table.setShowVerticalLines(false);
    table.setFont(Tema.GOVDE);
    table.getTableHeader().setBackground(Tema.ARKAPLAN);
    table.getTableHeader().setForeground(Tema.ALT_METIN);
    table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
    JScrollPane sp = new JScrollPane(table);
    sp.getViewport().setBackground(Tema.PANEL);
    sp.setBorder(BorderFactory.createEmptyBorder());
    tableCard.add(sp, BorderLayout.CENTER);


    JPanel weekMoodCard = new RoundedPanel();
    weekMoodCard.setLayout(new GridBagLayout());
    weekMoodCard.setBorder(BorderFactory.createLineBorder(Tema.VURGU, 2, true));
    
    if (topMood != null) {
      JLabel icon = new JLabel(iconFor(topMood), SwingConstants.CENTER);
      icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
      
      JLabel title = new JLabel(topMood.toUpperCase(), SwingConstants.CENTER);
      title.setForeground(Tema.METIN);
      title.setFont(Tema.H1);
      
      JLabel sub = new JLabel("<html><center>Bu hafta en baskın<br>ruh halin bu!</center></html>", SwingConstants.CENTER);
      sub.setForeground(Tema.ALT_METIN);
      sub.setFont(Tema.GOVDE);
      
      GridBagConstraints gbc = new GridBagConstraints();
      gbc.gridx = 0; gbc.gridy = 0;
      gbc.insets = new Insets(0, 0, 10, 0);
      weekMoodCard.add(icon, gbc);
      
      gbc.gridy = 1;
      gbc.insets = new Insets(0, 0, 20, 0);
      weekMoodCard.add(title, gbc);
      
      gbc.gridy = 2;
      gbc.insets = new Insets(0, 0, 0, 0);
      weekMoodCard.add(sub, gbc);
    } else {
      JLabel empty = new JLabel("Veri Yok", SwingConstants.CENTER);
      empty.setForeground(Tema.ALT_METIN);
      weekMoodCard.add(empty, new GridBagConstraints());
    }

    center.add(donutCard);
    center.add(tableCard);
    center.add(weekMoodCard);
    root.add(center, BorderLayout.CENTER);

    JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 16));
    actions.setBackground(Tema.ARKAPLAN);
    
    Dimension btnSize = new Dimension(220, 50);
    Font btnFont = new Font("Segoe UI", Font.BOLD, 16);

    ModernButton btnDownload = new ModernButton("Raporu İndir");
    Tema.birincilButon(btnDownload);
    btnDownload.setFont(btnFont);
    btnDownload.setPreferredSize(btnSize);
    
    ModernButton btnBack = new ModernButton("Ana Sayfaya Dön");
    Tema.birincilButon(btnBack);
    btnBack.setFont(btnFont);
    btnBack.setPreferredSize(btnSize);
    
    actions.add(btnDownload);
    actions.add(btnBack);
    root.add(actions, BorderLayout.SOUTH);

    setContentPane(root);
    Tema.uygulaTutarlıPencere(this, 0.78, 0.75);
    Tema.izleBoyut(this);
    Tema.makeResponsive(this);
    

    final int finalTotal = total;
    final String finalTopMood = topMood;

    btnDownload.addActionListener(e -> downloadReport(data, finalTotal, finalTopMood));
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

  private void downloadReport(List<AbstractMap.SimpleEntry<String,Integer>> data, int total, String topMood) {

    Color oldBg = UIManager.getColor("Panel.background");
    Color oldFg = UIManager.getColor("Label.foreground");
    
    try {
        UIManager.put("Panel.background", Tema.PANEL);
        UIManager.put("Label.foreground", Tema.METIN);
        UIManager.put("List.background", Tema.ARKAPLAN);
        UIManager.put("List.foreground", Tema.METIN);
        UIManager.put("TextField.background", Tema.ARKAPLAN);
        UIManager.put("TextField.foreground", Tema.METIN);
        UIManager.put("ComboBox.background", Tema.ARKAPLAN);
        UIManager.put("ComboBox.foreground", Tema.METIN);
        UIManager.put("Button.background", Tema.VURGU);
        UIManager.put("Button.foreground", Color.BLACK);
        
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Raporu Kaydet");
        chooser.setSelectedFile(new File("haftalik_mood_raporu.txt"));
        

        SwingUtilities.updateComponentTreeUI(chooser);

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try (FileWriter writer = new FileWriter(file)) {
                StringBuilder sb = new StringBuilder();
                sb.append("MOODIFY - HAFTALIK MOOD ANALİZİ\n");
                sb.append("=================================\n\n");
                sb.append(String.format("Tarih: %s\n\n", java.time.LocalDate.now()));
                
                sb.append("MOOD DAĞILIMI\n");
                sb.append("---------------------------------\n");
                for (var e : data) {
                    int pct = total == 0 ? 0 : (int)Math.round(e.getValue() * 100.0 / total);
                    sb.append(String.format("%-15s : %d kayıt (%%%d)\n", e.getKey(), e.getValue(), pct));
                }
                sb.append("---------------------------------\n");
                sb.append(String.format("TOPLAM KAYIT    : %d\n\n", total));
                
                if (topMood != null) {
                    sb.append("HAFTANIN MODU\n");
                    sb.append("---------------------------------\n");
                    sb.append("Bu hafta en baskın ruh haliniz: ").append(topMood.toUpperCase()).append("\n");
                }
                
                writer.write(sb.toString());
                

                UIManager.put("OptionPane.background", Tema.PANEL);
                UIManager.put("Panel.background", Tema.PANEL);
                UIManager.put("OptionPane.messageForeground", Tema.METIN);
                
                JOptionPane.showMessageDialog(this, "Rapor başarıyla kaydedildi:\n" + file.getAbsolutePath(), "Başarılı", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Rapor kaydedilemedi: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    } finally {
        if (oldBg != null) UIManager.put("Panel.background", oldBg);
        if (oldFg != null) UIManager.put("Label.foreground", oldFg);
    }
  }

  private String iconFor(String modAdi) {
    String a = modAdi.toLowerCase();
    if (a.contains("mutlu")) return "🙂";
    if (a.contains("hüz") || a.contains("üzg")) return "☹";
    if (a.contains("sakin")) return "〰";
    if (a.contains("enerjik")) return "⚡";
    if (a.contains("odak")) return "🎯";
    return "😊";
  }

  static class DonutChartPanel extends JPanel {
    private final List<AbstractMap.SimpleEntry<String,Integer>> data;
    DonutChartPanel(List<AbstractMap.SimpleEntry<String,Integer>> d){ this.data=d; setOpaque(false); }
    protected void paintComponent(Graphics g) {
      super.paintComponent(g);
      Graphics2D g2=(Graphics2D)g.create();
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      int w=getWidth(), h=getHeight();
      int size=Math.min(w,h)-40;
      int x=(w-size)/2, y=(h-size)/2;
      int total=0; for(var e:data) total+=e.getValue();
      int start=90;
      for(int i=0;i<data.size();i++){
        int val=data.get(i).getValue();
        int angle= total==0?0:(int)Math.round(val*360.0/total);
        g2.setColor(RaporlarPenceresi.colorForName(data.get(i).getKey()));
        g2.fillArc(x,y,size,size,start,-angle);
        start-=angle;
      }
      g2.setColor(getParent().getBackground());
      int inner=(int)(size*0.58);
      g2.fillOval(x+(size-inner)/2, y+(size-inner)/2, inner, inner);
      g2.dispose();
    }
  }
  public static java.awt.Color colorForName(String name) {
    String a = name.toLowerCase();
    // Green Theme Palette
    if (a.contains("enerj")) return new java.awt.Color(29, 185, 84); // Main Green
    if (a.contains("mutlu")) return new java.awt.Color(245, 155, 35); // Orange
    if (a.contains("sakin") || a.contains("calm") || a.contains("lo-fi") || a.contains("lo‑fi")) return new java.awt.Color(70, 135, 211); // Blue
    if (a.contains("üzg") || a.contains("hüz") || a.contains("duygusal")) return new java.awt.Color(100, 100, 100); // Grey
    if (a.contains("odak")) return new java.awt.Color(45, 150, 155); // Teal
    return new java.awt.Color(29, 185, 84); // Default Green
  }
}
