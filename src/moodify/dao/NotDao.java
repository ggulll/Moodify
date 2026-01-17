package moodify.dao;

import moodify.util.Veritabani;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotDao {

  public NotDao() {
  }

  public String getNot(int kullaniciId, int sarkiId) {
    String sql = "SELECT not_icerigi FROM SarkiNotlari WHERE kullanici_id = ? AND sarki_id = ?";
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setInt(1, kullaniciId);
      ps.setInt(2, sarkiId);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) return rs.getString(1);
        return "";
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  public void kaydetNot(int kullaniciId, int sarkiId, String icerik) {
    String sql = 
      "MERGE SarkiNotlari AS target " +
      "USING (SELECT ? AS kid, ? AS sid) AS source " +
      "ON (target.kullanici_id = source.kid AND target.sarki_id = source.sid) " +
      "WHEN MATCHED THEN " +
      "  UPDATE SET not_icerigi = ?, tarih = SYSDATETIME() " +
      "WHEN NOT MATCHED THEN " +
      "  INSERT (kullanici_id, sarki_id, not_icerigi) VALUES (?, ?, ?);";
      
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setInt(1, kullaniciId);
      ps.setInt(2, sarkiId);
      ps.setString(3, icerik);
      ps.setInt(4, kullaniciId);
      ps.setInt(5, sarkiId);
      ps.setString(6, icerik);
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  public void silNot(int kullaniciId, int sarkiId) {
    String sql = "DELETE FROM SarkiNotlari WHERE kullanici_id = ? AND sarki_id = ?";
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setInt(1, kullaniciId);
      ps.setInt(2, sarkiId);
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  public List<Object[]> getNotluSarkilar(int kullaniciId) {
    String sql = 
      "SELECT s.sarki_id, s.sarki_adi, s.sanatci, sn.not_icerigi " +
      "FROM SarkiNotlari sn " +
      "JOIN Sarkilar s ON s.sarki_id = sn.sarki_id " +
      "WHERE sn.kullanici_id = ? " +
      "ORDER BY sn.tarih DESC";
    List<Object[]> out = new ArrayList<>();
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setInt(1, kullaniciId);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          out.add(new Object[]{ rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4) });
        }
      }
      return out;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
}
