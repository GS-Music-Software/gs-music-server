package wtf.gavinstrikes.gsmusic.route.media;

import io.javalin.http.Context;
import wtf.gavinstrikes.gsmusic.model.Library;

public class TrackRoute {

    private final Library lib;

    public TrackRoute(Library lib) {
        this.lib = lib;
    }

    public void list(Context ctx) {
        ctx.json(lib.all());
    }

    public void get(Context ctx) {
        String id = ctx.pathParam("id");
        var track = lib.get(id);
        if (track == null) {
            ctx.status(404).result("not found");
            return;
        }
        ctx.json(track);
    }
}
