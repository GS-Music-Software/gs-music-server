package wtf.gavinstrikes.gsmusic.scan;

import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.audio.AudioHeader;
import org.jaudiotagger.tag.Tag;
import org.jaudiotagger.tag.FieldKey;
import wtf.gavinstrikes.gsmusic.model.Track;
import java.io.File;
import java.security.MessageDigest;
import java.util.HexFormat;

public class TagReader {

    public static Track read(File file) {
        try {
            AudioFile af = AudioFileIO.read(file);
            Tag tag = af.getTag();
            AudioHeader hdr = af.getAudioHeader();

            String title = safe(tag, FieldKey.TITLE, file_name(file));
            String artist = safe(tag, FieldKey.ARTIST, "Unknown");
            String album = safe(tag, FieldKey.ALBUM, "Unknown");
            double dur = hdr.getTrackLength();
            int track_no = parse_int(safe(tag, FieldKey.TRACK, "0"));
            Integer year = parse_year(safe(tag, FieldKey.YEAR, null));
            boolean has_cover = tag != null && tag.getFirstArtwork() != null;
            String id = mk_id(file.getAbsolutePath());

            return new Track(id, file.getAbsolutePath(), title, artist,
                             album, dur, track_no, year, has_cover);
        } catch (Exception e) {
            return null;
        }
    }

    private static String safe(Tag tag, FieldKey key, String fallback) {
        if (tag == null) return fallback;
        try {
            String val = tag.getFirst(key);
            return (val == null || val.isBlank()) ? fallback : val.trim();
        } catch (Exception e) {
            return fallback;
        }
    }

    private static String file_name(File f) {
        String name = f.getName();
        int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : name;
    }

    private static int parse_int(String s) {
        try { return Integer.parseInt(s.split("/")[0].trim()); }
        catch (Exception e) { return 0; }
    }

    private static Integer parse_year(String s) {
        if (s == null || s.isBlank()) return null;
        try { return Integer.parseInt(s.substring(0, Math.min(4, s.length()))); }
        catch (Exception e) { return null; }
    }

    static String mk_id(String path) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(path.getBytes());
            return HexFormat.of().formatHex(hash).substring(0, 16);
        } catch (Exception e) {
            return Integer.toHexString(path.hashCode());
        }
    }
}
