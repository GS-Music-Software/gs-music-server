package wtf.gavinstrikes.gsmusic.route.media;

import io.javalin.http.Context;
import wtf.gavinstrikes.gsmusic.model.Library;

public class SearchRoute {

    private final Library lib;

    public SearchRoute(Library lib) {
        this.lib = lib;
    }

    public void search(Context ctx) {
        String q = ctx.queryParam("q");
        if (q == null || q.isBlank()) {
            ctx.json(lib.all());
            return;
        }
        ctx.json(lib.search(q));
    }
}
