USE Moodify;
GO

IF NOT EXISTS (SELECT 1 FROM Modlar WHERE mod_adi = N'Mutlu')
  INSERT INTO Modlar(mod_adi) VALUES (N'Mutlu');
IF NOT EXISTS (SELECT 1 FROM Modlar WHERE mod_adi = N'Üzgün')
  INSERT INTO Modlar(mod_adi) VALUES (N'Üzgün');
IF NOT EXISTS (SELECT 1 FROM Modlar WHERE mod_adi = N'Enerjik')
  INSERT INTO Modlar(mod_adi) VALUES (N'Enerjik');
IF NOT EXISTS (SELECT 1 FROM Modlar WHERE mod_adi = N'Sakin')
  INSERT INTO Modlar(mod_adi) VALUES (N'Sakin');

DECLARE @mutluId INT = (SELECT mod_id FROM Modlar WHERE mod_adi = N'Mutlu');
DECLARE @uzgunId INT = (SELECT mod_id FROM Modlar WHERE mod_adi = N'Üzgün');
DECLARE @enerjikId INT = (SELECT mod_id FROM Modlar WHERE mod_adi = N'Enerjik');
DECLARE @sakinId INT = (SELECT mod_id FROM Modlar WHERE mod_adi = N'Sakin');

IF NOT EXISTS (SELECT 1 FROM Sarkilar WHERE sarki_adi = N'Happy' AND sanatci = N'Pharrell Williams')
  INSERT INTO Sarkilar(sarki_adi, sanatci, mod_id) VALUES (N'Happy', N'Pharrell Williams', @mutluId);
IF NOT EXISTS (SELECT 1 FROM Sarkilar WHERE sarki_adi = N'Walking on Sunshine' AND sanatci = N'Katrina and the Waves')
  INSERT INTO Sarkilar(sarki_adi, sanatci, mod_id) VALUES (N'Walking on Sunshine', N'Katrina and the Waves', @mutluId);
IF NOT EXISTS (SELECT 1 FROM Sarkilar WHERE sarki_adi = N'Someone Like You' AND sanatci = N'Adele')
  INSERT INTO Sarkilar(sarki_adi, sanatci, mod_id) VALUES (N'Someone Like You', N'Adele', @uzgunId);
IF NOT EXISTS (SELECT 1 FROM Sarkilar WHERE sarki_adi = N'Fix You' AND sanatci = N'Coldplay')
  INSERT INTO Sarkilar(sarki_adi, sanatci, mod_id) VALUES (N'Fix You', N'Coldplay', @uzgunId);
IF NOT EXISTS (SELECT 1 FROM Sarkilar WHERE sarki_adi = N'Eye of the Tiger' AND sanatci = N'Survivor')
  INSERT INTO Sarkilar(sarki_adi, sanatci, mod_id) VALUES (N'Eye of the Tiger', N'Survivor', @enerjikId);
IF NOT EXISTS (SELECT 1 FROM Sarkilar WHERE sarki_adi = N'Stronger' AND sanatci = N'Kanye West')
  INSERT INTO Sarkilar(sarki_adi, sanatci, mod_id) VALUES (N'Stronger', N'Kanye West', @enerjikId);
IF NOT EXISTS (SELECT 1 FROM Sarkilar WHERE sarki_adi = N'Weightless' AND sanatci = N'Marconi Union')
  INSERT INTO Sarkilar(sarki_adi, sanatci, mod_id) VALUES (N'Weightless', N'Marconi Union', @sakinId);
IF NOT EXISTS (SELECT 1 FROM Sarkilar WHERE sarki_adi = N'Thinking Out Loud' AND sanatci = N'Ed Sheeran')
  INSERT INTO Sarkilar(sarki_adi, sanatci, mod_id) VALUES (N'Thinking Out Loud', N'Ed Sheeran', @sakinId);

