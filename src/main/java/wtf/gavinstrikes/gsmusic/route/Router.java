package wtf.gavinstrikes.gsmusic.route;

import io.javalin.Javalin;
import wtf.gavinstrikes.gsmusic.model.Library;
import wtf.gavinstrikes.gsmusic.route.admin.HealthRoute;
import wtf.gavinstrikes.gsmusic.route.admin.RescanRoute;
import wtf.gavinstrikes.gsmusic.route.media.CoverRoute;
import wtf.gavinstrikes.gsmusic.route.media.SearchRoute;
import wtf.gavinstrikes.gsmusic.route.media.StreamRoute;
import wtf.gavinstrikes.gsmusic.route.media.TrackRoute;

public class Router {

    public static void register(Javalin app, Library lib, String music_dir) {
        var tracks = new TrackRoute(lib);
        var stream = new StreamRoute(lib);
        var cover = new CoverRoute(lib);
        var health = new HealthRoute(lib);
        var search = new SearchRoute(lib);
        var rescan = new RescanRoute(lib, music_dir);

        app.get("/api/tracks", tracks::list);
        app.get("/api/tracks/{id}", tracks::get);
        app.get("/api/stream/{id}", stream::stream);
        app.get("/api/cover/{id}", cover::get);
        app.get("/api/search", search::search);
        app.get("/api/health", health::check);
        app.post("/api/rescan", ctx -> {
            cover.clear_cache();
            rescan.rescan(ctx);
        });
    }
}
