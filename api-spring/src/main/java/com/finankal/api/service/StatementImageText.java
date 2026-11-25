package com.finankal.api.service;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

/** Reads the text of a screenshot with the tesseract command, so images never leave this machine. */
final class StatementImageText {

    private static final int BLACK = 0xff000000;
    private static final int WHITE = 0xffffffff;

    private StatementImageText() {
    }

    /**
     * The image in grayscale at a fixed width, text darkened, with white-on-black date pills turned the right way round.
     * Maya prints light gray labels and inverted dates, which tesseract otherwise leaves out. Letter edges stay
     * soft: hard black and white made a "1" read as "7" at some screenshot sizes (₱7,011.46 as ₱7,071.46).
     * shortcut: width and contrast were tuned on two light-theme screenshots, and Maya shows no balance to catch
     * a misread; retune with more samples, or compare two readings, if one turns up again.
     */
    static byte[] highContrast(byte[] image) {
        try {
            BufferedImage source = ImageIO.read(new ByteArrayInputStream(image));
            if (source == null) {
                throw new IllegalArgumentException("The image couldn't be read. Use a PNG or JPG screenshot.");
            }
            // One size for every phone, so the text is always as tall as what was tested.
            int width = 1100;
            int height = source.getHeight() * width / source.getWidth();
            BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = scaled.createGraphics();
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.drawImage(source, 0, 0, width, height, null);
            graphics.dispose();

            BufferedImage out = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    // Darkness × 1.6, counted from just under the page's off-white background.
                    int dark = Math.min(255, Math.max(0, 248 - gray(scaled, x, y)) * 8 / 5);
                    shade(out, x, y, 255 - dark);
                }
            }
            // A pill is a band of rows with a solid dark run far longer than any letter stroke.
            int top = -1, bottom = -1, left = width, right = 0;
            for (int y = 0; y <= height; y++) {
                int run = 0, longest = 0, end = 0;
                for (int x = 0; y < height && x < width; x++) {
                    run = gray(scaled, x, y) < 60 ? run + 1 : 0;
                    if (run > longest) {
                        longest = run;
                        end = x;
                    }
                }
                if (longest > width / 12) {
                    top = top < 0 ? y : top;
                    bottom = y;
                    left = Math.min(left, end - longest + 1);
                    right = Math.max(right, end);
                } else if (top >= 0 && (y == height || y - bottom > height / 60)) {
                    // (the rows through the pill's text have no long run, hence the allowed gap)
                    int round = (bottom - top + 1) / 2; // the rounded ends become plain background
                    for (int py = top; py <= bottom; py++) {
                        for (int x = left; x <= right; x++) {
                            boolean inside = x >= left + round && x <= right - round;
                            shade(out, x, py, inside ? 255 - gray(scaled, x, py) : 255);
                        }
                    }
                    top = -1;
                    left = width;
                    right = 0;
                }
            }
            ByteArrayOutputStream png = new ByteArrayOutputStream();
            ImageIO.write(out, "png", png);
            return png.toByteArray();
        } catch (IOException e) {
            throw new IllegalArgumentException("The image couldn't be read. Use a PNG or JPG screenshot.");
        }
    }

    /** Sets the stored gray level itself; setRGB would gamma-convert it on a grayscale image. */
    private static void shade(BufferedImage image, int x, int y, int level) {
        image.getRaster().setSample(x, y, 0, level);
    }

    private static int gray(BufferedImage image, int x, int y) {
        int p = image.getRGB(x, y);
        return (299 * (p >> 16 & 255) + 587 * (p >> 8 & 255) + 114 * (p & 255)) / 1000;
    }

    static String extract(byte[] image) {
        Path in = null;
        Path out = null;
        try {
            in = Files.createTempFile("statement", ".img");
            out = Files.createTempFile("statement", ".txt");
            Files.write(in, image);
            Process process;
            try {
                // psm 6: one block of text, which keeps a row's type and amount on the same line.
                process = new ProcessBuilder("tesseract", in.toString(), "stdout", "--psm", "6", "-l", "eng")
                        .redirectOutput(out.toFile())
                        .redirectError(ProcessBuilder.Redirect.DISCARD)
                        .start();
            } catch (IOException e) {
                throw new IllegalArgumentException("Screenshots need Tesseract on the API machine (apt install tesseract-ocr).");
            }
            if (!process.waitFor(60, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new IllegalArgumentException("Reading the screenshot took too long.");
            }
            if (process.exitValue() != 0) {
                throw new IllegalArgumentException("The image couldn't be read. Use a PNG or JPG screenshot.");
            }
            return Files.readString(out, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Couldn't write the screenshot to a temporary file", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while reading a screenshot", e);
        } finally {
            delete(in);
            delete(out);
        }
    }

    private static void delete(Path file) {
        if (file != null) {
            file.toFile().delete();
        }
    }
}
