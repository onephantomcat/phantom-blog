DELETE FROM friend_link;

DELETE FROM music_track
WHERE title IN ('HORIZON SIGNAL', 'EMPIRE AT DUSK', 'END SONG');

INSERT INTO music_track (title, artist, cover_url, source_url, enabled, sort_order, created_at, updated_at)
VALUES
  ('Minecraft - Volume Alpha', 'C418 · Minecraft 原声', NULL, 'https://open.spotify.com/album/1TtdtRpeNYliHviOnhWdL7', TRUE, 10, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  ('Minecraft - Volume Beta', 'C418 · Minecraft 原声', NULL, 'https://open.spotify.com/album/0cJydohrKIIwzRLJqZUfxK', TRUE, 20, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  ('Stellaris (Original Game Soundtrack)', 'Andreas Waldetoft · Paradox Interactive', NULL, 'https://open.spotify.com/album/3LOTQk9G9gEPLvnPI6A5C4', TRUE, 30, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  ('Stellaris: Shadows of the Shroud', 'Andreas Waldetoft · Paradox Interactive', NULL, 'https://open.spotify.com/album/1vHN8YD0N6Jyhvgsd8TOAc', TRUE, 40, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  ('Arcaea Sound Collection: Memories of Serenity', 'Various Artists · lowiro', NULL, 'https://open.spotify.com/album/1qooXE916QVKGxX8iJrpxN', TRUE, 50, UTC_TIMESTAMP(), UTC_TIMESTAMP()),
  ('Arcaea Sound Collection: Memories of Myth', 'Various Artists · lowiro', NULL, 'https://open.spotify.com/album/7wEwHaYRc4G3LYXaSxyDU4', TRUE, 60, UTC_TIMESTAMP(), UTC_TIMESTAMP());
