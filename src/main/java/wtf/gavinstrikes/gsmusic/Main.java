package wtf.gavinstrikes.gsmusic;

import com.google.gson.Gson;
import io.javalin.Javalin;
import io.javalin.json.JsonMapper;
import wtf.gavinstrikes.gsmusic.cfg.CfgLoader;
import wtf.gavinstrikes.gsmusic.cfg.ServerCfg;
import wtf.gavinstrikes.gsmusic.cfg.Setup;
import wtf.gavinstrikes.gsmusic.model.Library;
import wtf.gavinstrikes.gsmusic.route.Router;
import wtf.gavinstrikes.gsmusic.scan.DirScanner;

public class Main {

    public static void main(String[] args) {
        ServerCfg cfg = CfgLoader.load(args);

        if (cfg.music_dir.isBlank()) {
            cfg = Setup.run();
        }

        Library lib = new Library();

        var tracks = DirScanner.scan(cfg.music_dir);
        lib.set_tracks(tracks);

        Gson gson = new Gson();
        JsonMapper json_mapper = new JsonMapper() {
            @Override public String toJsonString(Object obj, java.lang.reflect.Type type) { return gson.toJson(obj); }
            @Override public <T> T fromJsonString(String json, java.lang.reflect.Type type) { return gson.fromJson(json, type); }
        };

        Javalin app = Javalin.create(c -> {
            c.showJavalinBanner = false;
            c.http.defaultContentType = "application/json";
            c.jsonMapper(json_mapper);
            c.bundledPlugins.enableCors(cors ->
                cors.addRule(rule -> rule.anyHost())
            );
        });

        Router.register(app, lib, cfg.music_dir);

        app.start(cfg.port);
        Banner.print(cfg.port, tracks.size());
    }
}
