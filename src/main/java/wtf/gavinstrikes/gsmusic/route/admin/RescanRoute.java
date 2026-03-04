package wtf.gavinstrikes.gsmusic.route.admin;

import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import wtf.gavinstrikes.gsmusic.model.Library;
import wtf.gavinstrikes.gsmusic.scan.DirScanner;

public class RescanRoute {

    private static final Logger log = LoggerFactory.getLogger(RescanRoute.class);
    private final Library lib;
    private final String music_dir;

    public RescanRoute(Library lib, String music_dir) {
        this.lib = lib;
        this.music_dir = music_dir;
    }

    public void rescan(Context ctx) {
        log.info("rescan requested by {}", ctx.ip());
        var tracks = DirScanner.scan(music_dir);
        lib.set_tracks(tracks);
        ctx.json(new Result(tracks.size()));
    }

    private record Result(int tracks) {}
}
