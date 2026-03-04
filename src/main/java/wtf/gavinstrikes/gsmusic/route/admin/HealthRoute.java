package wtf.gavinstrikes.gsmusic.route.admin;

import io.javalin.http.Context;
import wtf.gavinstrikes.gsmusic.App;
import wtf.gavinstrikes.gsmusic.model.Library;

public class HealthRoute {

    private final Library lib;
    private final long started_at = System.currentTimeMillis();

    public HealthRoute(Library lib) {
        this.lib = lib;
    }

    public void check(Context ctx) {
        long uptime_s = (System.currentTimeMillis() - started_at) / 1000;
        ctx.json(new Status(App.NAME, App.VERSION, lib.size(), uptime_s));
    }

    private record Status(String name, String version, int tracks, long uptime_s) {}
}
