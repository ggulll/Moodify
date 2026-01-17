package moodify.model;

public class Mod {
  public final int id;
  public final String ad;
  public Mod(int id, String ad) { this.id = id; this.ad = ad; }
  public String toString() { return ad; }
}

