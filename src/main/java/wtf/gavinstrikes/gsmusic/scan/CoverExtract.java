package wtf.gavinstrikes.gsmusic.scan;

import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.tag.Tag;
import org.jaudiotagger.tag.images.Artwork;
import wtf.gavinstrikes.gsmusic.model.CoverData;
import java.io.File;

public class CoverExtract {

    public static CoverData extract(String path) {
        try {
            Tag tag = AudioFileIO.read(new File(path)).getTag();
            if (tag == null) return null;
            Artwork art = tag.getFirstArtwork();
            if (art == null) return null;
            byte[] data = art.getBinaryData();
            if (data == null || data.length == 0) return null;
            String m = art.getMimeType();
            return new CoverData(data, (m != null && !m.isBlank()) ? m : "image/jpeg");
        } catch (Exception e) {
            return null;
        }
    }
}
