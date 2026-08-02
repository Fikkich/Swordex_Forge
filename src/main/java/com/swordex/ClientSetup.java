package com.swordex;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

public final class ClientSetup {
    private static final KeyMapping OPEN_SWORD_EX = new KeyMapping(
            "key.swordex.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, KeyMapping.Category.INVENTORY);
    private ClientSetup() {}

    public static void registerHudOverlay() {
        AddGuiOverlayLayersEvent.BUS.addListener(overlayEvent ->
                overlayEvent.getLayeredDraw().add(SwordexMod.id("swordex_hint"),
                        (graphics, tracker) -> SwordexHudRenderer.render(graphics)));
    }

    public static void onSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SwordexLanguage.load(Minecraft.getInstance().gameDirectory.toPath());
            SwordexGuideData.load(Minecraft.getInstance().gameDirectory.toPath());
            MenuScreens.register(SwordexMod.GRAND_FORGE_MENU.get(), GrandForgeScreen::new);
        });
        RegisterKeyMappingsEvent.BUS.addListener(e -> e.register(OPEN_SWORD_EX));
        TickEvent.ClientTickEvent.Post.BUS.addListener(e -> {
            Minecraft minecraft = Minecraft.getInstance();
            while (OPEN_SWORD_EX.consumeClick()) {
                if (minecraft.screen instanceof SwordexGuideScreen) {
                    minecraft.setScreen(null);
                } else {
                    minecraft.setScreen(new SwordexGuideScreen(minecraft.screen));
                }
            }
        });
        ScreenEvent.Init.Post.BUS.addListener(ClientSetup::addInventoryButton);
    }

    private static void addInventoryButton(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof InventoryScreen)) return;
        Minecraft minecraft = Minecraft.getInstance();
        int x = minecraft.getWindow().getGuiScaledWidth() / 2 + 91;
        int y = minecraft.getWindow().getGuiScaledHeight() / 2 - 82;
        event.addListener(SwordexUi.purple(x, y, 126, 20,
                Component.literal(SwordexLanguage.text("Справочник Swordex", "Swordex Guide")),
                () -> minecraft.setScreen(new SwordexGuideScreen(event.getScreen()))));
        event.addListener(SwordexUi.flag(x + 130, y + 1, false,
                () -> {}));
        event.addListener(SwordexUi.flag(x + 174, y + 1, true,
                () -> {}));
    }
}
