package moodify.model;

public class Sarki {
  public final String ad;
  public final String sanatci;
  public Sarki(String ad, String sanatci) { this.ad = ad; this.sanatci = sanatci; }
  public String toString() { return ad + " — " + sanatci; }
}

