package moodify.dao;

import moodify.util.Veritabani;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class RaporDao {
  private final LoglarDao logs = new LoglarDao();

  public boolean haftalikRaporOlustur(int kullaniciId) {
    String topSql = "SELECT TOP 1 r.mod_id, COUNT(*) AS mod_sayisi FROM RuhHaliGecmisi r WHERE r.kullanici_id = ? AND r.tarih >= DATEADD(day, -7, SYSDATETIME()) GROUP BY r.mod_id ORDER BY mod_sayisi DESC";
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(topSql)) {
      ps.setInt(1, kullaniciId);
      try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next()) return false;
        int modId = rs.getInt(1);
        int count = rs.getInt(2);
        String ins = "INSERT INTO HaftalikRapor(kullanici_id, baskin_mod, mod_sayisi, rapor_tarihi) VALUES (?, ?, ?, SYSDATETIME())";
        try (PreparedStatement insPs = c.prepareStatement(ins)) {
          insPs.setInt(1, kullaniciId);
          insPs.setInt(2, modId);
          insPs.setInt(3, count);
          insPs.executeUpdate();
        }
        logs.ekle(kullaniciId, "Haftalık rapor oluşturuldu");
        return true;
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  public java.util.List<java.util.AbstractMap.SimpleEntry<String, Integer>> haftalikDagilim(int kullaniciId) {
    String sql = "SELECT m.mod_adi, COUNT(*) AS sayi FROM RuhHaliGecmisi r JOIN Modlar m ON m.mod_id = r.mod_id WHERE r.kullanici_id = ? AND r.tarih >= DATEADD(day, -7, SYSDATETIME()) GROUP BY m.mod_adi ORDER BY sayi DESC";
    java.util.List<java.util.AbstractMap.SimpleEntry<String, Integer>> out = new java.util.ArrayList<>();
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setInt(1, kullaniciId);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) out.add(new java.util.AbstractMap.SimpleEntry<>(rs.getString(1), rs.getInt(2)));
      }
      return out;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
}
