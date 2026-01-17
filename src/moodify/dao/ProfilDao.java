package moodify.dao;

import moodify.util.Veritabani;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProfilDao {

  public ProfilDao() {
    ensureTables();
  }

  private void ensureTables() {
    String sql1 = 
      "IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'BegenilenSarkilar') " +
      "BEGIN " +
      "  CREATE TABLE BegenilenSarkilar (" +
      "    kullanici_id INT NOT NULL," +
      "    sarki_id INT NOT NULL," +
      "    tarih DATETIME2 NOT NULL DEFAULT SYSDATETIME()," +
      "    CONSTRAINT PK_BegenilenSarkilar PRIMARY KEY (kullanici_id, sarki_id)," +
      "    CONSTRAINT FK_BS_Kullanicilar FOREIGN KEY (kullanici_id) REFERENCES Kullanicilar(kullanici_id) ON DELETE CASCADE," +
      "    CONSTRAINT FK_BS_Sarkilar FOREIGN KEY (sarki_id) REFERENCES Sarkilar(sarki_id) ON DELETE CASCADE" +
      "  ); " +
      "END";
      
    String sql2 = 
      "IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'PaylasilanSarkilar') " +
      "BEGIN " +
      "  CREATE TABLE PaylasilanSarkilar (" +
      "    kullanici_id INT NOT NULL," +
      "    sarki_id INT NOT NULL," +
      "    tarih DATETIME2 NOT NULL DEFAULT SYSDATETIME()," +
      "    CONSTRAINT PK_PaylasilanSarkilar PRIMARY KEY (kullanici_id, sarki_id)," +
      "    CONSTRAINT FK_PS_Kullanicilar FOREIGN KEY (kullanici_id) REFERENCES Kullanicilar(kullanici_id) ON DELETE CASCADE," +
      "    CONSTRAINT FK_PS_Sarkilar FOREIGN KEY (sarki_id) REFERENCES Sarkilar(sarki_id) ON DELETE CASCADE" +
      "  ); " +
      "END";

    try (Connection c = Veritabani.baglanti();
         Statement st = c.createStatement()) {
      st.execute(sql1);
      st.execute(sql2);
    } catch (SQLException e) {
      throw new RuntimeException("Profil tablolari olusturulamadi: " + e.getMessage(), e);
    }
  }

  public void begen(int kullaniciId, int sarkiId) {
    String sql = "IF NOT EXISTS (SELECT 1 FROM BegenilenSarkilar WHERE kullanici_id = ? AND sarki_id = ?) " +
                 "INSERT INTO BegenilenSarkilar (kullanici_id, sarki_id) VALUES (?, ?)";
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setInt(1, kullaniciId);
      ps.setInt(2, sarkiId);
      ps.setInt(3, kullaniciId);
      ps.setInt(4, sarkiId);
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  public void begeniyiKaldir(int kullaniciId, int sarkiId) {
    String sql = "DELETE FROM BegenilenSarkilar WHERE kullanici_id = ? AND sarki_id = ?";
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setInt(1, kullaniciId);
      ps.setInt(2, sarkiId);
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
  
  public boolean begenildiMi(int kullaniciId, int sarkiId) {
    String sql = "SELECT 1 FROM BegenilenSarkilar WHERE kullanici_id = ? AND sarki_id = ?";
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setInt(1, kullaniciId);
      ps.setInt(2, sarkiId);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next();
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  public void paylas(int kullaniciId, int sarkiId) {
    String sql = "IF NOT EXISTS (SELECT 1 FROM PaylasilanSarkilar WHERE kullanici_id = ? AND sarki_id = ?) " +
                 "INSERT INTO PaylasilanSarkilar (kullanici_id, sarki_id) VALUES (?, ?)";
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setInt(1, kullaniciId);
      ps.setInt(2, sarkiId);
      ps.setInt(3, kullaniciId);
      ps.setInt(4, sarkiId);
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  public void paylasimiKaldir(int kullaniciId, int sarkiId) {
    String sql = "DELETE FROM PaylasilanSarkilar WHERE kullanici_id = ? AND sarki_id = ?";
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setInt(1, kullaniciId);
      ps.setInt(2, sarkiId);
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
  
  public boolean paylasildiMi(int kullaniciId, int sarkiId) {
    String sql = "SELECT 1 FROM PaylasilanSarkilar WHERE kullanici_id = ? AND sarki_id = ?";
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setInt(1, kullaniciId);
      ps.setInt(2, sarkiId);
      try (ResultSet rs = ps.executeQuery()) {
        return rs.next();
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  public List<Object[]> getBegenilenSarkilar(int kullaniciId) {
    String sql = 
      "SELECT s.sarki_id, s.sarki_adi, s.sanatci, bs.tarih " +
      "FROM BegenilenSarkilar bs " +
      "JOIN Sarkilar s ON s.sarki_id = bs.sarki_id " +
      "WHERE bs.kullanici_id = ? " +
      "ORDER BY bs.tarih DESC";
    return getSarkilar(kullaniciId, sql);
  }

  public List<Object[]> getPaylasilanSarkilar(int kullaniciId) {
    String sql = 
      "SELECT s.sarki_id, s.sarki_adi, s.sanatci, ps.tarih " +
      "FROM PaylasilanSarkilar ps " +
      "JOIN Sarkilar s ON s.sarki_id = ps.sarki_id " +
      "WHERE ps.kullanici_id = ? " +
      "ORDER BY ps.tarih DESC";
    return getSarkilar(kullaniciId, sql);
  }
  
  private List<Object[]> getSarkilar(int kullaniciId, String sql) {
    List<Object[]> out = new ArrayList<>();
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setInt(1, kullaniciId);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          out.add(new Object[]{ rs.getInt(1), rs.getString(2), rs.getString(3), rs.getTimestamp(4) });
        }
      }
      return out;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
}
