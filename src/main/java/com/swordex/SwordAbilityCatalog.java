package com.swordex;

/** Player-facing names and descriptions for all one hundred abilities. */
public final class SwordAbilityCatalog {
    private static final String[] RU_NAMES = {
            "Светоч", "Целительная искра", "Порыв бегуна", "Воздушный таран", "Огнетушитель",
            "Полевой паёк", "Зрение совы", "Жабры странника", "Липкий круг", "Зов стаи",
            "Огненное кольцо", "Печать усталости", "Ядовитое дыхание", "Ледяные путы", "Прыжок ветра",
            "Залп лавы", "Дождь молний", "Пространственный скачок", "Щит хранителя", "Железный страж"
    };
    private static final String[] EN_NAMES = {
            "Revealing Light", "Healing Spark", "Runner's Gust", "Air Ram", "Extinguisher",
            "Field Ration", "Owl Sight", "Wanderer's Gills", "Sticky Circle", "Call of the Pack",
            "Ring of Fire", "Fatigue Seal", "Poison Breath", "Frozen Bonds", "Wind Leap",
            "Lava Volley", "Lightning Rain", "Spatial Blink", "Guardian Shield", "Iron Guardian"
    };
    private static final String[] RU_PREFIXES = {
            "Малая", "Усиленная", "Великая", "Мифическая", "Абсолютная"
    };
    private static final String[] EN_PREFIXES = {
            "Lesser", "Empowered", "Greater", "Mythic", "Absolute"
    };
    private static final String[] RU_DESCRIPTIONS = {
            "подсвечивает ближайших существ", "восстанавливает здоровье владельца",
            "временно ускоряет владельца", "отбрасывает окружающих врагов",
            "тушит владельца и даёт защиту от огня", "восстанавливает запас сытости",
            "дарует ночное зрение", "позволяет свободно дышать под водой",
            "замедляет окружающих врагов", "призывает приручённых волков-защитников",
            "создаёт вокруг владельца огненное кольцо", "ослабляет добычу и атаку врагов",
            "отравляет окружающих существ", "сковывает выбранную цель холодом",
            "подбрасывает владельца вперёд и вверх", "выпускает веер взрывных огненных снарядов",
            "обрушивает молнии на врагов", "телепортирует владельца вперёд",
            "даёт поглощение и временную защиту", "призывает железных големов-защитников"
    };
    private static final String[] EN_DESCRIPTIONS = {
            "reveals nearby creatures", "restores the wielder's health",
            "temporarily increases the wielder's speed", "knocks nearby enemies away",
            "extinguishes the wielder and grants fire resistance", "restores hunger",
            "grants night vision", "allows free breathing underwater",
            "slows nearby enemies", "summons tamed guardian wolves",
            "creates a ring of fire around the wielder", "weakens enemy mining and attacks",
            "poisons nearby creatures", "binds the selected target in frost",
            "launches the wielder forward and upward", "fires a fan of explosive fireballs",
            "calls lightning down on enemies", "teleports the wielder forward",
            "grants absorption and temporary protection", "summons iron golem guardians"
    };

    private SwordAbilityCatalog() {}

    public static String name(int index) {
        int family = Math.floorMod(index, 20);
        int tier = Math.min(4, Math.max(0, index / 20));
        return SwordexLanguage.isEnglish()
                ? EN_PREFIXES[tier] + " " + EN_NAMES[family]
                : RU_PREFIXES[tier] + " «" + RU_NAMES[family] + "»";
    }

    public static String description(int index) {
        int family = Math.floorMod(index, 20);
        int tier = Math.min(4, Math.max(0, index / 20));
        int radius = 4 + tier * 2;
        int cooldown = SwordAbilities.cooldownSeconds(index);
        if (SwordexLanguage.isEnglish()) {
            return "Right-click: " + EN_DESCRIPTIONS[family] + ". Rank " + (tier + 1)
                    + ", effective radius " + radius + " blocks, cooldown " + cooldown + " sec.";
        }
        return "ПКМ: " + RU_DESCRIPTIONS[family] + ". Ранг " + (tier + 1)
                + ", радиус действия " + radius + " блоков, перезарядка " + cooldown + " сек.";
    }
}
