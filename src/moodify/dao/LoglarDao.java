package moodify.dao;

import moodify.util.Veritabani;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

public class LoglarDao {
  public void ekle(Integer kullaniciId, String islem) {
    String sql = "INSERT INTO Loglar(kullanici_id, islem, tarih) VALUES (?, ?, SYSDATETIME())";
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(sql)) {
      if (kullaniciId == null) ps.setNull(1, Types.INTEGER); else ps.setInt(1, kullaniciId);
      ps.setString(2, islem);
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
}

