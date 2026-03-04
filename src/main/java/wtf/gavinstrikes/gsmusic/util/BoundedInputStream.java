package wtf.gavinstrikes.gsmusic.util;

import java.io.IOException;
import java.io.InputStream;

public class BoundedInputStream extends InputStream {

    private final InputStream src;
    private long remaining;

    public BoundedInputStream(InputStream src, long limit) {
        this.src = src;
        this.remaining = limit;
    }

    @Override
    public int read() throws IOException {
        if (remaining <= 0) return -1;
        int b = src.read();
        if (b >= 0) remaining--;
        return b;
    }

    @Override
    public int read(byte[] buf, int off, int len) throws IOException {
        if (remaining <= 0) return -1;
        int to_read = (int) Math.min(len, remaining);
        int n = src.read(buf, off, to_read);
        if (n > 0) remaining -= n;
        return n;
    }

    @Override
    public void close() throws IOException {
        src.close();
    }
}
