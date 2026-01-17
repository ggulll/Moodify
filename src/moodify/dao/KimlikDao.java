package moodify.dao;

import moodify.util.Veritabani;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class KimlikDao {
  public Integer dogrula(String kimlik, String sifre) {
    String sql = "SELECT kullanici_id FROM Kullanicilar WHERE (kullanici_adi = ? OR email = ?) AND sifre = ?";
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, kimlik);
      ps.setString(2, kimlik);
      ps.setString(3, sifre);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) return rs.getInt(1);
        return null;
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
}
