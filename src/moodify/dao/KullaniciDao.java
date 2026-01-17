package moodify.dao;

import moodify.util.Veritabani;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class KullaniciDao {
  public int olustur(String kullaniciAdi, String sifre, String email) {
    String sql = "INSERT INTO Kullanicilar(kullanici_adi, sifre, email) VALUES (?, ?, ?)";
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setString(1, kullaniciAdi);
      ps.setString(2, sifre);
      ps.setString(3, email);
      return ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  public String adSoyadVeyaKullaniciAdi(int kullaniciId) {
    String sql = "SELECT kullanici_adi FROM Kullanicilar WHERE kullanici_id = ?";
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setInt(1, kullaniciId);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) return rs.getString(1);
        return "Kullanıcı";
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
}
