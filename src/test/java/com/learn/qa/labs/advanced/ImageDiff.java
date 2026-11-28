package com.learn.qa.labs.advanced;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Minimal pixel comparison for Lab 8 (Playwright Java has no built-in toHaveScreenshot()).
 * A pixel "differs" if any RGB channel differs by more than channelTolerance (absorbs anti-aliasing noise).
 * The diff image shows differing pixels in red over a faded copy of the expected image.
 */
public final class ImageDiff {

    public record Result(long differentPixels, long totalPixels, boolean sizeMismatch, BufferedImage diffImage) {
        public double ratio() {
            return sizeMismatch ? 1.0 : (double) differentPixels / totalPixels;
        }
    }

    private ImageDiff() { }

    public static Result compare(BufferedImage expected, BufferedImage actual, int channelTolerance) {
        int w = expected.getWidth();
        int h = expected.getHeight();
        if (w != actual.getWidth() || h != actual.getHeight()) {
            return new Result(0, (long) w * h, true, null);
        }

        BufferedImage diff = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        long different = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int e = expected.getRGB(x, y);
                int a = actual.getRGB(x, y);
                if (channelDelta(e, a) > channelTolerance) {
                    different++;
                    diff.setRGB(x, y, 0xFF0000);                 // red = changed
                } else {
                    diff.setRGB(x, y, fade(e));                   // faded = unchanged context
                }
            }
        }
        return new Result(different, (long) w * h, false, diff);
    }

    public static BufferedImage read(byte[] png) {
        try {
            return ImageIO.read(new ByteArrayInputStream(png));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static BufferedImage read(Path png) {
        try {
            return ImageIO.read(png.toFile());
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + png, e);
        }
    }

    public static void write(BufferedImage image, Path png) {
        try {
            Files.createDirectories(png.getParent());
            ImageIO.write(image, "png", png.toFile());
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write " + png, e);
        }
    }

    private static int channelDelta(int rgb1, int rgb2) {
        int dr = Math.abs(((rgb1 >> 16) & 0xFF) - ((rgb2 >> 16) & 0xFF));
        int dg = Math.abs(((rgb1 >> 8) & 0xFF) - ((rgb2 >> 8) & 0xFF));
        int db = Math.abs((rgb1 & 0xFF) - (rgb2 & 0xFF));
        return Math.max(dr, Math.max(dg, db));
    }

    private static int fade(int rgb) {
        int r = 200 + ((rgb >> 16) & 0xFF) / 5;
        int g = 200 + ((rgb >> 8) & 0xFF) / 5;
        int b = 200 + (rgb & 0xFF) / 5;
        return (r << 16) | (g << 8) | b;
    }
}
