package wtf.gavinstrikes.gsmusic;

public class Banner {

    public static void print(int port, int tracks) {
        System.out.println();
        System.out.println("       ____  ____    __  __           _      ");
        System.out.println("      / ___|/ ___|  |  \\/  |_   _ ___(_) ___ ");
        System.out.println("     | |  _ \\___ \\  | |\\/| | | | / __| |/ __|");
        System.out.println("     | |_| | ___) | | |  | | |_| \\__ \\ | (__ ");
        System.out.println("      \\____|____/  |_|  |_|\\__,_|___/_|\\___|");
        System.out.println();
        System.out.println("    v" + App.VERSION + "  ·  " + tracks + " tracks  ·  http://localhost:" + port);
        System.out.println();
    }
}
