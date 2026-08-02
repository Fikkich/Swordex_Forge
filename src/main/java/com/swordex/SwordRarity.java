package com.swordex;

public enum SwordRarity {
    COMMON(0xFFB7BEC9, "ОБЫЧНЫЙ", "COMMON"),
    RARE(0xFF55A7FF, "РЕДКИЙ", "RARE"),
    EPIC(0xFFB66CFF, "ЭПИЧЕСКИЙ", "EPIC"),
    LEGENDARY(0xFFFFB347, "ЛЕГЕНДАРНЫЙ", "LEGENDARY"),
    MYTHIC(0xFFFF5E7A, "МИФИЧЕСКИЙ", "MYTHIC"),
    ABSOLUTE(0xFFFFE66D, "АБСОЛЮТНЫЙ", "ABSOLUTE");

    private final int color;
    private final String russian;
    private final String english;

    SwordRarity(int color, String russian, String english) {
        this.color = color;
        this.russian = russian;
        this.english = english;
    }

    public int color() {
        return color;
    }

    public String displayName() {
        return SwordexLanguage.text(russian, english);
    }

    public static SwordRarity of(int index) {
        if (index < 20) return COMMON;
        if (index < 40) return RARE;
        if (index < 60) return EPIC;
        if (index < 80) return LEGENDARY;
        if (index < 99) return MYTHIC;
        return ABSOLUTE;
    }
}
