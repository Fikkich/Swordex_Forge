package com.swordex;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Client language preference used by every Swordex-owned interface string. */
public final class SwordexLanguage {
    private static boolean english;
    private static Path configFile;

    private SwordexLanguage() {}

    public static void load(Path gameDirectory) {
        configFile = gameDirectory.resolve("config").resolve("swordex-language.txt");
        try {
            english = Files.exists(configFile)
                    && new String(Files.readAllBytes(configFile), StandardCharsets.UTF_8).trim().equals("en");
        } catch (IOException ignored) {
            english = false;
        }
    }

    public static void setEnglish(boolean value) {
        english = value;
        if (configFile == null) return;
        try {
            Files.createDirectories(configFile.getParent());
            Files.write(configFile, (english ? "en" : "ru").getBytes(StandardCharsets.UTF_8));
        } catch (IOException ignored) {
        }
    }

    public static boolean isEnglish() {
        return english;
    }

    public static String text(String russian, String englishText) {
        return english ? englishText : russian;
    }
}
