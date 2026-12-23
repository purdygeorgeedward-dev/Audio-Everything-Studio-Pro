package com.purdy.studio;

import android.app.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.*;
import android.os.*;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.io.IOException;
import java.util.function.Consumer;

/** The first development slice: studio library, song workspace and native output diagnostic.
 *  Unimplemented production workspaces are deliberately absent. */
public final class MainActivity extends Activity {
    private static final int BG=0xFF14171C, PANEL=0xFF21252B, FIELD=0xFF101216, BORDER=0xFF434B54,
        TEXT=0xFFF2F4F5, MUTED=0xFFABB4BF, CYAN=0xFF00D8E8, RED=0xFFFF7373;
    private ProjectStore store;
    private StudioLibrary library;
    private String artistId,albumId,songId;
    private int page=0;
    private LinearLayout body, tabs;
    private TextView projectLabel, status, probeStatus;
    private Button probeToggle;
    private EditText titleField,bpmField,keyField,lyricsField,styleField;
    private boolean editorDirty=false,binding=false,probeRunning=false;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private AudioManager audioManager;
    private AudioFocusRequest focusRequest;
    private final Runnable autosave=()->saveDraft(false);
    private final Runnable pollProbe=new Runnable(){
        public void run(){
            if(!probeRunning||probeStatus==null)return;
            probeStatus.setText(AudioProbe.metrics());
            handler.postDelayed(this,500);
        }
    };
    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
        if(Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);
        store=new ProjectStore(getFilesDir());
        audioManager=(AudioManager)getSystemService(AUDIO_SERVICE);
        LinearLayout root=column();root.setBackgroundColor(BG);
        root.setOnApplyWindowInsetsListener((v,insets)->{
            if(Build.VERSION.SDK_INT>=30){
                android.graphics.Insets i=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
                v.setPadding(i.left,i.top,i.right,i.bottom);
            }
            return insets;
        });
        setContentView(root);root.requestApplyInsets();
        try{library=store.load();}
        catch(IOException e){
            TextView error=label("Library could not be opened.\nExisting data has been preserved.\n"+e.getMessage(),16,RED);
            error.setPadding(dp(16),dp(16),dp(16),dp(16));root.addView(error);return;
        }
        if(saved!=null){artistId=saved.getString("artist");albumId=saved.getString("album");songId=saved.getString("song");page=saved.getInt("page",0);}
        normalizeSelection();
        LinearLayout header=column();header.setPadding(dp(12),dp(8),dp(12),dp(7));header.setBackgroundColor(PANEL);
        TextView label=label("AUDIO EVERYTHING STUDIO PRO",16,TEXT);label.setTypeface(Typeface.DEFAULT,Typeface.BOLD);header.addView(label);
        projectLabel=label("",12,CYAN);header.addView(projectLabel);root.addView(header);root.addView(rule());
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);
        body=column();body.setPadding(dp(10),dp(9),dp(10),dp(10));scroll.addView(body);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1f));root.addView(rule());
        tabs=new LinearLayout(this);tabs.setOrientation(LinearLayout.HORIZONTAL);tabs.setBackgroundColor(PANEL);root.addView(tabs);
        showPage();
    }
    @Override protected void onSaveInstanceState(Bundle out){
        saveDraft(false);out.putString("artist",artistId);out.putString("album",albumId);out.putString("song",songId);out.putInt("page",page);
        super.onSaveInstanceState(out);
    }
    @Override protected void onPause(){ handler.removeCallbacks(autosave);saveDraft(false);stopProbe();super.onPause(); }
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);stopProbe();super.onDestroy();}
    private int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    private GradientDrawable surface(int color,int stroke){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setStroke(dp(1),stroke);g.setCornerRadius(dp(3));return g;}
    private TextView label(String text,int sp,int color){TextView t=new TextView(this);t.setText(text);t.setTextSize(sp);t.setTextColor(color);return t;}
    private View rule(){View v=new View(this);v.setBackgroundColor(BORDER);v.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(1)));return v;}
    private Button button(String text,boolean active,Runnable click){
        Button b=new Button(this);b.setText(text);b.setAllCaps(false);b.setTextColor(active?CYAN:TEXT);b.setTextSize(13);
        b.setMinHeight(dp(46));b.setMinimumHeight(dp(46));b.setMinWidth(0);b.setMinimumWidth(0);
        b.setPadding(dp(8),dp(3),dp(8),dp(3));b.setBackground(surface(active?FIELD:PANEL,active?CYAN:BORDER));b.setOnClickListener(v->click.run());return b;
    }
    private void block(View v){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(5);body.addView(v,lp);}
    private void title(String title,String caption){
        TextView t=label(title,20,TEXT);t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);block(t);
        if(!caption.isEmpty())block(label(caption,13,MUTED));block(rule());
    }
    private void section(String name){TextView t=label(name,14,CYAN);t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setPadding(0,dp(10),0,dp(4));block(t);}
    private void headingWithAdd(String heading,String add,Runnable action){
        LinearLayout r=row();TextView t=label(heading,14,CYAN);t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);r.addView(t,new LinearLayout.LayoutParams(0,-2,1));
        r.addView(button(add,false,action),new LinearLayout.LayoutParams(-2,-2));block(r);
    }
    private void normalizeSelection(){
        StudioLibrary.Artist a=library.artist(artistId);if(a==null){a=library.artists.isEmpty()?null:library.artists.get(0);artistId=a==null?null:a.id;}
        StudioLibrary.Album b=null;
        if(a!=null){for(StudioLibrary.Album candidate:a.albums)if(candidate.id.equals(albumId)){b=candidate;break;}
            if(b==null&&!a.albums.isEmpty())b=a.albums.get(0);}
        albumId=b==null?null:b.id;
        StudioLibrary.Song s=null;
        if(b!=null){for(StudioLibrary.Song candidate:b.songs)if(candidate.id.equals(songId)){s=candidate;break;}
            if(s==null&&!b.songs.isEmpty())s=b.songs.get(0);}
        songId=s==null?null:s.id;
    }
    private boolean change(Consumer<StudioLibrary> action){
        try{StudioLibrary next=library.copy();action.accept(next);store.save(next);library=next;return true;}
        catch(IOException|IllegalArgumentException e){Toast.makeText(this,e.getMessage(),Toast.LENGTH_LONG).show();return false;}
    }
    private void switchPage(int next){if(!saveDraft(true))return; stopProbe();page=next;showPage();}
    private void showPage(){
        body.removeAllViews();tabs.removeAllViews();status=null;probeStatus=null;probeToggle=null;
        titleField=bpmField=keyField=lyricsField=styleField=null;editorDirty=false;
        StudioLibrary.Song current=library.song(songId);
        projectLabel.setText(current==null?"Local studio — no song selected":current.title+"   /   "+current.bpm+" BPM");
        String[] names={"Artists","Song","Audio Lab"};
        for(int i=0;i<names.length;i++){int next=i;Button b=button(names[i],i==page,()->switchPage(next));tabs.addView(b,new LinearLayout.LayoutParams(0,dp(52),1f));}
        if(page==0)showArtists();else if(page==1)showSong();else showAudioLab();
    }
    private void askName(String title,String hint,Consumer<String> onSubmit){
        EditText input=field("",hint,1);AlertDialog dialog=new AlertDialog.Builder(this).setTitle(title).setView(input)
            .setNegativeButton("Cancel",null).setPositiveButton("Create",null).create();
        dialog.setOnShowListener(d->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            String name=input.getText().toString().trim();if(name.isEmpty()){input.setError("Required");return;}
            onSubmit.accept(name);dialog.dismiss();
        }));dialog.show();input.requestFocus();dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
    }
    private void showArtists(){
        title("Artist library","Projects are saved locally.");
        headingWithAdd("ARTISTS","+ Artist",()->askName("New artist","Artist name",name->{
            String[] id=new String[1];if(change(l->id[0]=l.addArtist(name).id)){artistId=id[0];albumId=songId=null;showPage();}
        }));
        if(library.artists.isEmpty()){block(label("Create an artist to start.",14,MUTED));return;}
        for(StudioLibrary.Artist a:library.artists)block(button(a.name,a.id.equals(artistId),()->{artistId=a.id;albumId=songId=null;normalizeSelection();showPage();}));
        StudioLibrary.Artist a=library.artist(artistId);if(a==null)return;
        headingWithAdd("ALBUMS","+ Album",()->askName("New album","Album title",name->{
            String[] id=new String[1];if(change(l->id[0]=l.addAlbum(artistId,name).id)){albumId=id[0];songId=null;showPage();}
        }));
        if(a.albums.isEmpty()){block(label("No albums yet.",14,MUTED));return;}
        for(StudioLibrary.Album b:a.albums)block(button(b.title,b.id.equals(albumId),()->{albumId=b.id;songId=null;normalizeSelection();showPage();}));
        StudioLibrary.Album album=library.album(albumId);if(album==null)return;
        headingWithAdd("SONGS","+ Song",()->askName("New song","Song title",name->{
            String[] id=new String[1];if(change(l->id[0]=l.addSong(albumId,name).id)){songId=id[0];page=1;showPage();}
        }));
        if(album.songs.isEmpty())block(label("No songs yet.",14,MUTED));
        for(StudioLibrary.Song song:album.songs)block(button(song.title+"    "+song.bpm+" BPM",song.id.equals(songId),()->{songId=song.id;page=1;showPage();}));
    }
    private EditText field(String value,String hint,int lines){
        EditText e=new EditText(this);e.setTextSize(15);e.setTextColor(TEXT);e.setHintTextColor(MUTED);e.setBackground(surface(FIELD,BORDER));
        e.setPadding(dp(10),dp(8),dp(10),dp(8));e.setHint(hint);e.setText(value);
        if(lines==1){e.setSingleLine(true);}else{e.setSingleLine(false);e.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);e.setMinLines(lines);e.setGravity(Gravity.TOP|Gravity.START);}
        return e;
    }
    private EditText songField(String label,String value,int lines){
        block(label(label,13,MUTED));EditText e=field(value,label,lines);block(e);return e;
    }
    private void showSong(){
        StudioLibrary.Song s=library.song(songId);
        title("Song",s==null?"Select or create a song in Artists.":"Song metadata, lyrics and style notes");
        if(s==null){block(button("Open artist library",true,()->switchPage(0)));return;}
        binding=true;
        titleField=songField("Title",s.title,1);
        bpmField=songField("Tempo (20–300 BPM)",Integer.toString(s.bpm),1);bpmField.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        keyField=songField("Key",s.key,1);
        lyricsField=songField("Lyrics",s.lyrics,6);
        styleField=songField("Style notes",s.styleNotes,3);
        TextWatcher watcher=new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){
                if(binding)return;editorDirty=true;if(status!=null)status.setText("Editing…");
                handler.removeCallbacks(autosave);handler.postDelayed(autosave,800);
            }
            public void afterTextChanged(Editable e){}
        };
        for(EditText e:new EditText[]{titleField,bpmField,keyField,lyricsField,styleField})e.addTextChangedListener(watcher);
        binding=false;status=label("Saved",13,MUTED);block(status);
        block(button("Save song",true,()->saveDraft(true)));
        LinearLayout r=row();
        r.addView(button("Copy lyrics",false,()->copy("Lyrics",lyricsField.getText().toString())),new LinearLayout.LayoutParams(0,-2,1));
        r.addView(button("Copy style notes",false,()->copy("Style notes",styleField.getText().toString())),new LinearLayout.LayoutParams(0,-2,1));
        block(r);
    }
    private void copy(String name,String text){
        ((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(name,text));
        Toast.makeText(this,name+" copied",Toast.LENGTH_SHORT).show();
    }
    private boolean saveDraft(boolean report){
        handler.removeCallbacks(autosave);
        if(!editorDirty||titleField==null||library.song(songId)==null)return true;
        try{
            final String name=titleField.getText().toString(),key=keyField.getText().toString(),lyrics=lyricsField.getText().toString(),notes=styleField.getText().toString();
            final int bpm=Integer.parseInt(bpmField.getText().toString());
            if(!change(l->l.song(songId).update(name,bpm,key,lyrics,notes))){if(status!=null)status.setText("Not saved — correct fields or retry.");return false;}
            editorDirty=false;if(status!=null)status.setText("Saved");
            if(projectLabel!=null)projectLabel.setText(library.song(songId).title+"   /   "+bpm+" BPM");
            return true;
        }catch(NumberFormatException e){if(status!=null)status.setText("Not saved — enter a tempo of 20–300 BPM.");if(report)bpmField.setError("20–300 BPM");return false;}
    }
    private void showAudioLab(){
        title("Audio lab","Native Oboe output diagnostic");
        block(label("Plays a quiet metronome from the native sample clock. This does not measure round-trip latency or enable recording.",14,MUTED));
        if(!AudioProbe.available){block(label("Native audio library unavailable on this device.",14,RED));return;}
        StudioLibrary.Song song=library.song(songId);int bpm=song==null?120:song.bpm;
        block(label("Test tempo: "+bpm+" BPM",16,TEXT));
        probeToggle=button("Start output test",true,()->{if(probeRunning)stopProbe();else startProbe(bpm);});block(probeToggle);
        probeStatus=label("Stopped",14,MUTED);probeStatus.setTypeface(Typeface.MONOSPACE);probeStatus.setPadding(dp(10),dp(10),dp(10),dp(10));probeStatus.setBackground(surface(FIELD,BORDER));block(probeStatus);
    }
    private void startProbe(int bpm){
        if(audioManager==null)return;
        focusRequest=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            .setOnAudioFocusChangeListener(change->{if(change<0)handler.post(()->stopProbe());},handler).build();
        if(audioManager.requestAudioFocus(focusRequest)!=AudioManager.AUDIOFOCUS_REQUEST_GRANTED){probeStatus.setText("Audio focus unavailable.");focusRequest=null;return;}
        String result=AudioProbe.start(bpm);
        if(!"Started".equals(result)){probeStatus.setText(result);audioManager.abandonAudioFocusRequest(focusRequest);focusRequest=null;return;}
        probeRunning=true;probeToggle.setText("Stop output test");handler.post(pollProbe);
    }
    private void stopProbe(){
        handler.removeCallbacks(pollProbe);
        if(probeRunning&&AudioProbe.available)AudioProbe.stop();
        probeRunning=false;
        if(focusRequest!=null&&audioManager!=null){audioManager.abandonAudioFocusRequest(focusRequest);focusRequest=null;}
        if(probeToggle!=null)probeToggle.setText("Start output test");
        if(probeStatus!=null)probeStatus.setText("Stopped");
    }
}
