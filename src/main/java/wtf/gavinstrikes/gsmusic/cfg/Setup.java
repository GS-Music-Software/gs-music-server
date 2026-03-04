package wtf.gavinstrikes.gsmusic.cfg;

import wtf.gavinstrikes.gsmusic.App;
import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class Setup {

    public static ServerCfg run() {
        Scanner sc = new Scanner(System.in);

        System.out.println();
        System.out.println("  Welcome to GS Music Server Setup v" + App.VERSION);
        System.out.println();
        System.out.println("  It looks like this is your first time running GS Music Server,");
        System.out.println("  or this is a fresh install. Let's get you set up.");
        System.out.println();

        String dir = prompt_dir(sc);
        int port = prompt_port(sc);

        ServerCfg cfg = new ServerCfg(port, dir);
        save(cfg);

        System.out.println();
        System.out.println("  Configuration");
        System.out.println("  ─────────────");
        System.out.println("  Music directory: " + cfg.music_dir);
        System.out.println("  Port:            " + cfg.port);
        System.out.println();
        System.out.println("  Saved to config.yml");
        System.out.println();

        return cfg;
    }

    private static String prompt_dir(Scanner sc) {
        System.out.print("  Music directory: ");
        String dir = sc.nextLine().trim();

        while (true) {
            if (dir.isEmpty()) {
                System.out.print("  path required: ");
                dir = sc.nextLine().trim();
                continue;
            }
            Path p = Path.of(dir);
            if (!Files.exists(p)) {
                System.out.print("  path does not exist, try again: ");
                dir = sc.nextLine().trim();
                continue;
            }
            if (!Files.isDirectory(p)) {
                System.out.print("  not a directory, try again: ");
                dir = sc.nextLine().trim();
                continue;
            }
            return dir;
        }
    }

    private static int prompt_port(Scanner sc) {
        System.out.print("  Port (default " + App.DEFAULT_PORT + "): ");
        String input = sc.nextLine().trim();

        if (input.isEmpty()) return App.DEFAULT_PORT;

        while (true) {
            try {
                int port = Integer.parseInt(input);
                if (port < 1 || port > 65535) {
                    System.out.print("  port must be 1-65535, try again: ");
                    input = sc.nextLine().trim();
                    continue;
                }
                return port;
            } catch (NumberFormatException e) {
                System.out.print("  not a number, try again: ");
                input = sc.nextLine().trim();
            }
        }
    }

    public static void save(ServerCfg cfg) {
        try (FileWriter w = new FileWriter("config.yml")) {
            w.write("port: " + cfg.port + "\n");
            w.write("music_dir: " + cfg.music_dir + "\n");
        } catch (Exception e) {
            System.err.println("failed to save config: " + e.getMessage());
        }
    }
}
