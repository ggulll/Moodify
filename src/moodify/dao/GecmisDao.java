package moodify.dao;

import moodify.util.Veritabani;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class GecmisDao {
  public int yediGundenEskiSil(int kullaniciId) {
    String sql = "DELETE FROM RuhHaliGecmisi WHERE kullanici_id = ? AND tarih < DATEADD(day, -7, SYSDATETIME())";
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setInt(1, kullaniciId);
      return ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
}

