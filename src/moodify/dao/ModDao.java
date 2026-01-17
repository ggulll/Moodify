package moodify.dao;

import moodify.util.Veritabani;
import moodify.model.Mod;
import moodify.model.Sarki;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ModDao {
  public List<Mod> liste() {
    String sql = "SELECT mod_id, mod_adi FROM Modlar ORDER BY mod_adi";
    List<Mod> out = new ArrayList<>();
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {
      while (rs.next()) out.add(new Mod(rs.getInt(1), rs.getString(2)));
      return out;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  public void moodKaydet(int kullaniciId, int modId) {
    String sql = "INSERT INTO RuhHaliGecmisi(kullanici_id, mod_id, tarih) VALUES (?, ?, SYSDATETIME())";
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setInt(1, kullaniciId);
      ps.setInt(2, modId);
      ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }

  public List<Sarki> onerilenSarkilar(int modId) {
    String sql = "SELECT sarki_adi, sanatci FROM Sarkilar WHERE mod_id = ? ORDER BY sarki_adi";
    List<Sarki> out = new ArrayList<>();
    try (Connection c = Veritabani.baglanti();
         PreparedStatement ps = c.prepareStatement(sql)) {
      ps.setInt(1, modId);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) out.add(new Sarki(rs.getString(1), rs.getString(2)));
      }
      return out;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
}

