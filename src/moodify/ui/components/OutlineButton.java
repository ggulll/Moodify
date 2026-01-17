package moodify.ui.components;

import moodify.util.Tema;
import javax.swing.JButton;
import java.awt.*;

public class OutlineButton extends JButton {
  public OutlineButton(String text) { super(text); setFocusPainted(false); setContentAreaFilled(false); setForeground(Tema.METIN); setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14)); }
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    int w = getWidth(), h = getHeight();
    Color fill = getModel().isRollover() ? new Color(0, 200, 120, 40) : Tema.ARKAPLAN;
    g2.setColor(fill);
    g2.fillRoundRect(0, 0, w, h, 14, 14);
    g2.setColor(Tema.VURGU);
    g2.setStroke(new BasicStroke(2f));
    g2.drawRoundRect(0, 0, w-1, h-1, 14, 14);
    g2.dispose();
    super.paintComponent(g);
  }
  public Insets getInsets() { return new Insets(10, 20, 10, 20); }
}
