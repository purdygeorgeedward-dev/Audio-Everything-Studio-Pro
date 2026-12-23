package com.purdy.studio;
public class StudioLibraryTest {
    public static void main(String[] args){
        StudioLibrary l=new StudioLibrary();
        StudioLibrary.Artist a=l.addArtist(" Artist ");
        StudioLibrary.Album b=l.addAlbum(a.id,"Album");
        StudioLibrary.Song s=l.addSong(b.id,"Song");
        s.update("New title",96,"Am","Verse","Cold-wave");
        if(!a.name.equals("Artist")||s.bpm!=96) throw new AssertionError();
        StudioLibrary c=l.copy(); c.song(s.id).update("Changed",200,"","", "");
        if(!l.song(s.id).title.equals("New title")) throw new AssertionError("Copy mutated original");
        try { s.update("bad",301,"","",""); throw new AssertionError(); }
        catch(IllegalArgumentException expected) { if (s.bpm!=96) throw new AssertionError("Invalid update changed state"); }
        System.out.println("PASS: hierarchy, stable song ID, validation, isolated transaction copy");
    }
}
