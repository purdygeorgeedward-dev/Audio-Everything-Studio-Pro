package com.purdy.studio;

import android.util.AtomicFile;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;

/** Versioned atomic snapshot. Invalid or unknown-version data is never silently replaced. */
public final class ProjectStore {
    private final AtomicFile file;
    public ProjectStore(File directory) { file=new AtomicFile(new File(directory,"studio-library.json")); }
    public StudioLibrary load() throws IOException {
        byte[] bytes;
        try { bytes=file.readFully(); }
        catch(FileNotFoundException missing) {
            if (file.getBaseFile().exists() || new File(file.getBaseFile().getPath()+".bak").exists()
                || new File(file.getBaseFile().getPath()+".new").exists()) throw missing;
            return new StudioLibrary();
        }
        try {
            JSONObject root=new JSONObject(new String(bytes, StandardCharsets.UTF_8));
            if(root.getInt("schema")!=1) throw new IOException("Unknown project schema. Existing file preserved.");
            StudioLibrary l=new StudioLibrary(); HashSet<String> ids=new HashSet<>();
            JSONArray artists=root.getJSONArray("artists");
            for(int ai=0;ai<artists.length();ai++){
                JSONObject a=artists.getJSONObject(ai);
                StudioLibrary.Artist artist=new StudioLibrary.Artist(id(a,ids),a.getString("name")); l.artists.add(artist);
                JSONArray albums=a.getJSONArray("albums");
                for(int bi=0;bi<albums.length();bi++){
                    JSONObject b=albums.getJSONObject(bi);
                    StudioLibrary.Album album=new StudioLibrary.Album(id(b,ids),b.getString("title")); artist.albums.add(album);
                    JSONArray songs=b.getJSONArray("songs");
                    for(int si=0;si<songs.length();si++){
                        JSONObject s=songs.getJSONObject(si);
                        StudioLibrary.Song song=new StudioLibrary.Song(id(s,ids),s.getString("title"));
                        song.update(song.title,s.getInt("bpm"),s.getString("key"),s.getString("lyrics"),s.getString("styleNotes"));
                        album.songs.add(song);
                    }
                }
            }
            return l;
        } catch(JSONException|IllegalArgumentException e){ throw new IOException("Library cannot be read. Existing file preserved",e); }
    }
    private static String id(JSONObject o,HashSet<String> ids)throws JSONException,IOException{
        String id=o.getString("id");if(id.isEmpty()||!ids.add(id)) throw new IOException("Duplicate or empty identity.");return id;
    }
    public void save(StudioLibrary l)throws IOException{
        byte[] bytes;
        try {
            JSONObject root=new JSONObject(); root.put("schema",1);
            JSONArray artists=new JSONArray();root.put("artists",artists);
            for(StudioLibrary.Artist a:l.artists){
                JSONObject aa=new JSONObject().put("id",a.id).put("name",a.name);
                JSONArray albums=new JSONArray(); aa.put("albums",albums); artists.put(aa);
                for(StudioLibrary.Album b:a.albums){
                    JSONObject bb=new JSONObject().put("id",b.id).put("title",b.title);
                    JSONArray songs=new JSONArray();bb.put("songs",songs);albums.put(bb);
                    for(StudioLibrary.Song s:b.songs)songs.put(new JSONObject().put("id",s.id).put("title",s.title)
                        .put("bpm",s.bpm).put("key",s.key).put("lyrics",s.lyrics).put("styleNotes",s.styleNotes));
                }
            }
            bytes=root.toString().getBytes(StandardCharsets.UTF_8);
        }catch(JSONException e){throw new IOException("Cannot serialize library",e);}
        FileOutputStream out=null;
        try{out=file.startWrite();out.write(bytes);file.finishWrite(out);}
        catch(IOException|RuntimeException e){if(out!=null)file.failWrite(out);throw new IOException("Cannot save library",e);}
    }
}
