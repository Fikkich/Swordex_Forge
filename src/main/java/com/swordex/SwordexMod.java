package com.swordex;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.IItemTier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;

import java.util.ArrayList;
import java.util.List;

@Mod(SwordexMod.MOD_ID)
public final class SwordexMod {
    public static final String MOD_ID = "swordex";

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final DeferredRegister<ContainerType<?>> CONTAINERS =
            DeferredRegister.create(ForgeRegistries.CONTAINERS, MOD_ID);

    public static final List<SwordDefinition> DEFINITIONS = new ArrayList<>();
    public static final List<RegistryObject<Item>> SWORDS = new ArrayList<>();

    public static final IItemTier SWORD_MATERIAL = new IItemTier() {
        @Override public int getUses() { return 8192; }
        @Override public float getSpeed() { return 8.0F; }
        @Override public float getAttackDamageBonus() { return 0.0F; }
        @Override public int getLevel() { return 4; }
        @Override public int getEnchantmentValue() { return 22; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.of(Items.STICK); }
    };

    public static final RegistryObject<Block> GRAND_FORGE = BLOCKS.register("grand_forge",
            () -> new GrandForgeBlock(AbstractBlock.Properties
                    .of(Material.METAL, MaterialColor.COLOR_PURPLE)
                    .strength(8.0F, 1200.0F)
                    .sound(SoundType.ANVIL)
                    .lightLevel(state -> 7)));

    public static final RegistryObject<Item> GRAND_FORGE_ITEM = ITEMS.register("grand_forge",
            () -> new SwordexForgeBlockItem(GRAND_FORGE.get(),
                    new Item.Properties().fireResistant().tab(SwordexMod.TAB)));

    public static final RegistryObject<ContainerType<GrandForgeMenu>> GRAND_FORGE_MENU =
            CONTAINERS.register("grand_forge", () -> new ContainerType<>(GrandForgeMenu::new));

    public static final ItemGroup TAB = new ItemGroup("swordex") {
        @Override public ItemStack makeIcon() {
            return SWORDS.isEmpty() ? new ItemStack(Items.DIAMOND_SWORD)
                    : new ItemStack(SWORDS.get(99).get());
        }
    };

    static {
        for (int i = 0; i < 100; i++) {
            SwordDefinition definition = SwordDefinition.create(i);
            DEFINITIONS.add(definition);
            SWORDS.add(ITEMS.register(definition.id(),
                    () -> new SwordexSwordItem(definition, SWORD_MATERIAL,
                            new Item.Properties().durability(definition.durability())
                                    .fireResistant().tab(TAB))));
        }
    }

    public SwordexMod() {
        net.minecraftforge.eventbus.api.IEventBus bus =
                FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        BLOCKS.register(bus);
        CONTAINERS.register(bus);
        SwordAbilities.register();
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientSetup.register(bus));
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
