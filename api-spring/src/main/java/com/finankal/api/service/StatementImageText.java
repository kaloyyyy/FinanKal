package com.finankal.api.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

/** Reads the text of a screenshot with the tesseract command, so images never leave this machine. */
final class StatementImageText {

    private StatementImageText() {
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
