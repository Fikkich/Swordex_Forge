package com.swordex;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.entity.player.Inventory;

/** Persistent client-side favorites and progression discoveries. */
public final class SwordexGuideData {
    private static final Set<Integer> FAVORITES = new HashSet<>();
    private static final Set<Integer> DISCOVERED = new HashSet<>();
    private static Path file;

    private SwordexGuideData() {}

    public static void load(Path gameDirectory) {
        file = gameDirectory.resolve("config").resolve("swordex-guide-data.txt");
        DISCOVERED.add(0);
        if (!Files.exists(file)) return;
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (line.startsWith("favorites=")) parse(line.substring(10), FAVORITES);
                if (line.startsWith("discovered=")) parse(line.substring(11), DISCOVERED);
            }
        } catch (IOException ignored) {
        }
    }

    public static void observe(Inventory inventory) {
        boolean changed = false;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot).getItem() instanceof SwordexSwordItem sword) {
                for (int index = 0; index <= sword.definition().index(); index++) {
                    changed |= DISCOVERED.add(index);
                }
            }
        }
        if (changed) save();
    }

    public static boolean discovered(int index) {
        return DISCOVERED.contains(index);
    }

    public static boolean favorite(int index) {
        return FAVORITES.contains(index);
    }

    public static void toggleFavorite(int index) {
        if (!FAVORITES.remove(index)) FAVORITES.add(index);
        save();
    }

    private static void parse(String value, Set<Integer> output) {
        if (value.isBlank()) return;
        for (String part : value.split(",")) {
            try {
                int index = Integer.parseInt(part);
                if (index >= 0 && index < 100) output.add(index);
            } catch (NumberFormatException ignored) {
            }
        }
    }

    private static void save() {
        if (file == null) return;
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, "favorites=" + join(FAVORITES)
                    + "\ndiscovered=" + join(DISCOVERED),
                    StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    private static String join(Set<Integer> values) {
        return values.stream().sorted().map(String::valueOf)
                .collect(java.util.stream.Collectors.joining(","));
    }
}
