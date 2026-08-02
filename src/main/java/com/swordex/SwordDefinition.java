package com.swordex;

import net.minecraft.item.Item;
import net.minecraft.item.Items;

/** Shared progression entry used by crafting, the 9x9 forge and Swordex Guide. */
public final class SwordDefinition {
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

    private static final String[][] STANDARD_PATTERNS = {
            {" M ", " M ", " P "}, {" AC", " MP", " S "}, {"MCA", " P ", " S "},
            {" A ", "MCM", " P "}, {"M A", "CPM", " S "}, {" C ", "AMP", " MS"},
            {"MCM", "A A", " P "}, {" AM", "MCP", "S  "}, {"CAC", " M ", " P "},
            {"M M", "ACA", " P "}, {"CMA", " AP", " S "}, {"AMC", "MP ", "S  "},
            {"ACA", "MPM", " S "}, {"MCM", "APA", " S "}, {"C A", "MPM", " S "},
            {"MAC", "CP ", " S "}
    };

    private static final Item[][] TIER_INGREDIENTS = {
            {Items.OAK_PLANKS, Items.COBBLESTONE, Items.FLINT, Items.IRON_NUGGET, Items.CHARCOAL, Items.LEATHER, Items.STRING, Items.CLAY_BALL},
            {Items.IRON_INGOT, Items.GOLD_NUGGET, Items.REDSTONE, Items.LAPIS_LAZULI, Items.QUARTZ, Items.HONEYCOMB, Items.SLIME_BALL, Items.INK_SAC},
            {Items.GOLD_INGOT, Items.QUARTZ, Items.PRISMARINE_SHARD, Items.PRISMARINE_CRYSTALS, Items.MAGMA_CREAM, Items.GLOWSTONE_DUST, Items.NAUTILUS_SHELL, Items.PHANTOM_MEMBRANE},
            {Items.DIAMOND, Items.EMERALD, Items.ENDER_PEARL, Items.BLAZE_POWDER, Items.FIRE_CHARGE, Items.EXPERIENCE_BOTTLE, Items.RABBIT_FOOT, Items.GHAST_TEAR},
            {Items.OBSIDIAN, Items.CRYING_OBSIDIAN, Items.ENDER_EYE, Items.BLAZE_ROD, Items.SHULKER_SHELL, Items.DRAGON_BREATH, Items.SOUL_SAND, Items.ENDER_PEARL},
            {Items.DIAMOND_BLOCK, Items.EMERALD_BLOCK, Items.GOLD_BLOCK, Items.LAPIS_BLOCK, Items.SEA_LANTERN, Items.CONDUIT, Items.TOTEM_OF_UNDYING, Items.HEART_OF_THE_SEA},
            {Items.NETHERITE_INGOT, Items.ANCIENT_DEBRIS, Items.NETHER_STAR, Items.END_CRYSTAL, Items.NETHERITE_BLOCK, Items.COMPASS, Items.ENCHANTED_GOLDEN_APPLE, Items.DRAGON_HEAD}
    };

    private static final Item[] ADVANCED_INGREDIENTS = {
            Items.NETHERITE_INGOT, Items.NETHERITE_BLOCK, Items.DIAMOND_BLOCK, Items.EMERALD_BLOCK,
            Items.GOLD_BLOCK, Items.LAPIS_BLOCK, Items.ANCIENT_DEBRIS, Items.ENDER_PEARL,
            Items.NETHER_STAR, Items.END_CRYSTAL, Items.HEART_OF_THE_SEA, Items.CONDUIT,
            Items.DRAGON_BREATH, Items.DRAGON_HEAD, Items.SHULKER_SHELL, Items.ENDER_EYE,
            Items.CRYING_OBSIDIAN, Items.RESPAWN_ANCHOR, Items.BEACON, Items.TOTEM_OF_UNDYING,
            Items.NETHERITE_BLOCK, Items.COMPASS, Items.BLAZE_ROD, Items.FIRE_CHARGE,
            Items.OBSIDIAN, Items.SOUL_SAND, Items.ENCHANTED_GOLDEN_APPLE, Items.GHAST_TEAR,
            Items.PHANTOM_MEMBRANE, Items.NAUTILUS_SHELL, Items.PRISMARINE_CRYSTALS, Items.BLAZE_ROD
    };

    private final int index;
    private final String id;
    private final String name;
    private final float damage;
    private final int durability;
    private final int color;
    private final float visualScale;
    private final String abilityName;
    private final String abilityDescription;

