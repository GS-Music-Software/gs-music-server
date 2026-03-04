package wtf.gavinstrikes.gsmusic.cfg;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.yaml.snakeyaml.Yaml;
import wtf.gavinstrikes.gsmusic.App;
import java.io.FileReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class CfgLoader {

    private static final Logger log = LoggerFactory.getLogger(CfgLoader.class);

    public static ServerCfg load(String[] args) {
        ServerCfg cfg = from_file();

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--port", "-p" -> {
                    if (i + 1 < args.length) cfg.port = Integer.parseInt(args[++i]);
                }
                case "--dir", "-d" -> {
                    if (i + 1 < args.length) cfg.music_dir = args[++i];
                }
            }
        }

        return cfg;
    }

    private static ServerCfg from_file() {
        Path path = Path.of("config.yml");
        if (!Files.exists(path)) {
            log.info("no config.yml found, using defaults");
            return new ServerCfg();
        }

        try (FileReader r = new FileReader(path.toFile())) {
            Yaml yaml = new Yaml();
            Map<String, Object> map = yaml.load(r);
            if (map == null) return new ServerCfg();

            int port = map.containsKey("port")
                    ? ((Number) map.get("port")).intValue() : App.DEFAULT_PORT;
            String dir = map.containsKey("music_dir")
                    ? String.valueOf(map.get("music_dir")) : "";

            log.info("loaded config from {}", path);
            return new ServerCfg(port, dir);
        } catch (Exception e) {
            log.warn("failed to parse config.yml: {}", e.getMessage());
            return new ServerCfg();
        }
    }
}
