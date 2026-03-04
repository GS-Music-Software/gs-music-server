package wtf.gavinstrikes.gsmusic.route.media;

import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import wtf.gavinstrikes.gsmusic.App;
import wtf.gavinstrikes.gsmusic.model.Library;
import wtf.gavinstrikes.gsmusic.model.Track;
import wtf.gavinstrikes.gsmusic.util.BoundedInputStream;
import java.io.*;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.file.StandardOpenOption;

public class StreamRoute {

    private static final Logger log = LoggerFactory.getLogger(StreamRoute.class);
    private final Library lib;

    public StreamRoute(Library lib) {
        this.lib = lib;
    }

    public void stream(Context ctx) {
        Track track = lib.get(ctx.pathParam("id"));
        if (track == null) { ctx.status(404).result("not found"); return; }

        String range = ctx.header("Range");
        boolean is_start = range == null || range.equals("bytes=0-");
        if (is_start) {
            log.info("\u25b6 {} - {} [{}]", track.artist, track.title, ctx.ip());
        }

        File file = new File(track.path);
        if (!file.exists()) {
            log.warn("file missing: {}", track.path);
            ctx.status(404).result("file missing");
            return;
        }

        long len = file.length();
        ctx.contentType(App.mime_for(track.path));
        ctx.header("Accept-Ranges", "bytes");

        if (range == null || !range.startsWith("bytes=")) {
            ctx.header("Content-Length", String.valueOf(len));
            try {
                ctx.result(new FileInputStream(file));
            } catch (FileNotFoundException e) {
                log.error("read error: {}", track.path);
                ctx.status(500).result("read error");
            }
            return;
        }

        serve_range(ctx, file, len, range);
    }

    private void serve_range(Context ctx, File file, long len, String range) {
        try {
            String spec = range.substring(6);
            String[] parts = spec.split("-", 2);
            long start = parts[0].isEmpty() ? len - Long.parseLong(parts[1]) : Long.parseLong(parts[0]);
            long end = (parts.length < 2 || parts[1].isEmpty()) ? len - 1 : Long.parseLong(parts[1]);

            start = Math.max(0, Math.min(start, len - 1));
            end = Math.min(end, len - 1);
            long chunk = end - start + 1;

            FileChannel ch = FileChannel.open(file.toPath(), StandardOpenOption.READ);
            ch.position(start);
            InputStream in = Channels.newInputStream(ch);

            ctx.status(206);
            ctx.header("Content-Length", String.valueOf(chunk));
            ctx.header("Content-Range", "bytes " + start + "-" + end + "/" + len);
            ctx.result(new BoundedInputStream(in, chunk));
        } catch (Exception e) {
            log.warn("bad range: {} for {}", range, file.getName());
            ctx.status(416).result("bad range");
        }
    }
}
