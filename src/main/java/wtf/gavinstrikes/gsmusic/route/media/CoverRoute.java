package wtf.gavinstrikes.gsmusic.route.media;

import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import wtf.gavinstrikes.gsmusic.model.CoverData;
import wtf.gavinstrikes.gsmusic.model.Library;
import wtf.gavinstrikes.gsmusic.model.Track;
import wtf.gavinstrikes.gsmusic.scan.CoverExtract;
import java.util.concurrent.ConcurrentHashMap;

public class CoverRoute {

    private static final Logger log = LoggerFactory.getLogger(CoverRoute.class);
    private static final CoverData EMPTY = new CoverData(new byte[0], "");
    private final Library lib;
    private final ConcurrentHashMap<String, CoverData> cache = new ConcurrentHashMap<>();

    public CoverRoute(Library lib) {
        this.lib = lib;
    }

    public void get(Context ctx) {
        Track track = lib.get(ctx.pathParam("id"));
        if (track == null) { ctx.status(404).result("not found"); return; }

        CoverData cover = cache.computeIfAbsent(track.id, id -> {
            log.debug("extracting cover for {} - {}", track.artist, track.title);
            CoverData c = CoverExtract.extract(track.path);
            return c != null ? c : EMPTY;
        });

        if (cover == EMPTY) { ctx.status(404).result("no cover"); return; }

        ctx.contentType(cover.mime());
        ctx.header("Cache-Control", "public, max-age=86400");
        ctx.result(cover.bytes());
    }

    public void clear_cache() {
        log.info("cover cache cleared ({} entries)", cache.size());
        cache.clear();
    }
}
