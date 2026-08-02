package com.swordex;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

@Mod(SwordexMod.MOD_ID)
public final class SwordexMod {
    public static final String MOD_ID = "swordex";

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final ToolMaterial SWORD_MATERIAL = new ToolMaterial(
            BlockTags.INCORRECT_FOR_WOODEN_TOOL, 8192, 8.0F, 0.0F, 22, ItemTags.WOODEN_TOOL_MATERIALS);

    public static final List<SwordDefinition> DEFINITIONS = new ArrayList<>();
    public static final List<RegistryObject<Item>> SWORDS = new ArrayList<>();

    public static final RegistryObject<Block> GRAND_FORGE = BLOCKS.register("grand_forge",
            () -> new GrandForgeBlock(BlockBehaviour.Properties.of()
                    .setId(BLOCKS.key("grand_forge"))
                    .mapColor(MapColor.METAL)
                    .strength(8.0F, 1200.0F)
                    .sound(SoundType.ANVIL)
                    .lightLevel(state -> 7)));
    public static final RegistryObject<Item> GRAND_FORGE_ITEM = ITEMS.register("grand_forge",
            () -> new SwordexForgeBlockItem(GRAND_FORGE.get(),
                    new Item.Properties().setId(ITEMS.key("grand_forge")).fireResistant()));

    public static final RegistryObject<MenuType<GrandForgeMenu>> GRAND_FORGE_MENU =
            MENUS.register("grand_forge", () -> new MenuType<>(GrandForgeMenu::new,
                    net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));

    public static final RegistryObject<CreativeModeTab> SWORD_TAB = TABS.register("swordex",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.swordex"))
                    .icon(() -> SWORDS.get(99).get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(GRAND_FORGE_ITEM.get());
                        SWORDS.forEach(entry -> output.accept(entry.get()));
                    }).build());

    static {
        for (int i = 0; i < 100; i++) {
            SwordDefinition definition = SwordDefinition.create(i);
            DEFINITIONS.add(definition);
            SWORDS.add(ITEMS.register(definition.id(), () -> new SwordexSwordItem(definition,
                    new Item.Properties()
                            .setId(ITEMS.key(definition.id()))
                            .sword(SWORD_MATERIAL, definition.damage() - 1.0F, -2.4F)
                            .durability(definition.durability())
                            .fireResistant())));
        }
    }

    public SwordexMod(FMLJavaModLoadingContext context) {
        var bus = context.getModBusGroup();
        ITEMS.register(bus);
        BLOCKS.register(bus);
        MENUS.register(bus);
        TABS.register(bus);

        SwordAbilities.register();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientSetup.registerHudOverlay();
        }
        FMLClientSetupEvent.getBus(bus).addListener(ClientSetup::onSetup);
        BuildCreativeModeTabContentsEvent.BUS.addListener(event -> {
            // The dedicated Swordex tab is authoritative; no vanilla tabs are flooded.
        });
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
