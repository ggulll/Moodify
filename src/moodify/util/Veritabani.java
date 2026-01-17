package moodify.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Veritabani {
  private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=Moodify;encrypt=false";
  private static final String KULLANICI = "sa";
  private static final String SIFRE = "1";

  static {
    try {
      Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
    } catch (ClassNotFoundException e) {
      throw new RuntimeException(e);
    }
  }

  private Veritabani() {}

  public static Connection baglanti() throws SQLException {
    return DriverManager.getConnection(URL, KULLANICI, SIFRE);
  }
}

