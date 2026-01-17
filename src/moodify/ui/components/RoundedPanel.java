package moodify.ui.components;

import moodify.util.Tema;
import javax.swing.JPanel;
import java.awt.*;

public class RoundedPanel extends JPanel {
  public RoundedPanel() { setOpaque(false); }
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    int w = getWidth(), h = getHeight();
    g2.setColor(new Color(0,0,0,60));
    g2.fillRoundRect(4, 6, w-8, h-8, 18, 18);
    g2.setColor(Tema.PANEL);
    g2.fillRoundRect(0, 0, w-8, h-8, 18, 18);
    g2.dispose();
    super.paintComponent(g);
  }
  public Insets getInsets() { return new Insets(18, 18, 18, 18); }
}

