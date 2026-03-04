package wtf.gavinstrikes.gsmusic.cfg;

import wtf.gavinstrikes.gsmusic.App;

public class ServerCfg {

    public int port;
    public String music_dir;

    public ServerCfg() {
        this.port = App.DEFAULT_PORT;
        this.music_dir = "";
    }

    public ServerCfg(int port, String music_dir) {
        this.port = port;
        this.music_dir = music_dir;
    }
}
