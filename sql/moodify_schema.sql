CREATE DATABASE Moodify;
GO
USE Moodify;
GO

CREATE TABLE Kullanicilar (
  kullanici_id INT IDENTITY(1,1) PRIMARY KEY,
  kullanici_adi NVARCHAR(50) NOT NULL,
  sifre NVARCHAR(256) NOT NULL,
  email NVARCHAR(255) NOT NULL UNIQUE,
  kayit_tarihi DATETIME2 NOT NULL DEFAULT SYSDATETIME()
);

CREATE TABLE Modlar (
  mod_id INT IDENTITY(1,1) PRIMARY KEY,
  mod_adi NVARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE Sarkilar (
  sarki_id INT IDENTITY(1,1) PRIMARY KEY,
  sarki_adi NVARCHAR(200) NOT NULL,
  sanatci NVARCHAR(200) NOT NULL,
  mod_id INT NOT NULL,
  CONSTRAINT FK_Sarkilar_Modlar FOREIGN KEY (mod_id) REFERENCES Modlar(mod_id)
);
CREATE INDEX IX_Sarkilar_Mod ON Sarkilar(mod_id);

CREATE TABLE RuhHaliGecmisi (
  kayit_id INT IDENTITY(1,1) PRIMARY KEY,
  kullanici_id INT NOT NULL,
  mod_id INT NOT NULL,
  tarih DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
  CONSTRAINT FK_RHG_Kullanici FOREIGN KEY (kullanici_id) REFERENCES Kullanicilar(kullanici_id),
  CONSTRAINT FK_RHG_Mod FOREIGN KEY (mod_id) REFERENCES Modlar(mod_id)
);
CREATE INDEX IX_RHG_KullaniciTarih ON RuhHaliGecmisi(kullanici_id, tarih);

CREATE TABLE HaftalikRapor (
  rapor_id INT IDENTITY(1,1) PRIMARY KEY,
  kullanici_id INT NOT NULL,
  baskin_mod INT NOT NULL,
  mod_sayisi INT NOT NULL,
  rapor_tarihi DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
  CONSTRAINT FK_Rapor_Kullanici FOREIGN KEY (kullanici_id) REFERENCES Kullanicilar(kullanici_id),
  CONSTRAINT FK_Rapor_Mod FOREIGN KEY (baskin_mod) REFERENCES Modlar(mod_id)
);

CREATE TABLE Loglar (
  log_id INT IDENTITY(1,1) PRIMARY KEY,
  kullanici_id INT NULL,
  islem NVARCHAR(200) NOT NULL,
  tarih DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
  CONSTRAINT FK_Loglar_Kullanici FOREIGN KEY (kullanici_id) REFERENCES Kullanicilar(kullanici_id) ON DELETE SET NULL
);
CREATE INDEX IX_Loglar_KullaniciTarih ON Loglar(kullanici_id, tarih);

CREATE TABLE Playlists (
  playlist_id INT IDENTITY(1,1) PRIMARY KEY,
  kullanici_id INT NOT NULL,
  mod_id INT NOT NULL,
  ad NVARCHAR(200) NOT NULL,
  olusturulma_tarihi DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
  CONSTRAINT FK_Playlists_Kullanici FOREIGN KEY (kullanici_id) REFERENCES Kullanicilar(kullanici_id),
  CONSTRAINT FK_Playlists_Mod FOREIGN KEY (mod_id) REFERENCES Modlar(mod_id)
);
CREATE INDEX IX_Playlists_Kullanici ON Playlists(kullanici_id);

CREATE TABLE SarkiNotlari (
  kullanici_id INT NOT NULL,
  sarki_id INT NOT NULL,
  not_icerigi NVARCHAR(MAX),
  tarih DATETIME2 DEFAULT SYSDATETIME(),
  CONSTRAINT PK_SarkiNotlari PRIMARY KEY (kullanici_id, sarki_id),
  CONSTRAINT FK_SN_Kullanicilar FOREIGN KEY (kullanici_id) REFERENCES Kullanicilar(kullanici_id) ON DELETE CASCADE,
  CONSTRAINT FK_SN_Sarkilar FOREIGN KEY (sarki_id) REFERENCES Sarkilar(sarki_id) ON DELETE CASCADE
);

