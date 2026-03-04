package wtf.gavinstrikes.gsmusic;

import java.io.InputStream;
import java.util.Map;
import java.util.Properties;

public final class App {

    public static final String NAME = "gs-music-server";
    public static final String VERSION = load_version();
    public static final int DEFAULT_PORT = 7700;

    public static final Map<String, String> AUDIO_FORMATS = Map.ofEntries(
        Map.entry("mp3",  "audio/mpeg"),
        Map.entry("flac", "audio/flac"),
        Map.entry("ogg",  "audio/ogg"),
        Map.entry("opus", "audio/ogg"),
        Map.entry("m4a",  "audio/mp4"),
        Map.entry("aac",  "audio/mp4"),
        Map.entry("wav",  "audio/wav"),
        Map.entry("wma",  "audio/x-ms-wma")
    );


    public static boolean is_audio(String ext) {
        return AUDIO_FORMATS.containsKey(ext);
    }

    public static String mime_for(String path) {
        int dot = path.lastIndexOf('.');
        if (dot < 0) return "application/octet-stream";
        return AUDIO_FORMATS.getOrDefault(path.substring(dot + 1).toLowerCase(), "application/octet-stream");
    }

    private static String load_version() {
        try (InputStream in = App.class.getResourceAsStream("/version.properties")) {
            if (in == null) return "dev";
            Properties p = new Properties();
            p.load(in);
            return p.getProperty("version", "dev");
        } catch (Exception e) {
            return "dev";
        }
    }

    private App() {}
}