DECLARE @uid INT;
IF NOT EXISTS (SELECT 1 FROM Kullanicilar WHERE kullanici_adi = N'gulkarabas')
BEGIN
  INSERT INTO Kullanicilar(kullanici_adi, sifre, email)
  VALUES (N'gulkarabas', N'1106', N'gulkarabas@gmail.com');
END
SELECT @uid = kullanici_id FROM Kullanicilar WHERE kullanici_adi = N'gulkarabas';

IF @uid IS NOT NULL
BEGIN
  IF NOT EXISTS (SELECT 1 FROM Playlists WHERE kullanici_id=@uid AND mod_id=1 AND ad=N'Mutlu Vibes')
    INSERT INTO Playlists(kullanici_id, mod_id, ad) VALUES(@uid, 1, N'Mutlu Vibes');
  IF NOT EXISTS (SELECT 1 FROM Playlists WHERE kullanici_id=@uid AND mod_id=1 AND ad=N'Mutlu Hits')
    INSERT INTO Playlists(kullanici_id, mod_id, ad) VALUES(@uid, 1, N'Mutlu Hits');
  IF NOT EXISTS (SELECT 1 FROM Playlists WHERE kullanici_id=@uid AND mod_id=1 AND ad=N'Mutlu Energy')
    INSERT INTO Playlists(kullanici_id, mod_id, ad) VALUES(@uid, 1, N'Mutlu Energy');

  IF NOT EXISTS (SELECT 1 FROM Playlists WHERE kullanici_id=@uid AND mod_id=2 AND ad=N'Melankoli')
    INSERT INTO Playlists(kullanici_id, mod_id, ad) VALUES(@uid, 2, N'Melankoli');
  IF NOT EXISTS (SELECT 1 FROM Playlists WHERE kullanici_id=@uid AND mod_id=2 AND ad=N'Duygusal Türkçe')
    INSERT INTO Playlists(kullanici_id, mod_id, ad) VALUES(@uid, 2, N'Duygusal Türkçe');
  IF NOT EXISTS (SELECT 1 FROM Playlists WHERE kullanici_id=@uid AND mod_id=2 AND ad=N'Hüzünlü Akustik')
    INSERT INTO Playlists(kullanici_id, mod_id, ad) VALUES(@uid, 2, N'Hüzünlü Akustik');

  IF NOT EXISTS (SELECT 1 FROM Playlists WHERE kullanici_id=@uid AND mod_id=3 AND ad=N'Enerjik Pump')
    INSERT INTO Playlists(kullanici_id, mod_id, ad) VALUES(@uid, 3, N'Enerjik Pump');
  IF NOT EXISTS (SELECT 1 FROM Playlists WHERE kullanici_id=@uid AND mod_id=3 AND ad=N'Workout Mix')
    INSERT INTO Playlists(kullanici_id, mod_id, ad) VALUES(@uid, 3, N'Workout Mix');
  IF NOT EXISTS (SELECT 1 FROM Playlists WHERE kullanici_id=@uid AND mod_id=3 AND ad=N'Speed Run')
    INSERT INTO Playlists(kullanici_id, mod_id, ad) VALUES(@uid, 3, N'Speed Run');

  IF NOT EXISTS (SELECT 1 FROM Playlists WHERE kullanici_id=@uid AND mod_id=4 AND ad=N'Lo‑Fi Focus')
    INSERT INTO Playlists(kullanici_id, mod_id, ad) VALUES(@uid, 4, N'Lo‑Fi Focus');
  IF NOT EXISTS (SELECT 1 FROM Playlists WHERE kullanici_id=@uid AND mod_id=4 AND ad=N'Sakin Chill')
    INSERT INTO Playlists(kullanici_id, mod_id, ad) VALUES(@uid, 4, N'Sakin Chill');
  IF NOT EXISTS (SELECT 1 FROM Playlists WHERE kullanici_id=@uid AND mod_id=4 AND ad=N'Meditation')
    INSERT INTO Playlists(kullanici_id, mod_id, ad) VALUES(@uid, 4, N'Meditation');
END
