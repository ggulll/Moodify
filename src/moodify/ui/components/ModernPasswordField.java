package moodify.ui.components;

import moodify.util.Tema;
import javax.swing.JPasswordField;
import java.awt.*;

public class ModernPasswordField extends JPasswordField {
  private String placeholder = "";
  public ModernPasswordField(int cols) { super(cols); setOpaque(false); setBorder(null); }
  public void setPlaceholder(String p) { this.placeholder = p; repaint(); }
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    int w = getWidth(), h = getHeight();
    g2.setColor(Tema.PANEL);
    g2.fillRoundRect(0, 0, w, h, 12, 12);
    Color border = hasFocus() ? Tema.VURGU : new Color(80, 80, 80);
    g2.setColor(border);
    g2.setStroke(new BasicStroke(2f));
    g2.drawRoundRect(0, 0, w-1, h-1, 12, 12);
    g2.dispose();
    super.paintComponent(g);
    if (getPassword().length == 0 && placeholder != null && !placeholder.isEmpty()) {
      Graphics2D g3 = (Graphics2D) g.create();
      g3.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      g3.setColor(Tema.ALT_METIN);
      g3.setFont(getFont());
      Insets ins = getInsets();
      g3.drawString(placeholder, ins.left + 8, h/2 + 5);
      g3.dispose();
    }
  }
  public Insets getInsets() { return new Insets(8, 12, 8, 12); }
}
