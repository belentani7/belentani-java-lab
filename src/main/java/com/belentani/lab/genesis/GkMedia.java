package com.belentani.lab.genesis;
import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.util.HexFormat;
/** Streaming content identity and exact media budgets, without dependencies. */
public final class GkMedia {
    private GkMedia() {}
    public record Asset(String path, long bytes, String sha256) {}
    public static Asset inspect(Path root, Path relative) throws IOException {
        if (relative.isAbsolute()) throw new IllegalArgumentException("Relative path required");
        Path base = root.toRealPath();
        Path candidate = base.resolve(relative).normalize();
        if (!candidate.startsWith(base)) throw new IOException("Outside catalog root");
        Path actual = candidate.toRealPath();
        if (!actual.startsWith(base) || !Files.isRegularFile(actual))
            throw new IOException("Not an in-root regular file");
        MessageDigest digest;
        try { digest = MessageDigest.getInstance("SHA-256"); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
        long bytes = 0;
        try (InputStream input = Files.newInputStream(actual)) {
            byte[] buffer = new byte[65536];
            for (int n; (n = input.read(buffer)) != -1;) {
                digest.update(buffer, 0, n);
                bytes = Math.addExact(bytes, n);
            }
        }
        return new Asset(base.relativize(actual).toString().replace('\\', '/'),
                bytes, HexFormat.of().formatHex(digest.digest()));
    }
    public static long pcmBytes(long frames, int channels, int bits) {
        if (frames < 0 || channels <= 0 || bits <= 0 || bits % 8 != 0)
            throw new IllegalArgumentException("Invalid PCM format");
        return Math.multiplyExact(Math.multiplyExact(frames, channels), bits / 8L);
    }
    /** Exact block-compressed texture budget (BCn, ETC or ASTC block layouts). */
    public static long blockTextureBytes(int width, int height, int blockWidth,
            int blockHeight, int bytesPerBlock, boolean mipmaps) {
        if (width <= 0 || height <= 0 || blockWidth <= 0 ||
                blockHeight <= 0 || bytesPerBlock <= 0)
            throw new IllegalArgumentException("Invalid compressed texture");
        long total = 0;
        for (;;) {
            long columns = (width + (long) blockWidth - 1) / blockWidth;
            long rows = (height + (long) blockHeight - 1) / blockHeight;
            total = Math.addExact(total, Math.multiplyExact(
                Math.multiplyExact(columns, rows), bytesPerBlock));
            if (!mipmaps || (width == 1 && height == 1)) return total;
            width = Math.max(1, width / 2);
            height = Math.max(1, height / 2);
        }
    }
    public static long textureBytes(int width, int height, int bpp, boolean mipmaps) {
        if (width <= 0 || height <= 0 || bpp <= 0) throw new IllegalArgumentException("Invalid texture");
        long total = 0;
        for (;;) {
            total = Math.addExact(total, Math.multiplyExact(Math.multiplyExact((long)width, height), bpp));
            if (!mipmaps || (width == 1 && height == 1)) return total;
            width = Math.max(1, width / 2);
            height = Math.max(1, height / 2);
        }
    }
}
