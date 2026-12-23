package com.purdy.studio;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Project metadata is independent of Android and all audio providers. */
public final class StudioLibrary {
    public final List<Artist> artists = new ArrayList<>();
    public static final class Artist {
        public final String id;
        public String name;
        public final List<Album> albums = new ArrayList<>();
        public Artist(String id, String name) { this.id = id; this.name = required(name); }
    }
    public static final class Album {
        public final String id;
        public String title;
        public final List<Song> songs = new ArrayList<>();
        public Album(String id, String title) { this.id = id; this.title = required(title); }
    }
    public static final class Song {
        public final String id;
        public String title;
        public int bpm = 120;
        public String key = "", lyrics = "", styleNotes = "";
        public Song(String id, String title) { this.id = id; this.title = required(title); }
        public void update(String title, int bpm, String key, String lyrics, String notes) {
            String validTitle = required(title);
            if (bpm < 20 || bpm > 300) throw new IllegalArgumentException("Tempo must be 20–300 BPM.");
            this.title = validTitle; this.bpm = bpm; this.key = key == null ? "" : key.trim();
            this.lyrics = lyrics == null ? "" : lyrics; this.styleNotes = notes == null ? "" : notes;
        }
    }
    static String required(String v) {
        if (v == null || v.trim().isEmpty()) throw new IllegalArgumentException("A name is required.");
        return v.trim();
    }
    public Artist addArtist(String name) { Artist a = new Artist(UUID.randomUUID().toString(),name); artists.add(a); return a; }
    public Album addAlbum(String artistId,String title) {
        Artist a = artist(artistId); if(a==null) throw new IllegalArgumentException("Select an artist.");
        Album b=new Album(UUID.randomUUID().toString(),title);a.albums.add(b);return b;
    }
    public Song addSong(String albumId,String title) {
        Album a=album(albumId); if(a==null) throw new IllegalArgumentException("Select an album.");
        Song s=new Song(UUID.randomUUID().toString(),title);a.songs.add(s);return s;
    }
    public Artist artist(String id){ for(Artist a:artists) if(a.id.equals(id)) return a; return null; }
    public Album album(String id){ for(Artist a:artists) for(Album b:a.albums) if(b.id.equals(id)) return b;return null; }
    public Song song(String id){ for(Artist a:artists) for(Album b:a.albums) for(Song s:b.songs) if(s.id.equals(id)) return s;return null; }
    public StudioLibrary copy() {
        StudioLibrary out=new StudioLibrary();
        for(Artist a:artists){
            Artist aa=new Artist(a.id,a.name);out.artists.add(aa);
            for(Album b:a.albums){
                Album bb=new Album(b.id,b.title);aa.albums.add(bb);
                for(Song s:b.songs){
                    Song ss=new Song(s.id,s.title);ss.update(s.title,s.bpm,s.key,s.lyrics,s.styleNotes);bb.songs.add(ss);
                }
            }
        }
        return out;
    }
}