    public SwordDefinition(int index, String id, String name, float damage, int durability,
            int color, float visualScale, String abilityName, String abilityDescription) {
        this.index = index;
        this.id = id;
        this.name = name;
        this.damage = damage;
        this.durability = durability;
        this.color = color;
        this.visualScale = visualScale;
        this.abilityName = abilityName;
        this.abilityDescription = abilityDescription;
    }

    public int index() { return index; }
    public String id() { return id; }
    public String name() { return name; }
    public float damage() { return damage; }
    public int durability() { return durability; }
    public int color() { return color; }
    public float visualScale() { return visualScale; }
    public String abilityName() { return abilityName; }
    public String abilityDescription() { return abilityDescription; }

    public static SwordDefinition create(int index) {
        int tier = index + 1;
        float damage = index < 70 ? 1.0F + index * 0.72F : 52.0F + (index - 69) * (index - 69) * 0.115F;
        int hue = (index * 137) % 360;
        int rgb = java.awt.Color.HSBtoRGB(hue / 360.0F, 0.68F, 0.96F) & 0xFFFFFF;
        return new SwordDefinition(index, String.format("sword_%03d", tier), NAMES_EN[index], damage,
                96 + tier * 37, rgb, 0.72F + index * 0.005F,
                SwordAbilityCatalog.name(index), SwordAbilityCatalog.description(index));
    }

    public static String localizedName(int index) {
        if (SwordexLanguage.isEnglish()) return NAMES_EN[index];
        return "Клинок " + String.format("%03d", index + 1) + " — " + SwordAbilityCatalog.name(index);
    }

    public boolean usesNineByNineForge() { return index >= 70; }

    public Item ingredientAt(int cell) {
        int row = cell / 9;
        int col = cell % 9;
        if (!usesNineByNineForge()) {
            int localRow = row - 3;
            int localCol = col - 3;
            if (localRow < 0 || localRow > 2 || localCol < 0 || localCol > 2) return Items.AIR;
            char symbol = standardPattern()[localRow].charAt(localCol);
            switch (symbol) {
                case 'M': return material();
                case 'C': return catalyst();
                case 'A': return accent();
                case 'P': return index == 0 ? Items.STICK : SwordexMod.SWORDS.get(index - 1).get();
                case 'S': return grip();
                default: return Items.AIR;
            }
        }

        int radius = 2 + Math.min(2, (index - 70) / 10);
        if (row == 8 && col == 4) return SwordexMod.SWORDS.get(index - 1).get();
        if (row == 7 && col == 4) return advancedIngredient(index + 5);
        if (row == 6 && col == 4) return grip();
        int dr = Math.abs(row - 4);
        int dc = Math.abs(col - 4);
        int distance = dr + dc;
        boolean filled;
        switch (index % 6) {
            case 0: filled = distance <= radius; break;
            case 1: filled = dr <= radius && dc <= radius && (dr == dc || dr + dc <= 1); break;
            case 2: filled = Math.max(dr, dc) == radius || distance <= 1; break;
            case 3: filled = (dr == 0 || dc == 0) && distance <= radius + 1; break;
            case 4: filled = dr <= radius && dc <= radius && ((row + col) & 1) == 0; break;
            default: filled = distance <= radius + 1 && (row * 3 + col + index) % 3 != 0; break;
        }
        return filled ? advancedIngredient(index * 13 + row * 7 + col * 11) : Items.AIR;
    }

    public String[] standardPattern() {
        if (index == 0) return STANDARD_PATTERNS[0];
        return STANDARD_PATTERNS[index % STANDARD_PATTERNS.length];
    }

    public Item catalyst() { return tierIngredient(Math.min(6, index / 10), index * 3 + 1); }
    public Item accent() { return tierIngredient(Math.min(6, index / 10), index * 7 + 3); }
    public Item material() { return tierIngredient(Math.min(6, index / 10), index); }

    public Item grip() {
        switch (Math.min(6, index / 10)) {
            case 0: return Items.STICK;
            case 1: return Items.BAMBOO;
            case 2: return Items.BONE;
            case 3: return Items.IRON_INGOT;
            case 4:
            case 5: return Items.BLAZE_ROD;
            default: return Items.END_ROD;
        }
    }

    private static Item tierIngredient(int tier, int seed) {
        return TIER_INGREDIENTS[tier][Math.floorMod(seed, 8)];
    }

    private static Item advancedIngredient(int seed) {
        return ADVANCED_INGREDIENTS[Math.floorMod(seed, ADVANCED_INGREDIENTS.length)];
    }
}
