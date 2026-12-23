package com.purdy.studio;

/** Test output only; this is not the production transport or a round-trip latency measurement. */
final class AudioProbe {
    static final boolean available;
    static {
        boolean ok;
        try { System.loadLibrary("studio_audio");ok=true; }
        catch(UnsatisfiedLinkError e){ok=false;}
        available=ok;
    }
    static native String start(int bpm);
    static native void stop();
    static native String metrics();
}
