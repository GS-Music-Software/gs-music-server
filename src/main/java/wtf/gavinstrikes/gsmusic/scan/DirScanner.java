package wtf.gavinstrikes.gsmusic.scan;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import wtf.gavinstrikes.gsmusic.App;
import wtf.gavinstrikes.gsmusic.model.Track;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public class DirScanner {

    private static final Logger log = LoggerFactory.getLogger(DirScanner.class);

    public static List<Track> scan(String dir_path) {
        log.info("scanning {}", dir_path);
        long t0 = System.currentTimeMillis();

        List<Track> tracks = new ArrayList<>();
        Path root = Paths.get(dir_path);
        if (!Files.isDirectory(root)) {
            log.warn("not a directory: {}", dir_path);
            return tracks;
        }

        try {
            Files.walkFileTree(root, Set.of(FileVisitOption.FOLLOW_LINKS),
                Integer.MAX_VALUE, new SimpleFileVisitor<>() {
                    @Override
                    public FileVisitResult visitFile(Path path, BasicFileAttributes a) {
                        if (is_audio(path)) {
                            Track t = TagReader.read(path.toFile());
                            if (t != null) tracks.add(t);
                        }
                        return FileVisitResult.CONTINUE;
                    }

                    @Override
                    public FileVisitResult visitFileFailed(Path path, IOException e) {
                        log.debug("skipped {}: {}", path, e.getMessage());
                        return FileVisitResult.CONTINUE;
                    }
                });
        } catch (IOException e) {
            log.error("scan failed: {}", e.getMessage());
        }

        tracks.sort(Comparator
            .comparing((Track t) -> t.artist.toLowerCase())
            .thenComparing(t -> t.album.toLowerCase())
            .thenComparingInt(t -> t.track_no));

        log.info("found {} tracks in {}ms", tracks.size(), System.currentTimeMillis() - t0);
        return tracks;
    }

    private static boolean is_audio(Path p) {
        String name = p.getFileName().toString();
        int dot = name.lastIndexOf('.');
        if (dot < 0) return false;
        return App.is_audio(name.substring(dot + 1).toLowerCase());
    }
}
