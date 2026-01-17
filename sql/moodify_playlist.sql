USE Moodify;
GO

IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'Playlists')
BEGIN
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
END
GO

IF NOT EXISTS (SELECT 1 FROM sys.tables WHERE name = 'PlaylistOgeleri')
BEGIN
  CREATE TABLE PlaylistOgeleri (
    playlist_id INT NOT NULL,
    sarki_id INT NOT NULL,
    eklenme_tarihi DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    CONSTRAINT PK_PlaylistOgeleri PRIMARY KEY (playlist_id, sarki_id),
    CONSTRAINT FK_PO_Playlists FOREIGN KEY (playlist_id) REFERENCES Playlists(playlist_id) ON DELETE CASCADE,
    CONSTRAINT FK_PO_Sarkilar FOREIGN KEY (sarki_id) REFERENCES Sarkilar(sarki_id)
  );
END
GO
