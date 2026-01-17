package moodify.util;

import java.awt.Color;
import java.awt.Font;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.border.Border;

public final class Tema {
  public static final Color ARKAPLAN = new Color(18, 18, 18);
  public static final Color PANEL = new Color(28, 28, 28);
  public static final Color METIN = new Color(245, 245, 245);
  public static final Color ALT_METIN = new Color(180, 180, 180);

  public static final Color VURGU = new Color(29, 185, 84); // #1DB954
  public static final Color VURGU_DARK = new Color(22, 143, 64);

  public static final Font H1 = new Font("Segoe UI", Font.BOLD, 24);
  public static final Font H2 = new Font("Segoe UI", Font.BOLD, 18);
  public static final Font GOVDE = new Font("Segoe UI", Font.PLAIN, 13);

  public static Border vurguluCizgi() {
    return BorderFactory.createCompoundBorder(
      BorderFactory.createLineBorder(VURGU, 2, true),
      BorderFactory.createEmptyBorder(8, 10, 8, 10)
    );
  }

  public static void birincilButon(JButton b) {
    b.setBackground(VURGU);
    b.setForeground(Color.BLACK);
    b.setFont(new Font("Segoe UI", Font.BOLD, 14));
    b.setFocusPainted(false);
    b.setBorder(BorderFactory.createCompoundBorder(
      BorderFactory.createLineBorder(VURGU_DARK, 2, true),
      BorderFactory.createEmptyBorder(8, 16, 8, 16)
    ));
  }

  public static void ikincilButon(JButton b) {
    b.setForeground(VURGU);
    b.setBackground(PANEL);
    b.setFont(new Font("Segoe UI", Font.BOLD, 14));
    b.setFocusPainted(false);
    b.setBorder(BorderFactory.createCompoundBorder(
      BorderFactory.createLineBorder(VURGU, 2, true),
      BorderFactory.createEmptyBorder(8, 16, 8, 16)
    ));
  }

  public static void alan(JTextField f) {
    f.setFont(GOVDE);
    f.setForeground(METIN);
    f.setBackground(PANEL);
    f.setCaretColor(METIN);
    f.setBorder(vurguluCizgi());
  }

  public static void uygula(JComponent c) {
    c.setBackground(ARKAPLAN);
    c.setForeground(METIN);
    c.setFont(GOVDE);
  }

  public static void etiketYumusat(JLabel l) {
    l.setOpaque(true);
    l.setBackground(PANEL);
    l.setForeground(METIN);
    l.setBorder(BorderFactory.createCompoundBorder(
      BorderFactory.createLineBorder(VURGU, 1, true),
      BorderFactory.createEmptyBorder(6, 10, 6, 10)
    ));
  }

  public static int ekranGenislik() {
    return Toolkit.getDefaultToolkit().getScreenSize().width;
  }
  public static int ekranYukseklik() {
    return Toolkit.getDefaultToolkit().getScreenSize().height;
  }
  public static Dimension oranliBoyut(double wRatio, double hRatio) {
    int w = (int) Math.round(ekranGenislik() * wRatio);
    int h = (int) Math.round(ekranYukseklik() * hRatio);
    return new Dimension(w, h);
  }
  private static Dimension SON_BOYUT;

  public static void uygulaTutarlıPencere(Window w, double wRatio, double hRatio) {
    Dimension d = SON_BOYUT != null ? SON_BOYUT : oranliBoyut(wRatio, hRatio);
    w.setSize(d);
    w.setLocationRelativeTo(null);
  }

  public static void izleBoyut(Window w) {
    w.addComponentListener(new ComponentAdapter() {
      public void componentResized(ComponentEvent e) {
        SON_BOYUT = w.getSize();
      }
    });
  }

  public static void makeResponsive(Window window) {
    window.addComponentListener(new ComponentAdapter() {
      @Override
      public void componentResized(ComponentEvent e) {
        updateResponsiveUI(window, window.getWidth());
      }
    });
  }

  private static void updateResponsiveUI(java.awt.Component comp, int width) {
    if (comp instanceof java.awt.Container) {
      for (java.awt.Component child : ((java.awt.Container) comp).getComponents()) {
        updateResponsiveUI(child, width);
      }
    }

    if (comp instanceof JComponent) {
      JComponent jc = (JComponent) comp;
      
      if (width <= 0) return;



      float ratio = (float) width / 800f;
      
      // Clamp ratio to avoid illegible sizes, but allow significant growth
      if (ratio < 0.7f) ratio = 0.7f;
      if (ratio > 3.0f) ratio = 3.0f;

      // Capture original values on first run
      if (jc.getClientProperty("originalFont") == null && jc.getFont() != null) {
          jc.putClientProperty("originalFont", jc.getFont());
      }
      if (jc.getClientProperty("originalPrefSize") == null && jc.isPreferredSizeSet()) {
          jc.putClientProperty("originalPrefSize", jc.getPreferredSize());
      }
      if (jc.getClientProperty("originalMaxSize") == null && jc.isMaximumSizeSet()) {
          jc.putClientProperty("originalMaxSize", jc.getMaximumSize());
      }
      if (jc.getClientProperty("originalMinSize") == null && jc.isMinimumSizeSet()) {
          jc.putClientProperty("originalMinSize", jc.getMinimumSize());
      }


      Font originalFont = (Font) jc.getClientProperty("originalFont");
      if (originalFont != null) {
        float newSize = originalFont.getSize2D() * ratio;
        Font currentFont = jc.getFont();
        if (currentFont != null && Math.abs(newSize - currentFont.getSize2D()) > 0.2f) {
          jc.setFont(originalFont.deriveFont(newSize));
        }
      }


      // Preferred Size
      if (jc.getClientProperty("originalPrefSize") != null) {
         Dimension origPref = (Dimension) jc.getClientProperty("originalPrefSize");
         jc.setPreferredSize(scaleDimension(origPref, ratio));
      }
      
      // Maximum Size
      if (jc.getClientProperty("originalMaxSize") != null) {
         Dimension origMax = (Dimension) jc.getClientProperty("originalMaxSize");
         jc.setMaximumSize(scaleDimension(origMax, ratio));
      }

      // Minimum Size
      if (jc.getClientProperty("originalMinSize") != null) {
         Dimension origMin = (Dimension) jc.getClientProperty("originalMinSize");
         jc.setMinimumSize(scaleDimension(origMin, ratio));
      }
    }
  }

  private static Dimension scaleDimension(Dimension orig, float ratio) {
      int w = orig.width;
      int h = orig.height;
      
      if (w != Integer.MAX_VALUE && w > 0) {
          w = Math.round(w * ratio);
      }
      if (h != Integer.MAX_VALUE && h > 0) {
          h = Math.round(h * ratio);
      }
      return new Dimension(w, h);
  }
}
