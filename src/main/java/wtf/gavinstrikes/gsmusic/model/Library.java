package wtf.gavinstrikes.gsmusic.model;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Library {

    private volatile List<Track> tracks = List.of();
    private volatile Map<String, Track> by_id = Map.of();

    public void set_tracks(List<Track> list) {
        Map<String, Track> map = list.stream()
                .collect(Collectors.toUnmodifiableMap(t -> t.id, t -> t, (a, b) -> a));
        this.by_id = map;
        this.tracks = Collections.unmodifiableList(list);
    }

    public List<Track> all() {
        return tracks;
    }

    public Track get(String id) {
        return by_id.get(id);
    }

    public int size() {
        return tracks.size();
    }

    public List<Track> search(String query) {
        String q = query.toLowerCase();
        return tracks.stream()
                .filter(t -> t.title.toLowerCase().contains(q)
                        || t.artist.toLowerCase().contains(q)
                        || t.album.toLowerCase().contains(q))
                .toList();
    }
}
