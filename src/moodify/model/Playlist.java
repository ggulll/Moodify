package moodify.model;

public class Playlist {
  public final int id;
  public final String ad;
  public final int modId;

  public Playlist(int id, String ad, int modId) {
    this.id = id;
    this.ad = ad;
    this.modId = modId;
  }

  public String toString() { return ad; }
}

