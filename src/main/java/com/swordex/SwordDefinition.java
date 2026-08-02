package com.swordex;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * Immutable, shared description of a Swordex progression entry.  Both the
 * crafting UI and the guide use this class, so displayed recipes can never
 * drift away from the recipes accepted by the forge.
 */
public record SwordDefinition(
        int index,
        String id,
        String name,
        float damage,
        int durability,
        int color,
        float visualScale,
        String abilityName,
        String abilityDescription
) {
    private static final String[] NAMES = {
            "Искра", "Росток", "Кремень", "Роса", "Шёпот", "Медь", "Туман", "Клык", "Уголь", "Заря",
            "Бриз", "Янтарь", "Мох", "Прилив", "Страж", "Пепел", "Руна", "Гранит", "Оса", "Полдень",
            "Иней", "Гроза", "Фантом", "Терний", "Кобальт", "Мираж", "Риф", "Оникс", "Грифон", "Закат",
            "Комета", "Вихрь", "Гидра", "Титан", "Вулкан", "Левиафан", "Затмение", "Оракул", "Бездна", "Сверхнова",
            "Сапфир", "Рубин", "Изумруд", "Аметист", "Топаз", "Опал", "Лунник", "Солнечник", "Звездник", "Космит",
            "Некромант", "Паладин", "Берсерк", "Хрономант", "Штормовик", "Пустотник", "Серафим", "Драконит", "Феникс", "Астрал",
            "Квант", "Сингулярность", "Парадокс", "Эфир", "Энтропия", "Горизонт", "Нексус", "Абсолют", "Архонт", "Вечность",
            "Кузнец Миров", "Пожиратель Бурь", "Хранитель Времени", "Сердце Дракона", "Глас Бездны",
            "Крыло Серафима", "Корона Титана", "Око Космоса", "Печать Судьбы", "Ключ Реальности",
            "Альфа", "Омега", "Бесконечность", "Немезида", "Апокалипсис", "Генезис", "Трансцендент", "Империум", "Доминион", "Катаклизм",
            "Создатель", "Разрушитель", "Арбитр", "Мировая Ось", "Последний Рассвет", "Первозданный", "Небесный Закон",
            "Сердце Вселенной", "Меч Ста Миров", "Swordex"
    };
    private static final String[] NAMES_EN = {
            "Spark", "Sprout", "Flint", "Dew", "Whisper", "Copper", "Mist", "Fang", "Coal", "Dawn",
            "Breeze", "Amber", "Moss", "Tide", "Guardian", "Ash", "Rune", "Granite", "Wasp", "Noon",
            "Frost", "Thunderstorm", "Phantom", "Thorn", "Cobalt", "Mirage", "Reef", "Onyx", "Griffin", "Sunset",
            "Comet", "Whirlwind", "Hydra", "Titan", "Volcano", "Leviathan", "Eclipse", "Oracle", "Abyss", "Supernova",
            "Sapphire", "Ruby", "Emerald", "Amethyst", "Topaz", "Opal", "Moonstone", "Sunstone", "Starstone", "Cosmite",
            "Necromancer", "Paladin", "Berserker", "Chronomancer", "Stormcaller", "Voidwalker", "Seraph", "Dragonite", "Phoenix", "Astral",
            "Quantum", "Singularity", "Paradox", "Aether", "Entropy", "Horizon", "Nexus", "Absolute", "Archon", "Eternity",
            "Worldsmith", "Storm Eater", "Keeper of Time", "Dragon Heart", "Voice of the Abyss",
            "Seraph Wing", "Titan Crown", "Eye of Cosmos", "Seal of Fate", "Key of Reality",
            "Alpha", "Omega", "Infinity", "Nemesis", "Apocalypse", "Genesis", "Transcendent", "Imperium", "Dominion", "Cataclysm",
            "Creator", "Destroyer", "Arbiter", "World Axis", "Last Dawn", "Primordial", "Celestial Law",
            "Heart of the Universe", "Sword of a Hundred Worlds", "Swordex"
    };
    private static final String[] ELEMENTS = {
            "Свет", "Пламя", "Мороз", "Яд", "Гром", "Ветер", "Жизнь", "Пустота", "Время", "Космос"
    };
    private static final String[] TECHNIQUES = {
            "Метка", "Рывок", "Щит", "Отдача", "Эхо", "Цепь", "Разлом", "Обмен", "Приговор", "Возрождение"
    };

    public static SwordDefinition create(int index) {
        int tier = index + 1;
        // 1.0 attack damage at the beginning; the curve becomes deliberately
        // steeper after the 9x9 forge is introduced.
        float damage = index < 70
                ? 1.0F + index * 0.72F
                : 52.0F + (index - 69) * (index - 69) * 0.115F;
        int hue = (index * 137) % 360;
        int rgb = java.awt.Color.HSBtoRGB(hue / 360.0F, 0.68F, 0.96F) & 0xFFFFFF;
        String ability = SwordAbilityCatalog.name(index);
        String desc = SwordAbilityCatalog.description(index);
        return new SwordDefinition(index, String.format("sword_%03d", tier), NAMES[index],
                damage, 96 + tier * 37, rgb, 0.72F + index * 0.005F,
                ability, desc);
    }

    public static String localizedName(int index) {
        return SwordexLanguage.isEnglish() ? NAMES_EN[index] : NAMES[index];
    }

    private static String describe(int index) {
        String[] element = {
                "подсвечивает цель", "поджигает цель", "замораживает цель", "отравляет цель",
                "призывает разряд", "подбрасывает цель", "лечит владельца", "ослабляет цель",
                "замедляет время цели", "поражает ближайших врагов"
        };
        String[] technique = {
                "и помечает её для следующего удара", "и ускоряет владельца", "и создаёт поглощение",
                "и усиливает отбрасывание", "и повторяет часть урона", "и передаёт эффект соседям",
                "и пробивает защиту", "и крадёт здоровье", "и добивает ослабленных врагов",
                "и спасает владельца от смертельного удара"
        };
        int seconds = 2 + index / 12;
        return Character.toUpperCase(element[index / 10].charAt(0)) + element[index / 10].substring(1)
                + " на " + seconds + " сек. " + technique[index % 10] + ".";
    }

    public boolean usesNineByNineForge() {
        return index >= 70;
    }

    /**
     * Ingredient at a recipe cell. Standard recipes use the central 3x3
     * subset; advanced recipes fill an increasingly large part of the 9x9.
     */
    public Item ingredientAt(int cell) {
        int row = cell / 9;
        int col = cell % 9;
        if (!usesNineByNineForge()) {
            int localRow = row - 3;
            int localCol = col - 3;
            if (localRow < 0 || localRow > 2 || localCol < 0 || localCol > 2) return Items.AIR;
            String[] pattern = standardPattern();
            return switch (pattern[localRow].charAt(localCol)) {
                case 'M' -> material();
                case 'C' -> catalyst();
                case 'A' -> accent();
                case 'P' -> index == 0 ? Items.STICK : SwordexMod.SWORDS.get(index - 1).get();
                case 'S' -> grip();
                default -> Items.AIR;
            };
        }

        int radius = 2 + Math.min(2, (index - 70) / 10);
        if (row == 8 && col == 4) return SwordexMod.SWORDS.get(index - 1).get();
        if (row == 7 && col == 4) return advancedIngredient(index + 5);
        if (row == 6 && col == 4) return grip();
        int dr = Math.abs(row - 4);
        int dc = Math.abs(col - 4);
        int distance = dr + dc;
        boolean filled = switch (index % 6) {
            case 0 -> distance <= radius;                                      // diamond
            case 1 -> dr <= radius && dc <= radius && (dr == dc || dr + dc <= 1); // crossed blades
            case 2 -> Math.max(dr, dc) == radius || distance <= 1;             // ritual ring
            case 3 -> (dr == 0 || dc == 0) && distance <= radius + 1;          // radiant cross
            case 4 -> dr <= radius && dc <= radius && ((row + col) & 1) == 0;  // checker rune
            default -> distance <= radius + 1 && (row * 3 + col + index) % 3 != 0; // arcane field
        };
        if (filled) {
            return advancedIngredient(index * 13 + row * 7 + col * 11);
        }
        return Items.AIR;
    }

    public String[] standardPattern() {
        if (index == 0) return new String[]{" M ", " M ", " P "};
        return switch (index % 16) {
            case 0 -> new String[]{" M ", " M ", " P "};
            case 1 -> new String[]{" AC", " MP", " S "};
            case 2 -> new String[]{"MCA", " P ", " S "};
            case 3 -> new String[]{" A ", "MCM", " P "};
            case 4 -> new String[]{"M A", "CPM", " S "};
            case 5 -> new String[]{" C ", "AMP", " MS"};
            case 6 -> new String[]{"MCM", "A A", " P "};
            case 7 -> new String[]{" AM", "MCP", "S  "};
            case 8 -> new String[]{"CAC", " M ", " P "};
            case 9 -> new String[]{"M M", "ACA", " P "};
            case 10 -> new String[]{"CMA", " AP", " S "};
            case 11 -> new String[]{"AMC", "MP ", "S  "};
            case 12 -> new String[]{"ACA", "MPM", " S "};
            case 13 -> new String[]{"MCM", "APA", " S "};
            case 14 -> new String[]{"C A", "MPM", " S "};
            default -> new String[]{"MAC", "CP ", " S "};
        };
    }

    public Item catalyst() {
        return tierIngredient(Math.min(6, index / 10), index * 3 + 1);
    }

    public Item accent() {
        return tierIngredient(Math.min(6, index / 10), index * 7 + 3);
    }

    public Item material() {
        return tierIngredient(Math.min(6, index / 10), index);
    }

    public Item grip() {
        return switch (Math.min(6, index / 10)) {
            case 0 -> Items.STICK;
            case 1 -> Items.BAMBOO;
            case 2 -> Items.BONE;
            case 3 -> Items.IRON_INGOT;
            case 4 -> Items.BLAZE_ROD;
            case 5 -> Items.BLAZE_ROD;
            default -> Items.END_ROD;
        };
    }

    private static Item tierIngredient(int tier, int seed) {
        int variant = Math.floorMod(seed, 8);
        return switch (tier) {
            case 0 -> switch (variant) {
                case 0 -> Items.OAK_PLANKS; case 1 -> Items.COBBLESTONE;
                case 2 -> Items.FLINT; case 3 -> Items.COPPER_INGOT;
                case 4 -> Items.CHARCOAL; case 5 -> Items.LEATHER;
                case 6 -> Items.STRING; default -> Items.CLAY_BALL;
            };
            case 1 -> switch (variant) {
                case 0 -> Items.IRON_INGOT; case 1 -> Items.GOLD_NUGGET;
                case 2 -> Items.REDSTONE; case 3 -> Items.LAPIS_LAZULI;
                case 4 -> Items.QUARTZ; case 5 -> Items.HONEYCOMB;
                case 6 -> Items.SLIME_BALL; default -> Items.GLOW_INK_SAC;
            };
            case 2 -> switch (variant) {
                case 0 -> Items.GOLD_INGOT; case 1 -> Items.AMETHYST_SHARD;
                case 2 -> Items.PRISMARINE_SHARD; case 3 -> Items.PRISMARINE_CRYSTALS;
                case 4 -> Items.MAGMA_CREAM; case 5 -> Items.GLOWSTONE_DUST;
                case 6 -> Items.NAUTILUS_SHELL; default -> Items.PHANTOM_MEMBRANE;
            };
            case 3 -> switch (variant) {
                case 0 -> Items.DIAMOND; case 1 -> Items.EMERALD;
                case 2 -> Items.ENDER_PEARL; case 3 -> Items.BLAZE_POWDER;
                case 4 -> Items.FIRE_CHARGE; case 5 -> Items.EXPERIENCE_BOTTLE;
                case 6 -> Items.RABBIT_FOOT; default -> Items.GHAST_TEAR;
            };
            case 4 -> switch (variant) {
                case 0 -> Items.OBSIDIAN; case 1 -> Items.CRYING_OBSIDIAN;
                case 2 -> Items.ENDER_EYE; case 3 -> Items.BLAZE_ROD;
                case 4 -> Items.SHULKER_SHELL; case 5 -> Items.DRAGON_BREATH;
                case 6 -> Items.SCULK_CATALYST; default -> Items.ECHO_SHARD;
            };
            case 5 -> switch (variant) {
                case 0 -> Items.DIAMOND_BLOCK; case 1 -> Items.EMERALD_BLOCK;
                case 2 -> Items.GOLD_BLOCK; case 3 -> Items.AMETHYST_BLOCK;
                case 4 -> Items.SEA_LANTERN; case 5 -> Items.CONDUIT;
                case 6 -> Items.TOTEM_OF_UNDYING; default -> Items.HEART_OF_THE_SEA;
            };
            default -> switch (variant) {
                case 0 -> Items.NETHERITE_INGOT; case 1 -> Items.ANCIENT_DEBRIS;
                case 2 -> Items.NETHER_STAR; case 3 -> Items.END_CRYSTAL;
                case 4 -> Items.NETHERITE_BLOCK; case 5 -> Items.RECOVERY_COMPASS;
                case 6 -> Items.ENCHANTED_GOLDEN_APPLE; default -> Items.DRAGON_HEAD;
            };
        };
    }

    private static Item advancedIngredient(int seed) {
        return switch (Math.floorMod(seed, 32)) {
            case 0 -> Items.NETHERITE_INGOT; case 1 -> Items.NETHERITE_BLOCK;
            case 2 -> Items.DIAMOND_BLOCK; case 3 -> Items.EMERALD_BLOCK;
            case 4 -> Items.GOLD_BLOCK; case 5 -> Items.AMETHYST_BLOCK;
            case 6 -> Items.ANCIENT_DEBRIS; case 7 -> Items.ECHO_SHARD;
            case 8 -> Items.NETHER_STAR; case 9 -> Items.END_CRYSTAL;
            case 10 -> Items.HEART_OF_THE_SEA; case 11 -> Items.CONDUIT;
            case 12 -> Items.DRAGON_BREATH; case 13 -> Items.DRAGON_HEAD;
            case 14 -> Items.SHULKER_SHELL; case 15 -> Items.ENDER_EYE;
            case 16 -> Items.CRYING_OBSIDIAN; case 17 -> Items.RESPAWN_ANCHOR;
            case 18 -> Items.BEACON; case 19 -> Items.TOTEM_OF_UNDYING;
            case 20 -> Items.NETHERITE_BLOCK; case 21 -> Items.RECOVERY_COMPASS;
            case 22 -> Items.BLAZE_ROD; case 23 -> Items.FIRE_CHARGE;
            case 24 -> Items.SCULK_CATALYST; case 25 -> Items.SCULK_SHRIEKER;
            case 26 -> Items.ENCHANTED_GOLDEN_APPLE; case 27 -> Items.GHAST_TEAR;
            case 28 -> Items.PHANTOM_MEMBRANE; case 29 -> Items.NAUTILUS_SHELL;
            case 30 -> Items.PRISMARINE_CRYSTALS; default -> Items.BLAZE_ROD;
        };
    }
}
