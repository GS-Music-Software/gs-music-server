package wtf.gavinstrikes.gsmusic.model;

public class Track {

    public final String id;
    public final transient String path;
    public final String title;
    public final String artist;
    public final String album;
    public final double duration;
    public final int track_no;
    public final Integer year;
    public final boolean has_cover;

    public Track(String id, String path, String title, String artist,
                 String album, double duration, int track_no, Integer year,
                 boolean has_cover) {
        this.id = id;
        this.path = path;
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.duration = duration;
        this.track_no = track_no;
        this.year = year;
        this.has_cover = has_cover;
    }
}
