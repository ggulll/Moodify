package moodify;

import moodify.ui.GirisPenceresi;
import javax.swing.SwingUtilities;

public class Ana {
  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> new GirisPenceresi().setVisible(true));
  }
}

