package moodify.ui.components;

import moodify.util.Tema;
import javax.swing.JButton;
import java.awt.*;

public class ModernButton extends JButton {
  public ModernButton(String text) { super(text); setFocusPainted(false); setContentAreaFilled(false); }
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    int w = getWidth(), h = getHeight();
    Color start = Tema.VURGU_DARK;
    Color end = Tema.VURGU;
    if (getModel().isRollover()) { start = Tema.VURGU; end = Tema.VURGU; }
    GradientPaint gp = new GradientPaint(0, 0, start, 0, h, end);
    g2.setPaint(gp);
    g2.fillRoundRect(0, 0, w, h, 14, 14);
    g2.setColor(new Color(0,0,0,60));
    g2.drawRoundRect(0, 0, w-1, h-1, 14, 14);
    g2.dispose();
    super.paintComponent(g);
  }
  public Insets getInsets() { return new Insets(10, 20, 10, 20); }
}

